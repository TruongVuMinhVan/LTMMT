package client;

import common.AppConfig;
import common.RtpPacket;
import java.net.*;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class ClientCore {
    private DatagramSocket socket;
    private InetAddress serverIp;
    private ClientGUI gui;
    private AudioService audioService;
    private boolean isChatting = false;
    private boolean isMicEnabled = false;
    
    // Track speaking users with timeout
    private Map<String, Long> speakingUsers = new ConcurrentHashMap<>();
    private static final long SPEAKING_TIMEOUT = 500; // 500ms

    public ClientCore(ClientGUI gui) {
        this.gui = gui;
        this.audioService = new AudioService();
        try {
            socket = new DatagramSocket();
            new Thread(this::listenLoop).start();
            new Thread(this::checkSpeakingTimeout).start();
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
    }

    private void listenLoop() {
        byte[] buffer = new byte[AppConfig.BUFFER_SIZE];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        
        while (true) {
            try {
                socket.receive(packet);
                byte[] rawData = Arrays.copyOf(packet.getData(), packet.getLength());
                int type = rawData[0];

                if (type == AppConfig.TYPE_AUDIO) {
                    if (isChatting) {
                        Object[] result = RtpPacket.unpackAudioWithId(rawData);
                        String speakerId = (String) result[0];
                        byte[] audioData = (byte[]) result[1];
                        
                        // Đánh dấu user đang nói
                        markUserSpeaking(speakerId);
                        
                        // Phát âm thanh
                        audioService.playAudioForUser(speakerId, audioData);
                    }
                } else if (type == AppConfig.TYPE_CONTROL) {
                    RtpPacket rtp = new RtpPacket(packet);
                    processCommand(rtp.getTextContent());
                }
            } catch (Exception e) { 
                e.printStackTrace(); 
            }
        }
    }

    private void markUserSpeaking(String userId) {
        long currentTime = System.currentTimeMillis();
        Long lastTime = speakingUsers.get(userId);
        
        // Nếu đây là lần đầu user nói hoặc đã im lặng một lúc
        if (lastTime == null || (currentTime - lastTime) > SPEAKING_TIMEOUT) {
            gui.updateUserSpeaking(userId, true);
        }
        
        speakingUsers.put(userId, currentTime);
    }

    private void checkSpeakingTimeout() {
        while (true) {
            try {
                Thread.sleep(100); // Check mỗi 100ms
                long currentTime = System.currentTimeMillis();
                
                for (Map.Entry<String, Long> entry : speakingUsers.entrySet()) {
                    String userId = entry.getKey();
                    long lastSpeakTime = entry.getValue();
                    
                    // Nếu user không nói trong SPEAKING_TIMEOUT ms
                    if (currentTime - lastSpeakTime > SPEAKING_TIMEOUT) {
                        gui.updateUserSpeaking(userId, false);
                        speakingUsers.remove(userId);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void connect(String ip, String name) {
        try {
            serverIp = InetAddress.getByName(ip);
            send("LOGIN:" + name);
            gui.setStatus("Đang chờ duyệt...");
        } catch (Exception e) { 
            gui.setStatus("Lỗi IP"); 
        }
    }
    
    public void joinRoom(String room) { 
        send("JOIN:" + room); 
    }
    
    public void leaveRoom() { 
        isChatting = false;
        isMicEnabled = false;
        audioService.stopMic();
        speakingUsers.clear();
        gui.clearUsers();
        send("LEAVE"); 
    }
    
    // ===== 2 METHOD QUAN TRỌNG =====
    public void enableMic() {
        if (isChatting && !isMicEnabled) {
            isMicEnabled = true;
            audioService.startMic(socket, serverIp);
            gui.setStatus("Mic: BẬT");
        }
    }
    
    public void disableMic() {
        if (isMicEnabled) {
            isMicEnabled = false;
            audioService.stopMic();
            gui.setStatus("Mic: TẮT");
        }
    }
    // ================================
    
    private void send(String msg) {
        try {
            RtpPacket p = new RtpPacket(AppConfig.TYPE_CONTROL, msg.getBytes());
            byte[] raw = p.toBytes();
            socket.send(new DatagramPacket(raw, raw.length, serverIp, AppConfig.SERVER_PORT));
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
    }

    private void processCommand(String msg) {
        SwingUtilities.invokeLater(() -> {
            if (msg.equals("APPROVED")) {
                gui.showScreen("ROOM");
            } 
            else if (msg.equals("KICKED")) {
                isChatting = false;
                isMicEnabled = false;
                audioService.stopMic();
                speakingUsers.clear();
                gui.clearUsers();
                gui.showScreen("LOGIN");
                JOptionPane.showMessageDialog(gui, "Bạn đã bị kick khỏi server!");
            }
            else if (msg.startsWith("ROOMLIST")) {
                gui.updateRoomList(msg);
            }
            else if (msg.startsWith("JOINED:")) {
                isChatting = true;
                String roomName = msg.split(":")[1];
                gui.showScreen("CHAT");
                gui.setStatus("Phòng: " + roomName + " | Mic: TẮT");
                speakingUsers.clear();
                gui.clearUsers();
            }
            else if (msg.equals("LEFT_ROOM")) {
                isChatting = false;
                isMicEnabled = false;
                audioService.stopMic();
                speakingUsers.clear();
                gui.clearUsers();
                gui.showScreen("ROOM");
                gui.setStatus("Đã rời phòng");
            }
        });
    }
}