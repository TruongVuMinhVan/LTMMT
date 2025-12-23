package bai05.bai05_bt02;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI05_BT02 - Client gui bieu thuc toan hoc
 * Tac gia: Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Client_BT02 {
    private static final String HOST = "localhost";
    private static final int PORT = 12346;
    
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
            System.out.println("Da ket noi den server tinh toan");
            System.out.println("Nhap bieu thuc toan hoc (VD: 5 + 3 * 2)");
            System.out.println("Go 'exit' de thoat");
            
            String expression;
            while (true) {
                System.out.print("Bieu thuc > ");
                expression = scanner.nextLine();
                
                if (expression.equalsIgnoreCase("exit")) {
                    break;
                }
                
                // Gui bieu thuc den server
                out.println(expression);
                
                // Nhan ket qua tu server
                String response = in.readLine();
                System.out.println(response);
            }
            
            System.out.println("Da ngat ket noi!");
        } catch (UnknownHostException e) {
            System.err.println("Khong tim thay host: " + HOST);
        } catch (IOException e) {
            System.err.println("Loi I/O: " + e.getMessage());
        }
    }
}
