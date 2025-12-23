package client;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class ClientGUI extends JFrame {
    private ClientCore core;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JLabel lblStatus;
    private DefaultListModel<String> listModel;
    private JList<String> roomList;
    
    // Chat screen components
    private JButton btnMicToggle;
    private JPanel pnlUsers;
    private Map<String, JLabel> userLabels = new HashMap<>();
    private boolean isMicOn = false;

    public ClientGUI() {
        super("Voice Chat Client");
        core = new ClientCore(this);
        setupUI();
    }

    private void setupUI() {
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // ==================== LOGIN SCREEN ====================
        JPanel pLogin = new JPanel(new BorderLayout(10, 10));
        pLogin.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel pLoginCenter = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JLabel lblTitle = new JLabel("VOICE CHAT", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitle.setForeground(new Color(41, 128, 185));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        pLoginCenter.add(lblTitle, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        pLoginCenter.add(new JLabel("Tên của bạn:"), gbc);
        
        JTextField txtName = new JTextField("User" + (int)(Math.random()*1000), 15);
        txtName.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        pLoginCenter.add(txtName, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        pLoginCenter.add(new JLabel("IP Server:"), gbc);
        
        JTextField txtIp = new JTextField("localhost", 15);
        txtIp.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        pLoginCenter.add(txtIp, gbc);
        
        JButton btnConn = new JButton("Kết nối");
        btnConn.setFont(new Font("Arial", Font.BOLD, 16));
        btnConn.setBackground(new Color(46, 204, 113));
        btnConn.setForeground(Color.WHITE);
        btnConn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        pLoginCenter.add(btnConn, gbc);
        
        btnConn.addActionListener(e -> core.connect(txtIp.getText(), txtName.getText()));
        
        pLogin.add(pLoginCenter, BorderLayout.CENTER);

        // ==================== ROOM LIST SCREEN ====================
        JPanel pRoom = new JPanel(new BorderLayout(10, 10));
        pRoom.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel lblRoomTitle = new JLabel("Chọn phòng chat", SwingConstants.CENTER);
        lblRoomTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblRoomTitle.setForeground(new Color(52, 73, 94));
        pRoom.add(lblRoomTitle, BorderLayout.NORTH);
        
        listModel = new DefaultListModel<>();
        roomList = new JList<>(listModel);
        roomList.setFont(new Font("Arial", Font.PLAIN, 16));
        roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(roomList);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 2));
        pRoom.add(scrollPane, BorderLayout.CENTER);
        
        JButton btnJoin = new JButton("Vào Phòng");
        btnJoin.setFont(new Font("Arial", Font.BOLD, 16));
        btnJoin.setBackground(new Color(52, 152, 219));
        btnJoin.setForeground(Color.WHITE);
        btnJoin.setFocusPainted(false);
        btnJoin.setPreferredSize(new Dimension(0, 45));
        pRoom.add(btnJoin, BorderLayout.SOUTH);
        
        btnJoin.addActionListener(e -> {
            if (roomList.getSelectedValue() != null) {
                core.joinRoom(roomList.getSelectedValue());
            }
        });

        // ==================== CHAT SCREEN ====================
        JPanel pChat = new JPanel(new BorderLayout(10, 10));
        pChat.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        pChat.setBackground(new Color(236, 240, 241));
        
        // Top panel - Room name
        JPanel pChatTop = new JPanel(new BorderLayout());
        pChatTop.setBackground(new Color(41, 128, 185));
        pChatTop.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblRoomName = new JLabel("Phòng: ", SwingConstants.CENTER);
        lblRoomName.setFont(new Font("Arial", Font.BOLD, 18));
        lblRoomName.setForeground(Color.WHITE);
        pChatTop.add(lblRoomName, BorderLayout.CENTER);
        pChat.add(pChatTop, BorderLayout.NORTH);
        
        // Center panel - Users list
        JPanel pChatCenter = new JPanel(new BorderLayout(5, 5));
        pChatCenter.setBackground(Color.WHITE);
        pChatCenter.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel lblUsersTitle = new JLabel("Người dùng trong phòng:");
        lblUsersTitle.setFont(new Font("Arial", Font.BOLD, 14));
        pChatCenter.add(lblUsersTitle, BorderLayout.NORTH);
        
        pnlUsers = new JPanel();
        pnlUsers.setLayout(new BoxLayout(pnlUsers, BoxLayout.Y_AXIS));
        pnlUsers.setBackground(Color.WHITE);
        JScrollPane scrollUsers = new JScrollPane(pnlUsers);
        scrollUsers.setBorder(null);
        pChatCenter.add(scrollUsers, BorderLayout.CENTER);
        
        pChat.add(pChatCenter, BorderLayout.CENTER);
        
        // Bottom panel - Controls
        JPanel pChatBottom = new JPanel(new GridLayout(2, 1, 5, 5));
        pChatBottom.setBackground(new Color(236, 240, 241));
        
        btnMicToggle = new JButton("🎤 BẬT MIC");
        btnMicToggle.setFont(new Font("Arial", Font.BOLD, 16));
        btnMicToggle.setBackground(new Color(46, 204, 113));
        btnMicToggle.setForeground(Color.WHITE);
        btnMicToggle.setFocusPainted(false);
        btnMicToggle.setPreferredSize(new Dimension(0, 50));
        btnMicToggle.addActionListener(e -> toggleMic());
        
        JButton btnBack = new JButton("Rời phòng");
        btnBack.setFont(new Font("Arial", Font.BOLD, 14));
        btnBack.setBackground(new Color(231, 76, 60));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setPreferredSize(new Dimension(0, 40));
        btnBack.addActionListener(e -> core.leaveRoom());
        
        pChatBottom.add(btnMicToggle);
        pChatBottom.add(btnBack);
        pChat.add(pChatBottom, BorderLayout.SOUTH);

        // Add all screens
        mainPanel.add(pLogin, "LOGIN");
        mainPanel.add(pRoom, "ROOM");
        mainPanel.add(pChat, "CHAT");
        
        // Status bar
        lblStatus = new JLabel("Sẵn sàng");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        lblStatus.setFont(new Font("Arial", Font.PLAIN, 12));
        
        add(mainPanel, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);
        
        setSize(450, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void toggleMic() {
        isMicOn = !isMicOn;
        if (isMicOn) {
            btnMicToggle.setText("🔇 TẮT MIC");
            btnMicToggle.setBackground(new Color(231, 76, 60));
            core.enableMic();
        } else {
            btnMicToggle.setText("🎤 BẬT MIC");
            btnMicToggle.setBackground(new Color(46, 204, 113));
            core.disableMic();
        }
    }

    public void setStatus(String s) { 
        lblStatus.setText(s); 
    }
    
    public void showScreen(String name) { 
        cardLayout.show(mainPanel, name);
        if (name.equals("CHAT")) {
            // Reset mic state when entering chat
            isMicOn = false;
            btnMicToggle.setText("🎤 BẬT MIC");
            btnMicToggle.setBackground(new Color(46, 204, 113));
        }
    }
    
    public void updateRoomList(String msg) {
        listModel.clear();
        String[] rooms = msg.split(";");
        for (int i = 1; i < rooms.length; i++) {
            listModel.addElement(rooms[i]);
        }
    }

    // Hiển thị người dùng đang nói
    public void updateUserSpeaking(String userId, boolean isSpeaking) {
        SwingUtilities.invokeLater(() -> {
            JLabel label = userLabels.get(userId);
            if (label == null && isSpeaking) {
                // Tạo label mới cho user
                label = new JLabel("👤 " + userId);
                label.setFont(new Font("Arial", Font.PLAIN, 16));
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                label.setOpaque(true);
                label.setBackground(Color.WHITE);
                userLabels.put(userId, label);
                pnlUsers.add(label);
                pnlUsers.revalidate();
                pnlUsers.repaint();
            }
            
            if (label != null) {
                if (isSpeaking) {
                    label.setBackground(new Color(46, 204, 113, 100));
                    label.setForeground(new Color(27, 94, 32));
                    label.setFont(new Font("Arial", Font.BOLD, 16));
                    label.setText("🔊 " + userId + " (đang nói)");
                } else {
                    label.setBackground(Color.WHITE);
                    label.setForeground(Color.BLACK);
                    label.setFont(new Font("Arial", Font.PLAIN, 16));
                    label.setText("👤 " + userId);
                }
            }
        });
    }

    // Xóa user khỏi danh sách
    public void removeUser(String userId) {
        SwingUtilities.invokeLater(() -> {
            JLabel label = userLabels.remove(userId);
            if (label != null) {
                pnlUsers.remove(label);
                pnlUsers.revalidate();
                pnlUsers.repaint();
            }
        });
    }

    // Clear tất cả users
    public void clearUsers() {
        SwingUtilities.invokeLater(() -> {
            pnlUsers.removeAll();
            userLabels.clear();
            pnlUsers.revalidate();
            pnlUsers.repaint();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientGUI());
    }
}