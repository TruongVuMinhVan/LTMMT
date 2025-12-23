package bai05.bai05_bt05;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI05_BT05 - Chat Client (Instance 2)
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Client_BT05_2 {
    private static final String HOST = "localhost";
    private static final int PORT = 12349;
    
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
            System.out.printf("=== Chat Client 2 ===\n");
            System.out.printf("Da ket noi den server\n");
            
            // Thread để nhận tin nhắn từ server
            Thread receiveThread = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println(serverMessage);
                    }
                } catch (IOException e) {
                    System.out.printf("Mat ket noi voi server!\n");
                }
            });
            receiveThread.start();
            
            // Thread chính để gửi tin nhắn
            String userInput;
            while (scanner.hasNextLine()) {
                userInput = scanner.nextLine();
                if (userInput.equalsIgnoreCase("exit")) {
                    break;
                }
                out.println(userInput);
            }
            
            System.out.printf("Da ngat ket noi!\n");
            
        } catch (UnknownHostException e) {
            System.err.printf("Khong tim thay host: %s\n", HOST);
        } catch (IOException e) {
            System.err.printf("Loi I/O: %s\n", e.getMessage());
        }
    }
}