package bai10;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel {
    private List<Car> cars = new ArrayList<>();
    private List<Obstacle> obstacles = new ArrayList<>();
    private GameClient client;
    private int myCarId = -1;
    
    // Nút Bấm
    private JButton btnReady;
    private JButton btnReset; // Nút Reset mới
    
    private int gameState = 0; 
    private int timerDisplay = 0; 
    private int maxDistance = 3000; 
    private String winnerText = "";

    private final int LANE_WIDTH = 100;
    private final int NUM_LANES = 5;
    private final int PANEL_HEIGHT = 600;

    public GamePanel() {
        setLayout(null);
        setPreferredSize(new Dimension(LANE_WIDTH * NUM_LANES, PANEL_HEIGHT));
        setBackground(new Color(100, 149, 237)); 

        // --- NÚT READY ---
        btnReady = new JButton("BẮT ĐẦU / SẴN SÀNG");
        btnReady.setBounds(150, PANEL_HEIGHT - 100, 200, 40);
        btnReady.setBackground(Color.ORANGE);
        btnReady.setFont(new Font("Arial", Font.BOLD, 14));
        btnReady.addActionListener(e -> {
            client.sendCommand("READY");
            btnReady.setBackground(Color.GREEN);
            btnReady.setText("ĐÃ SẴN SÀNG...");
            this.requestFocus();
        });
        add(btnReady);
        
        // --- NÚT RESET ---
        btnReset = new JButton("CHƠI LẠI (RESET)");
        btnReset.setBounds(150, PANEL_HEIGHT - 150, 200, 50); // Hiện ở giữa khi thắng
        btnReset.setBackground(Color.CYAN);
        btnReset.setFont(new Font("Arial", Font.BOLD, 16));
        btnReset.setVisible(false); // Ẩn mặc định
        btnReset.addActionListener(e -> {
            client.sendCommand("RESET");
            this.requestFocus();
        });
        add(btnReset);

        client = new GameClient(this);
        
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) client.sendCommand("PRESS_LEFT");
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) client.sendCommand("PRESS_RIGHT");
                if (e.getKeyCode() == KeyEvent.VK_UP) client.sendCommand("PRESS_UP");
                if (e.getKeyCode() == KeyEvent.VK_DOWN) client.sendCommand("PRESS_DOWN");
            }
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) client.sendCommand("RELEASE_LEFT");
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) client.sendCommand("RELEASE_RIGHT");
                if (e.getKeyCode() == KeyEvent.VK_UP) client.sendCommand("RELEASE_UP");
                if (e.getKeyCode() == KeyEvent.VK_DOWN) client.sendCommand("RELEASE_DOWN");
            }
        });
        
        setFocusable(true);
        SwingUtilities.invokeLater(() -> client.connect());
    }

    public void setMyCarId(int id) { this.myCarId = id; }

    public void updateState(String state) {
        cars.clear();
        obstacles.clear();
        winnerText = "";
        
        if (state == null || state.isEmpty()) return;

        String[] tokens = state.split(";");
        for (String t : tokens) {
            String[] parts = t.split(" ");
            
            if (parts[0].equals("STATUS")) {
                gameState = Integer.parseInt(parts[1]);
                timerDisplay = Integer.parseInt(parts[2]);
                
                // LOGIC HIỂN THỊ NÚT
                if (gameState == 0) { // WAITING
                    btnReady.setVisible(true);
                    btnReset.setVisible(false);
                    if (!btnReady.getText().contains("ĐÃ")) {
                        btnReady.setText("BẮT ĐẦU / SẴN SÀNG");
                        btnReady.setBackground(Color.ORANGE);
                    }
                } 
                else if (gameState == 3) { // FINISHED
                    btnReady.setVisible(false);
                    btnReset.setVisible(true); // Hiện nút Reset
                }
                else { // RACING
                    btnReady.setVisible(false);
                    btnReset.setVisible(false);
                }
            }
            else if (parts[0].equals("WINNER")) {
                if(t.length() > 7) winnerText = t.substring(7);
            }
            else if (parts[0].equals("META")) {
                maxDistance = Integer.parseInt(parts[1]);
            }
            else if (parts[0].equals("CAR")) {
                int id = Integer.parseInt(parts[1]);
                String colorName = parts[2];
                double x = Double.parseDouble(parts[3]);
                double pos = Double.parseDouble(parts[4]);
                boolean active = parts[5].equals("1");
                boolean ready = parts[6].equals("1");
                double speed = (parts.length > 7) ? Double.parseDouble(parts[7]) : 0;
                boolean finished = (parts.length > 8) && parts[8].equals("1");
                
                Car c = new Car(id, colorName, 0); 
                c.x = x; 
                c.position = pos;
                c.active = active;
                c.isReady = ready;
                c.currentSpeed = speed;
                c.finished = finished;
                cars.add(c);
            } 
            else if (parts[0].equals("OBS")) {
                int type = Integer.parseInt(parts[1]);
                double x = Double.parseDouble(parts[2]);
                double pos = Double.parseDouble(parts[3]);
                obstacles.add(new Obstacle(x, pos, type));
            }
        }
        repaint();
    }

    private int worldToScreenY(double objectPos, double cameraPos) {
        double scale = 10.0; 
        int screenBaseY = PANEL_HEIGHT - 100;
        return (int) (screenBaseY - (objectPos - cameraPos) * scale);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double cameraPos = 0;
        if (myCarId != -1) {
            for (Car c : cars) {
                if (c.id == myCarId) {
                    cameraPos = c.position;
                    break;
                }
            }
        }
        if (gameState == 0) cameraPos = 0;

        // VẼ ĐƯỜNG & ĐÍCH
        int finishY = worldToScreenY(maxDistance, cameraPos);
        if (finishY < PANEL_HEIGHT + 500 && finishY > -500) {
            g2.setColor(new Color(255, 255, 255)); 
            for (int i=0; i<NUM_LANES*2; i++) {
                 if (i%2==0) g2.setColor(Color.BLACK); else g2.setColor(Color.WHITE);
                 g2.fillRect(i * 50, finishY - 50, 50, 50);
            }
            g2.setColor(Color.WHITE); 
            g2.setFont(new Font("Arial", Font.BOLD, 30));
            g2.drawString("FINISH", getWidth()/2 - 50, finishY - 60);
        }

        g2.setColor(Color.ORANGE);
        Stroke dashed = new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{9}, 0);
        g2.setStroke(dashed);
        for (int i = 1; i < NUM_LANES; i++) {
             g2.drawLine(i * LANE_WIDTH, 0, i * LANE_WIDTH, PANEL_HEIGHT);
        }
        g2.setStroke(new BasicStroke(1));

        // VẼ VẬT CẢN
        for (Obstacle o : obstacles) {
            int yScreen = worldToScreenY(o.position, cameraPos);
            if (yScreen > -50 && yScreen < PANEL_HEIGHT + 50) {
                int xCenter = (int) o.x;
                if (o.type == 0) { 
                    int[] xPoints = {xCenter - 25, xCenter + 25, xCenter + 15, xCenter - 15};
                    int[] yPoints = {yScreen, yScreen, yScreen + 30, yScreen + 30};
                    g2.setColor(Color.YELLOW);
                    g2.fillPolygon(xPoints, yPoints, 4);
                    g2.setColor(Color.BLACK);
                    g2.drawPolygon(xPoints, yPoints, 4);
                } else if (o.type == 1) { 
                    g2.setColor(Color.GRAY);
                    g2.fillOval(xCenter - 20, yScreen, 40, 30);
                } else if (o.type == 2) { 
                    g2.setColor(Color.BLACK);
                    g2.fillOval(xCenter - 25, yScreen + 10, 50, 20);
                }
            }
        }

        // VẼ XE
        for (Car c : cars) {
            int yScreen = worldToScreenY(c.position, cameraPos);
            if (yScreen > -100 && yScreen < PANEL_HEIGHT + 100) {
                int xCenter = (int) c.x;
                int[] xTri = {xCenter, xCenter + 25, xCenter - 25};
                int[] yTri = {yScreen - 30, yScreen + 20, yScreen + 20};

                if (!c.active) {
                    g2.setColor(Color.DARK_GRAY);
                    g2.fillPolygon(xTri, yTri, 3);
                    g2.setColor(Color.RED);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawLine(xCenter - 20, yScreen - 20, xCenter + 20, yScreen + 20);
                    g2.drawLine(xCenter + 20, yScreen - 20, xCenter - 20, yScreen + 20);
                    g2.setStroke(new BasicStroke(1));
                } else {
                    g2.setColor(c.color);
                    g2.fillPolygon(xTri, yTri, 3);
                    g2.setColor(Color.BLACK);
                    g2.drawPolygon(xTri, yTri, 3);
                    if (c.finished) {
                        g2.setColor(Color.CYAN);
                        g2.drawString("WIN!", xCenter-20, yScreen-50);
                    }
                }
                if (c.id == myCarId) {
                    g2.setColor(Color.WHITE);
                    g2.drawString("YOU", xCenter - 10, yScreen + 35);
                }
            }
        }

        // UI OVERLAY
        if (gameState == 1) { 
            g2.setFont(new Font("Arial", Font.BOLD, 60));
            g2.setColor(Color.RED);
            g2.drawString("" + timerDisplay, getWidth()/2 - 20, PANEL_HEIGHT/2);
        } 
        else if (gameState == 3) { 
            // HIỆN THÔNG BÁO THẮNG
            g2.setColor(new Color(0, 0, 0, 200));
            g2.fillRect(0, PANEL_HEIGHT/2 - 100, getWidth(), 200);
            
            g2.setFont(new Font("Arial", Font.BOLD, 30));
            g2.setColor(Color.YELLOW);
            g2.drawString(winnerText, 50, PANEL_HEIGHT/2);
            
            // Nút Reset sẽ hiện đè lên đây
        }

        if (myCarId != -1) {
             Car myCar = null;
            for(Car c : cars) if(c.id == myCarId) myCar = c;
            
            if (myCar != null) {
                g2.setColor(new Color(0, 0, 0, 150));
                g2.fillRoundRect(10, 10, 180, 80, 20, 20);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                g2.drawString("XE SỐ: " + (myCarId + 1), 20, 35);
                
                if (myCar.active) {
                    g2.setFont(new Font("Arial", Font.BOLD, 22));
                    g2.setColor(Color.GREEN);
                    int displaySpeed = (int)(myCar.currentSpeed * 150); 
                    g2.drawString(displaySpeed + " km/h", 20, 65);
                    g2.setFont(new Font("Arial", Font.PLAIN, 12));
                    g2.setColor(Color.LIGHT_GRAY);
                    int remain = (int)(maxDistance - myCar.position);
                    if (remain < 0) remain = 0;
                    g2.drawString("Đích: " + remain + "m", 20, 85);
                } else {
                    g2.setColor(Color.RED);
                    g2.drawString("XE HỎNG!", 20, 65);
                }
            }
        }
    }
    
    // HÀM MAIN ĐỂ CHẠY
    public static void main(String[] args) {
        JFrame frame = new JFrame("Đua Xe Online - Reset Update");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new GamePanel());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}