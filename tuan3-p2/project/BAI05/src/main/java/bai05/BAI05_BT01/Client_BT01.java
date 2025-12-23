package bai05.bai05_bt01;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI05_BT01 - Client gui chuoi de chuyen thanh chu hoa
 * Tac gia: Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Client_BT01 {
    private static final String HOST = "localhost";
    private static final int PORT = 12345;
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Ho ten: Truong Vu Minh Van");
        System.out.println("MSSV: 2280603646");
        System.out.println("========================================\n");
        
        try (
            Socket socket = new Socket(HOST, PORT);
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)
        ) {
            System.out.println("Da ket noi den server " + HOST + ":" + PORT);
            System.out.println("Nhap chuoi can chuyen thanh chu hoa (go 'exit' de thoat):");
            
            String userInput;
            while (true) {
                System.out.print("> ");
                userInput = scanner.nextLine();
                
                if (userInput.equalsIgnoreCase("exit")) {
                    break;
                }
                
                // Gui chuoi den server
                out.println(userInput);
                
                // Nhan ket qua tu server
                String response = in.readLine();
                System.out.println("Ket qua tu server: " + response);
            }
            
            System.out.println("Da ngat ket noi!");
        } catch (UnknownHostException e) {
            System.err.println("Khong tim thay host: " + HOST);
        } catch (IOException e) {
            System.err.println("Loi I/O: " + e.getMessage());
        }
    }
}
