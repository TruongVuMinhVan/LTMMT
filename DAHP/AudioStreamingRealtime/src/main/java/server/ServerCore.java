package server;

import common.AppConfig;
import common.RtpPacket;
import java.io.IOException;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ServerCore {

    private DatagramSocket socket;
    private boolean isRunning = true;
    private ServerGUI gui;

    // Queue chống nghẽn (Producer-Consumer pattern)
    private BlockingQueue<DatagramPacket> packetQueue = new LinkedBlockingQueue<>();

    // --- CẤU TRÚC DỮ LIỆU QUẢN LÝ PHÒNG ---
    public Map<String, ClientInfo> clients = new ConcurrentHashMap<>();
    public Map<String, List<String>> chatRooms = new ConcurrentHashMap<>();

    // Map: Tên phòng -> ID Chủ phòng (IP:Port)
    private Map<String, String> roomOwners = new ConcurrentHashMap<>();

    // Map: Tên phòng -> Set các ID đang bị Mute (bởi chủ phòng)
    private Map<String, Set<String>> roomMutedUsers = new ConcurrentHashMap<>();

    public ServerCore(ServerGUI gui) {
        this.gui = gui;
        // Phòng chờ mặc định
        chatRooms.put("Sanh_Cho", new ArrayList<>());

        try {
            socket = new DatagramSocket(AppConfig.SERVER_PORT);
            socket.setSendBufferSize(1024 * 1024);
            socket.setReceiveBufferSize(1024 * 1024);

            gui.log("Server started...");
            gui.log("Server started on port " + AppConfig.SERVER_PORT);

            // Chạy 2 luồng riêng biệt
            new Thread(this::receiveLoop).start();
            new Thread(this::processLoop).start();

        } catch (SocketException e) {
            gui.log("Error: " + e.getMessage());
        }
    }

    // Luồng 1: Chỉ nhận và đẩy vào hàng đợi (Cực nhanh)
    private void receiveLoop() {
        byte[] buffer = new byte[AppConfig.BUFFER_SIZE];
        while (isRunning) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                // Clone dữ liệu để tránh ghi đè buffer
                byte[] data = Arrays.copyOf(packet.getData(), packet.getLength());
                DatagramPacket copy = new DatagramPacket(data, data.length, packet.getAddress(), packet.getPort());

                packetQueue.put(copy);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Luồng 2: Lấy từ hàng đợi ra xử lý logic
    private void processLoop() {
        while (isRunning) {
            try {
                DatagramPacket packet = packetQueue.take();
                byte[] rawData = packet.getData();
                int type = rawData[0];

                // Xác định người gửi dựa trên IP:Port
                String senderId = packet.getAddress().getHostAddress() + ":" + packet.getPort();

                if (type == AppConfig.TYPE_CONTROL) {
                    RtpPacket rtp = new RtpPacket(packet);
                    processControl(senderId, rtp, packet.getAddress(), packet.getPort());
                } else if (type == AppConfig.TYPE_AUDIO) {
                    RtpPacket rtp = new RtpPacket(packet);
                    processAudio(senderId, rtp.getData());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // --- XỬ LÝ ÂM THANH (QUAN TRỌNG: CHECK MUTE TẠI ĐÂY) ---
    private void processAudio(String senderId, byte[] audioData) {
        ClientInfo sender = clients.get(senderId);

        // Chỉ chuyển tiếp nếu người gửi hợp lệ và đang trong phòng (khác Sảnh Chờ)
        if (sender != null && sender.isApproved && !sender.currentRoom.equals("Sanh_Cho")) {
            String currentRoom = sender.currentRoom;

            // 1. KIỂM TRA XEM NGƯỜI NÀY CÓ BỊ CHỦ PHÒNG MUTE KHÔNG?
            Set<String> mutedList = roomMutedUsers.get(currentRoom);
            if (mutedList != null && mutedList.contains(senderId)) {
                // Nếu bị mute -> Không làm gì cả (Drop packet) -> Các client khác sẽ không nghe thấy
                return;
            }

            // 2. CHUYỂN TIẾP ÂM THANH
            List<String> members = chatRooms.get(currentRoom);
            if (members != null) {
                // Đóng gói tên người nói để Client hiện đèn
                byte[] dataWithId = RtpPacket.packAudioWithId(audioData, sender.name);

                for (String memberId : members) {
                    if (!memberId.equals(senderId)) { // Không gửi ngược lại cho chính mình
                        ClientInfo receiver = clients.get(memberId);
                        if (receiver != null) {
                            sendRaw(receiver.ip, receiver.port, dataWithId);
                        }
                    }
                }
            }
        }
    }

    // --- XỬ LÝ LỆNH ĐIỀU KHIỂN ---
    private void processControl(String senderId, RtpPacket rtp, InetAddress ip, int port) {
        String msg = rtp.getTextContent();
        ClientInfo client = clients.get(senderId);

        // 1. Lệnh ĐĂNG NHẬP
        if (msg.startsWith("LOGIN:")) {
            if (client == null) {
                String name = msg.split(":")[1];
                client = new ClientInfo(ip, port, name);
                clients.put(senderId, client);
                gui.addClientToTable(client);
            }
            sendControl(ip, port, "WAITING");
        } // 2. Lệnh VÀO PHÒNG CÓ SẴN
        else if (msg.startsWith("JOIN:")) {
            if (client != null && client.isApproved) {
                switchRoom(client, senderId, msg.split(":")[1]);
            }
        } // 3. Lệnh TẠO PHÒNG MỚI (CREATE:RoomName)
        else if (msg.startsWith("CREATE:")) {
            if (client != null && client.isApproved) {
                String roomName = msg.split(":")[1];
                if (chatRooms.containsKey(roomName)) {
                    sendControl(ip, port, "ERROR:Phòng đã tồn tại");
                } else {
                    // Tạo dữ liệu phòng mới
                    chatRooms.put(roomName, new ArrayList<>());
                    roomOwners.put(roomName, senderId); // Gán người tạo là chủ phòng
                    roomMutedUsers.put(roomName, new HashSet<>()); // Tạo danh sách mute rỗng

                    gui.log("Phòng mới tạo: " + roomName + " bởi " + client.name);

                    // Cập nhật danh sách phòng cho mọi người
                    broadcastRoomListToAll();

                    // Cho chủ phòng vào phòng ngay
                    switchRoom(client, senderId, roomName);
                }
            }
        } // 4. Lệnh GIẢI TÁN PHÒNG (END_ROOM) - Chỉ Host được dùng
        else if (msg.equals("END_ROOM")) {
            if (client != null && isHost(client.currentRoom, senderId)) {
                String roomToDelete = client.currentRoom;

                // Đưa tất cả mọi người trong phòng về sảnh chờ
                List<String> members = new ArrayList<>(chatRooms.get(roomToDelete));
                for (String memberId : members) {
                    ClientInfo memInfo = clients.get(memberId);
                    if (memInfo != null) {
                        // Báo cho client biết phòng bị đóng
                        sendControl(memInfo.ip, memInfo.port, "ROOM_CLOSED");
                        // Chuyển về sảnh (logic server)
                        switchRoom(memInfo, memberId, "Sanh_Cho");
                    }
                }

                // Xóa dữ liệu phòng
                chatRooms.remove(roomToDelete);
                roomOwners.remove(roomToDelete);
                roomMutedUsers.remove(roomToDelete);

                gui.log("Phòng đã giải tán: " + roomToDelete);
                broadcastRoomListToAll();
            }
        } // 5. Lệnh KICK USER (KICK:UserName) - Chỉ Host được dùng
        else if (msg.startsWith("KICK:")) {
            if (client != null && isHost(client.currentRoom, senderId)) {
                String targetName = msg.split(":")[1];
                String targetId = findIdByNameInRoom(client.currentRoom, targetName);

                if (targetId != null && !targetId.equals(senderId)) { // Không tự kick mình
                    ClientInfo targetInfo = clients.get(targetId);
                    sendControl(targetInfo.ip, targetInfo.port, "KICKED"); // Báo client bị kick
                    switchRoom(targetInfo, targetId, "Sanh_Cho"); // Server đá về sảnh
                }
            }
        } // 6. Lệnh MUTE USER (GLOBAL_MUTE:UserName:ON/OFF) - Chỉ Host được dùng
        else if (msg.startsWith("GLOBAL_MUTE:")) {
            if (client != null && isHost(client.currentRoom, senderId)) {
                String[] parts = msg.split(":");
                String targetName = parts[1];
                String status = parts[2]; // ON hoặc OFF

                String targetId = findIdByNameInRoom(client.currentRoom, targetName);
                if (targetId != null) {
                    Set<String> mutedSet = roomMutedUsers.get(client.currentRoom);

                    if (status.equals("ON")) {
                        mutedSet.add(targetId);
                        // Báo cho nạn nhân biết
                        ClientInfo target = clients.get(targetId);
                        sendControl(target.ip, target.port, "YOU_ARE_MUTED:ON");
                    } else {
                        mutedSet.remove(targetId);
                        ClientInfo target = clients.get(targetId);
                        sendControl(target.ip, target.port, "YOU_ARE_MUTED:OFF");
                    }
                }
            }
        } // 7. Lệnh RỜI PHÒNG (Về sảnh)
        else if (msg.equals("LEAVE")) {
            if (client != null) {
                // Nếu chủ phòng rời phòng mà không giải tán -> Phòng vẫn tồn tại, hoặc có thể code thêm logic chuyển quyền
                switchRoom(client, senderId, "Sanh_Cho");
            }
        }
    }

    // --- CÁC HÀM LOGIC CHUYỂN PHÒNG & QUẢN LÝ ---
    public void switchRoom(ClientInfo c, String id, String newRoom) {
        // 1. Rời phòng cũ
        if (chatRooms.containsKey(c.currentRoom)) {
            List<String> oldRoomMembers = chatRooms.get(c.currentRoom);
            oldRoomMembers.remove(id);

            if (!c.currentRoom.equals("Sanh_Cho")) {
                broadcastToRoom(c.currentRoom, "USER_LEFT:" + c.name);
            }
        }

        // 2. Vào phòng mới
        if (chatRooms.containsKey(newRoom)) {
            c.currentRoom = newRoom;
            chatRooms.get(newRoom).add(id);
            gui.updateClientRoom(id, newRoom);

            if (newRoom.equals("Sanh_Cho")) {
                sendControl(c.ip, c.port, "LEFT_ROOM");
            } else {
                // Kiểm tra xem người này có phải chủ phòng không
                boolean isHost = id.equals(roomOwners.get(newRoom));

                // Cấu trúc lệnh JOINED mới: JOINED:RoomName:IS_HOST (TRUE/FALSE)
                sendControl(c.ip, c.port, "JOINED:" + newRoom + ":" + (isHost ? "TRUE" : "FALSE"));

                // Gửi danh sách người dùng trong phòng
                StringBuilder userList = new StringBuilder("USER_LIST");
                List<String> members = chatRooms.get(newRoom);
                for (String memberId : members) {
                    ClientInfo info = clients.get(memberId);
                    if (info != null) {
                        userList.append(";").append(info.name);
                    }
                }
                sendControl(c.ip, c.port, userList.toString());

                // Báo cho người khác biết có người mới
                broadcastToRoom(newRoom, "USER_JOINED:" + c.name);
            }
        }
    }

    // Helper: Kiểm tra ID có phải chủ phòng RoomName không
    private boolean isHost(String roomName, String userId) {
        return roomName != null && userId.equals(roomOwners.get(roomName));
    }

    // Helper: Tìm ID theo tên trong 1 phòng cụ thể
    private String findIdByNameInRoom(String roomName, String name) {
        List<String> members = chatRooms.get(roomName);
        if (members == null) {
            return null;
        }

        for (String id : members) {
            ClientInfo info = clients.get(id);
            if (info != null && info.name.equals(name)) {
                return id;
            }
        }
        return null;
    }

    // Helper: Broadcast danh sách phòng cho TOÀN BỘ client đã login
    private void broadcastRoomListToAll() {
        StringBuilder sb = new StringBuilder("ROOMLIST");
        for (String r : chatRooms.keySet()) {
            sb.append(";").append(r);
        }
        String msg = sb.toString();

        for (ClientInfo c : clients.values()) {
            if (c.isApproved) {
                sendControl(c.ip, c.port, msg);
            }
        }
    }

    private void broadcastToRoom(String roomName, String msg) {
        List<String> members = chatRooms.get(roomName);
        if (members == null) {
            return;
        }

        for (String memberId : members) {
            ClientInfo info = clients.get(memberId);
            if (info != null) {
                sendControl(info.ip, info.port, msg);
            }
        }
    }

    // Helper gửi tin (UDP Wrapper)
    public void sendControl(InetAddress ip, int port, String msg) {
        try {
            RtpPacket p = new RtpPacket(AppConfig.TYPE_CONTROL, msg.getBytes());
            byte[] raw = p.toBytes();
            socket.send(new DatagramPacket(raw, raw.length, ip, port));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendRaw(InetAddress ip, int port, byte[] data) {
        try {
            socket.send(new DatagramPacket(data, data.length, ip, port));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Hàm gọi từ GUI Server (Admin Server)
    public void createRoom(String name) {
        if (!name.isEmpty() && !chatRooms.containsKey(name)) {
            chatRooms.put(name, new ArrayList<>());
            // Server tạo thì server là chủ (hoặc không ai là chủ)
            roomOwners.put(name, "SERVER");
            roomMutedUsers.put(name, new HashSet<>());

            gui.log("Server created room: " + name);
            broadcastRoomListToAll();
        }
    }

    public void approveClient(String id) {
        ClientInfo c = clients.get(id);
        if (c != null) {
            c.isApproved = true;
            sendControl(c.ip, c.port, "APPROVED");
            // Gửi danh sách phòng ngay khi approved
            StringBuilder sb = new StringBuilder("ROOMLIST");
            for (String r : chatRooms.keySet()) {
                sb.append(";").append(r);
            }
            sendControl(c.ip, c.port, sb.toString());
        }
    }

    // ... các hàm kickClient, addClientToTable giữ nguyên logic ...
    public void kickClient(String id) {
        ClientInfo c = clients.get(id);
        if (c != null) {
            // 1. Gửi lệnh báo cho Client biết mình bị kick
            sendControl(c.ip, c.port, "KICKED");

            // 2. Xóa khỏi phòng chat hiện tại
            if (chatRooms.containsKey(c.currentRoom)) {
                chatRooms.get(c.currentRoom).remove(id);
                // Báo cho người khác trong phòng
                if (!c.currentRoom.equals("Sanh_Cho")) {
                    broadcastToRoom(c.currentRoom, "USER_LEFT:" + c.name);
                }
            }

            // 3. Xóa hoàn toàn khỏi server
            clients.remove(id);
            gui.log("Admin đã kick thành viên: " + c.name);
        }
    }

    // Trong class ClientInfo (nằm cuối ServerCore.java)
    public static class ClientInfo {

        public InetAddress ip;
        public int port;
        public String name;
        public boolean isApproved = false;
        public String currentRoom = "Sanh_Cho";

        public ClientInfo(InetAddress ip, int port, String name) {
            this.ip = ip;
            this.port = port;
            this.name = name;
        }

        // --- THÊM HÀM NÀY ---
        public String getId() {
            return ip.getHostAddress() + ":" + port;
        }
    }
}
