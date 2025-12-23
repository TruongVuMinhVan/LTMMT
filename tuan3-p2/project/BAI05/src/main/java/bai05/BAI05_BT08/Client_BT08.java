package bai05.bai05_bt08;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI05_BT08 - Client xem trang thai he thong
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Client_BT08 {
    private static final String HOST = "localhost";
    private static final int PORT = 12352;
    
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
            
            // Doc menu tu server (6 dong)
            String line;
            for (int i = 0; i < 6; i++) {
                System.out.println(in.readLine());
            }
            System.out.println();
            
            String command;
            while (true) {
                System.out.printf("Nhap lenh > ");
                command = scanner.nextLine().trim();
                
                if (command.isEmpty()) {
                    continue;
                }
                
                // Gui lenh den server
                out.println(command);
                
                if (command.equalsIgnoreCase("exit")) {
                    System.out.println(in.readLine()); // Doc thong bao 'Tam biet!'
                    break;
                }
                
                // Doc ket qua tu server
                while (!(line = in.readLine()).equals("---END---")) {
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