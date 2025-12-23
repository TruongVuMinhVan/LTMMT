package BT02;

/**
 *
 * @author TruongVuMinhVan_3646
 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.*;
import java.util.Enumeration;

public class MulticastChatGUI extends JFrame {
    private static final String MULTICAST_GROUP = "224.1.1.1";
    private static final int PORT = 4444;
    private static final int MAX_LEN = 1024;

    // Các thành phần GUI
    private JTextField groupIDField;
    private JTextField portField;
    private JTextField usernameField;
    private JTextArea messageInputArea;
    private JTextArea chatArea;
    private JButton sendButton;
    
    // Các thành phần mạng
    private MulticastSocket socket;
    private InetAddress group;
    private String username;
    private Thread receiverThread;

    public MulticastChatGUI() {
        super("Multicast Chat");
        initializeGUI();
        
        // Khởi tạo kết nối ngay sau khi GUI được tạo
        // Tên người dùng sẽ được lấy từ usernameField khi nhấn Gửi lần đầu.
        
        // Thiết lập sự kiện đóng cửa sổ
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                disconnectAndExit();
            }
        });
        
        // Gắn sự kiện gửi tin nhắn
        sendButton.addActionListener(new SendButtonListener());
        
        // Cho phép gửi tin nhắn khi nhấn Enter trong JTextArea (cần xử lý phức tạp hơn, 
        // ở đây ta đơn giản hóa bằng cách chỉ focus vào sendButton)
        messageInputArea.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "none"); 
        
        setVisible(true);
    }
    
    private void initializeGUI() {
        // Thiết lập khung chính
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- 1. Top Panel: Group ID, Port, Username ---
        JPanel infoPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        
        // Group ID
        infoPanel.add(new JLabel("Group ID"));
        groupIDField = new JTextField(MULTICAST_GROUP + " - Địa chỉ multicast");
        groupIDField.setEditable(false);
        infoPanel.add(groupIDField);

        // Port
        infoPanel.add(new JLabel("Port"));
        portField = new JTextField(String.valueOf(PORT) + " - Port để gửi và nhận dữ liệu");
        portField.setEditable(false);
        infoPanel.add(portField);

        // Username
        infoPanel.add(new JLabel("Username"));
        usernameField = new JTextField("Nhập tên người dùng");
        infoPanel.add(usernameField);
        
        mainPanel.add(infoPanel, BorderLayout.NORTH);

        // --- 2. Middle Panel: Message Input và Send Button ---
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        
        // Send Button (Bên trái)
        sendButton = new JButton("Send");
        JPanel sendButtonPanel = new JPanel(new GridBagLayout());
        sendButtonPanel.add(sendButton);
        sendButtonPanel.setPreferredSize(new Dimension(80, 100)); // Chiều rộng cố định cho nút Send
        
        // Message Input (Ở giữa)
        messageInputArea = new JTextArea("Nhập dữ liệu gửi đến nhóm chat");
        JScrollPane inputScrollPane = new JScrollPane(messageInputArea);
        inputScrollPane.setPreferredSize(new Dimension(0, 80)); // Chiều cao cố định
        
        inputPanel.add(sendButtonPanel, BorderLayout.WEST);
        inputPanel.add(inputScrollPane, BorderLayout.CENTER);

        mainPanel.add(inputPanel, BorderLayout.CENTER);

        // --- 3. Bottom Panel: Chat Display Area ---
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        chatScrollPane.setBorder(BorderFactory.createTitledBorder("Hiển thị nội dung của nhóm chat"));
        chatScrollPane.setPreferredSize(new Dimension(0, 200)); // Chiều cao cố định
        
        mainPanel.add(chatScrollPane, BorderLayout.SOUTH);
        
        // Hoàn thiện JFrame
        add(mainPanel);
        pack(); // Kích thước khung tự động theo các thành phần
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // Lắng nghe nút Gửi
    private class SendButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (username == null) {
                // Lần gửi đầu tiên: Lấy username và khởi tạo kết nối
                String inputUsername = usernameField.getText().trim();
                if (inputUsername.isEmpty() || inputUsername.equalsIgnoreCase("Nhập tên người dùng")) {
                    JOptionPane.showMessageDialog(MulticastChatGUI.this, "Vui lòng nhập tên người dùng.", "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                username = inputUsername;
                usernameField.setEditable(false); // Khóa trường Username
                
                try {
                    startNetworkConnection();
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(MulticastChatGUI.this, "Không thể kết nối mạng: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            }
            
            // Gửi tin nhắn sau khi kết nối đã được thiết lập
            String msg = messageInputArea.getText();
            if (!msg.trim().isEmpty() && !msg.equalsIgnoreCase("Nhập dữ liệu gửi đến nhóm chat")) {
                try {
                    sendMessage(msg);
                } catch (IOException ex) {
                    chatArea.append("Lỗi gửi tin: " + ex.getMessage() + "\n");
                }
            }
            messageInputArea.setText("");
            messageInputArea.requestFocus();
        }
    }
    
    // --- Logic Mạng ---
    private void startNetworkConnection() throws IOException {
        group = InetAddress.getByName(MULTICAST_GROUP);
        socket = new MulticastSocket(PORT);
        
        // Khắc phục cảnh báo deprecated API và đảm bảo hoạt động Multicast
        NetworkInterface netIf = getLocalNetworkInterface();
        if (netIf == null) {
            System.out.println("Cảnh báo: Không tìm thấy Network Interface, sử dụng joinGroup() deprecated.");
            socket.joinGroup(group); 
        } else {
            socket.joinGroup(group); 
            System.out.println("Tham gia nhóm Multicast qua giao diện: " + netIf.getDisplayName());
        }

        socket.setTimeToLive(1); 
        
        // Khởi tạo luồng nhận
        receiverThread = new Thread(new ReceiverTask());
        receiverThread.start();
        
        // Gửi thông báo tham gia
        sendMessage(username + " đã tham gia nhóm chat.");
    }
    
    private NetworkInterface getLocalNetworkInterface() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                // Bỏ qua loopback và giao diện ảo, tìm giao diện đang hoạt động
                if (iface.isUp() && !iface.isLoopback()) { 
                    return iface;
                }
            }
        } catch (SocketException e) {
            System.err.println("Lỗi tìm kiếm Network Interface: " + e.getMessage());
        }
        return null;
    }

    private void sendMessage(String message) throws IOException {
        String fullMessage = "[" + username + "]: " + message;
        byte[] data = fullMessage.getBytes();
        DatagramPacket packet = new DatagramPacket(data, data.length, group, PORT);
        socket.send(packet);
    }
    
    private void disconnectAndExit() {
        if (username != null) {
            try {
                sendMessage(username + " đã rời khỏi nhóm chat.");
                if (socket != null && group != null) {
                    socket.leaveGroup(group);
                    socket.close();
                }
                if (receiverThread != null) {
                    receiverThread.interrupt();
                }
            } catch (IOException ex) {
                System.err.println("Lỗi khi đóng socket: " + ex.getMessage());
            }
        }
        dispose();
        System.exit(0);
    }
    
    // Lớp Runnable cho Luồng Nhận
    private class ReceiverTask implements Runnable {
        @Override
        public void run() {
            try {
                byte[] buffer = new byte[MAX_LEN];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                
                while (!Thread.currentThread().isInterrupted()) {
                    socket.receive(packet);
                    String receivedMessage = new String(packet.getData(), 0, packet.getLength());
                    
                    // Cập nhật GUI trên Event Dispatch Thread
                    SwingUtilities.invokeLater(() -> chatArea.append(receivedMessage + "\n"));
                }
            } catch (IOException e) {
                if (!socket.isClosed()) {
                    SwingUtilities.invokeLater(() -> chatArea.append("Lỗi nhận tin nhắn: " + e.getMessage() + "\n"));
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MulticastChatGUI());
    }
}