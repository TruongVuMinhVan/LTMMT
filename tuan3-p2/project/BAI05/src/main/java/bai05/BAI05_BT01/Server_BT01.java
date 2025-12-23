package bai05.bai05_bt01;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

/**
 * BAI05_BT01 - Server chuyen chuoi thanh chu hoa
 * Tac gia: Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Server_BT01 {
    private static final int PORT = 12345;
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Ho ten: Truong Vu Minh Van");
        System.out.println("MSSV: 2280603646");
        System.out.println("========================================\n");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server dang chay tren cong " + PORT);
            System.out.println("Dang cho client ket noi...");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client da ket noi: " + clientSocket.getInetAddress());
                
                // Xu ly client trong thread rieng
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.println("Loi server: " + e.getMessage());
        }
    }
    
    private static void handleClient(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                System.out.println("Nhan tu client: " + inputLine);
                String upperCase = inputLine.toUpperCase();
                out.println(upperCase);
                System.out.println("Gui ve client: " + upperCase);
            }
        } catch (IOException e) {
            System.err.println("Loi xu ly client: " + e.getMessage());
        } finally {
            try {
                socket.close();
                System.out.println("Da dong ket noi voi client");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
