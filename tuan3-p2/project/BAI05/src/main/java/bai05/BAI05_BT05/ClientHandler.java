package bai05.bai05_bt05;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

/**
 * Lớp xử lý luồng Client cho Server_BT05 (Đã được tách ra)
 */
public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String clientName;
        
    public ClientHandler(Socket socket) {
        this.socket = socket;
    }
        
    @Override
    public void run() {
        try {
            in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            
            // Nhận tên client
            out.println("Nhap ten cua ban:");
            clientName = in.readLine();
            System.out.printf("%s da ket noi!\n", clientName);
            
            // Thông báo cho tất cả client
            Server_BT05.broadcastMessage("*** " + clientName + " da tham gia chat ***", this);
            
            // Nhận và broadcast tin nhắn
            String message;
            while ((message = in.readLine()) != null) {
                System.out.printf("%s: %s\n", clientName, message);
                Server_BT05.broadcastMessage(clientName + ": " + message, this);
            }
            
        } catch (IOException e) {
            System.err.printf("Loi voi client %s: %s\n", clientName, e.getMessage());
        } finally {
            cleanup();
        }
    }
        
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }
        
    private void cleanup() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        Server_BT05.removeClient(this);
        if (clientName != null) {
            System.out.printf("%s da ngat ket noi!\n", clientName);
            Server_BT05.broadcastMessage("*** " + clientName + " da roi khoi chat ***", this);
        }
    }
}