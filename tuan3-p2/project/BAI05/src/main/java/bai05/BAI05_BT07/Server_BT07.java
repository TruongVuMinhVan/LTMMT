package bai05.bai05_bt07;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

/**
 * BAI05_BT07 - Server truy van dia chi IP tu ten mien
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Server_BT07 {
    private static final int PORT = 12351;
    
    public static void main(String[] args) {
        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.printf("Server tra cuu DNS dang chay tren cong %d\n", PORT);
            System.out.printf("Dang cho client ket noi...\n");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.printf("Client da ket noi: %s\n", clientSocket.getInetAddress());
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.printf("Loi server: %s\n", e.getMessage());
        }
    }
    
    private static void handleClient(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            // Gửi Header hướng dẫn (3 dòng)
            out.println("=== SERVER TRA CUU DIA CHI IP ===");
            out.println("Nhap ten mien de tra cuu dia chi IP (VD: google.com)");
            out.println("Go 'exit' de thoat");
            
            String domain;
            while ((domain = in.readLine()) != null) {
                if (domain.equalsIgnoreCase("exit")) {
                    out.println("Tam biet!");
                    break;
                }
                
                System.out.printf("Truy van ten mien: %s\n", domain);
                String result = lookupDomain(domain);
                
                // Gửi kết quả
                out.println(result);
                // QUAN TRỌNG: Gửi dòng trống để Client biết đã hết tin nhắn
                out.println(""); 
                
                System.out.printf("Ket qua: %s\n", result.replace("\n", " | "));
            }
            
        } catch (IOException e) {
            System.err.printf("Loi xu ly client: %s\n", e.getMessage());
        } finally {
            try {
                socket.close();
                System.out.printf("Da dong ket noi voi client\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    private static String lookupDomain(String domain) {
        try {
            InetAddress[] addresses = InetAddress.getAllByName(domain);
            
            if (addresses.length == 0) {
                return "Khong tim thay dia chi IP cho ten mien: " + domain;
            }
            
            StringBuilder result = new StringBuilder();
            result.append("Ten mien: ").append(domain).append("\n");
            result.append("So dia chi IP tim thay: ").append(addresses.length).append("\n");
            
            for (int i = 0; i < addresses.length; i++) {
                result.append("  [").append(i + 1).append("] ");
                result.append("IP: ").append(addresses[i].getHostAddress());
                result.append(" | Host: ").append(addresses[i].getHostName());
                // Không thêm xuống dòng ở phần tử cuối cùng để tránh lỗi format
                if (i < addresses.length - 1) {
                    result.append("\n");
                }
            }
            
            return result.toString();
            
        } catch (UnknownHostException e) {
            return "Loi: Khong the phan giai ten mien '" + domain + "'";
        } catch (Exception e) {
            return "Loi: " + e.getMessage();
        }
    }
}