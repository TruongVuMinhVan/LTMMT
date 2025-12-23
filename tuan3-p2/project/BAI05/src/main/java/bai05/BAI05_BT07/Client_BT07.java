package bai05.bai05_bt07;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI05_BT07 - Client truy van dia chi IP
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Client_BT07 {
    private static final String HOST = "localhost";
    private static final int PORT = 12351;
    
    public static void main(String[] args) {
        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");
        
        try (
            Socket socket = new Socket(HOST, PORT);
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)
        ) {
            System.out.printf("Da ket noi den server\n");
            
            // Đọc header từ server (3 dòng)
            for (int i = 0; i < 3; i++) {
                System.out.println(in.readLine());
            }
            System.out.println();
            
            String domain;
            while (true) {
                System.out.printf("Nhap ten mien: ");
                domain = scanner.nextLine().trim();
                
                if (domain.isEmpty()) {
                    continue;
                }
                
                if (domain.equalsIgnoreCase("exit")) {
                    out.println(domain);
                    System.out.println(in.readLine()); // Đọc lời chào tạm biệt
                    break;
                }
                
                // Gửi tên miền đến server
                out.println(domain);
                
                // Nhận kết quả từ server
                String line;
                // Đọc cho đến khi gặp dòng trống (Giao thức đã sửa ở Server)
                while ((line = in.readLine()) != null) {
                    if (line.isEmpty()) break;
                    System.out.println(line);
                }
                System.out.println();
            }
            
            System.out.printf("Da ngat ket noi!\n");
            
        } catch (UnknownHostException e) {
            System.err.printf("Khong tim thay host: %s\n", HOST);
        } catch (IOException e) {
            System.err.printf("Loi I/O: %s\n", e.getMessage());
        }
    }
}