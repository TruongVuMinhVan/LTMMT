package bai10;

import java.io.*;
import java.net.*;
import javax.swing.*;

public class GameClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private GamePanel panel;

    public GameClient(GamePanel panel) {
        this.panel = panel;
    }

    public void connect() {
        try {
            String serverIP = JOptionPane.showInputDialog(panel, "Nhập IP Server:", "127.0.0.1");
            if (serverIP == null || serverIP.isEmpty()) serverIP = "127.0.0.1";

            socket = new Socket(serverIP, 12345);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        if (line.startsWith("CONNECTED")) {
                            int myId = Integer.parseInt(line.split(" ")[1]);
                            panel.setMyCarId(myId);
                        } else {
                            panel.updateState(line);
                        }
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }).start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(panel, "Không thể kết nối Server!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }

    public void sendCommand(String cmd) {
        if (out != null) out.println(cmd);
    }
}