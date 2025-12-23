package server;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ServerGUI extends JFrame {
    private ServerCore core;
    
    // Components User
    private DefaultTableModel tableModel;
    private JTable userTable;
    
    // Components Room
    private DefaultListModel<String> roomListModel;
    private JList<String> roomList;
    
    // Logs
    private JTextArea logArea;
    
    // Timer để tự động refresh giao diện
    private Timer refreshTimer;

    public ServerGUI() {
        super("Server Manager - Administrator Dashboard");
        setupUI();
        core = new ServerCore(this);
        
        // Start Timer: Cập nhật danh sách phòng mỗi 2 giây
        // (Để Admin nhìn thấy ngay khi có Client tạo phòng)
        refreshTimer = new Timer(2000, e -> refreshRoomListFromCore());
        refreshTimer.start();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        ((JPanel)getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        // ==================================================
        // PANEL TRÁI: QUẢN LÝ NGƯỜI DÙNG (USER MANAGER)
        // ==================================================
        JPanel pLeft = new JPanel(new BorderLayout(5, 5));
        pLeft.setBorder(BorderFactory.createTitledBorder(null, "Danh sách User", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", Font.BOLD, 12), Color.BLUE));
        
        tableModel = new DefaultTableModel(new String[]{"ID", "Tên", "Trạng thái", "Phòng"}, 0);
        userTable = new JTable(tableModel);
        pLeft.add(new JScrollPane(userTable), BorderLayout.CENTER);

        JPanel pUserBtns = new JPanel(new GridLayout(1, 2, 5, 5));
        JButton btnApprove = new JButton("Duyệt (Login)");
        JButton btnKick = new JButton("KICK USER");
        btnKick.setForeground(Color.RED);
        
        pUserBtns.add(btnApprove);
        pUserBtns.add(btnKick);
        pLeft.add(pUserBtns, BorderLayout.SOUTH);

        // ==================================================
        // PANEL PHẢI: QUẢN LÝ PHÒNG (ROOM MANAGER)
        // ==================================================
        JPanel pRight = new JPanel(new BorderLayout(5, 5));
        pRight.setBorder(BorderFactory.createTitledBorder(null, "Danh sách Phòng", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", Font.BOLD, 12), new Color(0, 100, 0)));
        pRight.setPreferredSize(new Dimension(250, 0));

        roomListModel = new DefaultListModel<>();
        roomList = new JList<>(roomListModel);
        pRight.add(new JScrollPane(roomList), BorderLayout.CENTER);

        JPanel pRoomControls = new JPanel(new GridLayout(3, 1, 5, 5));
        
        JButton btnCreateRoom = new JButton("Server Tạo Phòng");
        JButton btnDeleteRoom = new JButton("Giải tán Phòng");
        btnDeleteRoom.setForeground(Color.RED);
        JButton btnRefresh = new JButton("Làm mới DS");

        pRoomControls.add(btnCreateRoom);
        pRoomControls.add(btnDeleteRoom);
        pRoomControls.add(btnRefresh);
        pRight.add(pRoomControls, BorderLayout.SOUTH);

        // ==================================================
        // LOGS AREA (BOTTOM)
        // ==================================================
        logArea = new JTextArea(6, 50);
        logArea.setEditable(false);
        JScrollPane scrollLog = new JScrollPane(logArea);
        scrollLog.setBorder(BorderFactory.createTitledBorder("System Logs"));

        // ==================================================
        // ADD TO SPLIT PANE (Chia đôi màn hình)
        // ==================================================
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pLeft, pRight);
        splitPane.setResizeWeight(0.7); // Bên trái chiếm 70%
        splitPane.setDividerLocation(450);

        add(splitPane, BorderLayout.CENTER);
        add(scrollLog, BorderLayout.SOUTH);

        // ==================================================
        // ACTION LISTENERS
        // ==================================================

        // 1. Duyệt User
        btnApprove.addActionListener(e -> {
            int row = userTable.getSelectedRow();
            if (row != -1) {
                String id = (String) tableModel.getValueAt(row, 0);
                core.approveClient(id);
                tableModel.setValueAt("Đã duyệt", row, 2);
            }
        });

        // 2. Kick User (Server Admin Kick)
        btnKick.addActionListener(e -> {
            int row = userTable.getSelectedRow();
            if (row != -1) {
                String id = (String) tableModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn đuổi user này?");
                if (confirm == JOptionPane.YES_OPTION) {
                    core.kickClient(id);
                    tableModel.removeRow(row);
                }
            }
        });

        // 3. Server Tạo Phòng
        btnCreateRoom.addActionListener(e -> {
            String roomName = JOptionPane.showInputDialog(this, "Nhập tên phòng Server muốn tạo:");
            if (roomName != null && !roomName.trim().isEmpty()) {
                core.createRoom(roomName.trim());
                refreshRoomListFromCore();
            }
        });

        // 4. Server Giải Tán Phòng (Force Delete)
        btnDeleteRoom.addActionListener(e -> {
            String selectedRoom = roomList.getSelectedValue();
            if (selectedRoom == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn phòng cần xóa!");
                return;
            }
            if (selectedRoom.equals("Sanh_Cho")) {
                JOptionPane.showMessageDialog(this, "Không thể xóa Sảnh Chờ!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, 
                "CẢNH BÁO: Xóa phòng sẽ đuổi tất cả user trong đó về sảnh.\nTiếp tục?", 
                "Xóa phòng: " + selectedRoom, JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                // Logic xóa phòng từ phía Server (Giả lập Client END_ROOM nhưng quyền lực hơn)
                forceDeleteRoom(selectedRoom);
            }
        });
        
        btnRefresh.addActionListener(e -> refreshRoomListFromCore());
        
        setSize(800, 600); 
        setDefaultCloseOperation(EXIT_ON_CLOSE); 
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // --- HELPER: Đồng bộ danh sách phòng từ Core sang GUI ---
    private void refreshRoomListFromCore() {
        if (core == null || core.chatRooms == null) return;
        
        Set<String> currentRooms = core.chatRooms.keySet();
        
        // Chỉ update nếu có sự thay đổi về số lượng để tránh nháy giật
        if (currentRooms.size() != roomListModel.getSize()) {
            roomListModel.clear();
            for (String r : currentRooms) {
                // Hiện thêm số lượng người trong phòng
                int size = core.chatRooms.get(r).size();
                roomListModel.addElement(r); // Hoặc: r + " (" + size + ")"
            }
        }
    }

    // --- HELPER: Server Admin xóa phòng ---
    private void forceDeleteRoom(String roomName) {
        // 1. Lấy danh sách người trong phòng
        List<String> members = new ArrayList<>(core.chatRooms.get(roomName));
        
        // 2. Đẩy từng người về Sảnh Chờ
        for (String memberId : members) {
            ServerCore.ClientInfo info = core.clients.get(memberId);
            if (info != null) {
                core.sendControl(info.ip, info.port, "ROOM_CLOSED"); // Báo client
                core.switchRoom(info, memberId, "Sanh_Cho"); // Chuyển logic server
            }
        }
        
        // 3. Xóa phòng khỏi Map
        core.chatRooms.remove(roomName);
        log("ADMIN: Đã giải tán phòng " + roomName);
        
        // 4. Cập nhật lại danh sách cho tất cả
        // (Do core.createRoom có broadcast nhưng remove thì phải tự làm)
        refreshRoomListFromCore();
        // Broadcast lại danh sách phòng mới cho toàn server
        StringBuilder sb = new StringBuilder("ROOMLIST");
        for (String r : core.chatRooms.keySet()) sb.append(";").append(r);
        String msg = sb.toString();
        
        for (ServerCore.ClientInfo c : core.clients.values()) {
            if (c.isApproved) core.sendControl(c.ip, c.port, msg);
        }
    }

    // --- Public Methods cho ServerCore gọi ---
    
    public void log(String msg) { 
        SwingUtilities.invokeLater(() -> {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        }); 
    }
    
    public void addClientToTable(ServerCore.ClientInfo c) { 
        SwingUtilities.invokeLater(() -> tableModel.addRow(new Object[]{c.getId(), c.name, "Chờ duyệt", "Sanh_Cho"})); 
    }
    
    public void updateClientRoom(String id, String room) { 
        SwingUtilities.invokeLater(() -> { 
            for(int i=0; i<tableModel.getRowCount(); i++) {
                if(tableModel.getValueAt(i, 0).equals(id)) {
                    tableModel.setValueAt(room, i, 3);
                    // Cập nhật trạng thái user trong bảng
                    tableModel.setValueAt("Approved", i, 2);
                }
            }
            // Trigger refresh list phòng để cập nhật số lượng (nếu muốn)
            refreshRoomListFromCore();
        }); 
    }

    public static void main(String[] args) { 
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored){}
        new ServerGUI(); 
    }
}