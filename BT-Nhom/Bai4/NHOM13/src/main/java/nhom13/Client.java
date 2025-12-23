package nhom13;
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        String serverIp = "192.168.192.1"; // IP ZeroTier cua may Server (may B)
        int port = 5000;
        System.out.println("===   TEN THANH VIEN TRONG NHOM 13  ===\n");
        System.out.println("1.TruongVuMinhVan_2280603646_G4 (MAY A)\n");
        System.out.println("1.TrinhKhanhDuy_2280605780_G4 (MAY B)\n");
        System.out.println("1.VoMinhTam_2280602852_G4\n");
        System.out.println("1.PhamManhHung_2280618866_G4\n");
        System.out.println("1.NguyenHuuPhuoc_2280602501_G4\n");
        try {
            System.out.println("=== CLIENT CHAT ===");
            System.out.println("Dang ket noi den server " + serverIp + ":" + port);
            
            Socket socket = new Socket(serverIp, port);
            System.out.println("Da ket noi thanh cong!");
            System.out.println("Bat dau chat (go 'exit' de thoat)\n");
            
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);
            
            // Thread nhan tin nhan tu server va cac client khac
            Thread receiveThread = new Thread(() -> {
                try {
                    String message;
                    while ((message = in.readLine()) != null) {
                        if (message.equals("SERVER_SHUTDOWN")) {
                            System.out.println("\n[Server da dong]");
                            System.exit(0);
                        }
                        System.out.println(message);
                    }
                } catch (IOException e) {
                    System.out.println("\n[Mat ket noi den server]");
                    System.exit(0);
                }
            });
            receiveThread.start();
            
            // Thread gui tin nhan
            String userInput;
            while (true) {
                System.out.print("Ban (MAY A): ");
                userInput = scanner.nextLine();
                out.println(userInput);
                
                if (userInput.equals("exit")) {
                    System.out.println("Da ngat ket noi!");
                    break;
                }
            }
            
            socket.close();
            scanner.close();
            
        } catch (UnknownHostException e) {
            System.err.println("Khong tim thay server: " + serverIp);
            System.err.println("Kiem tra lai IP ZeroTier cua may Server!");
        } catch (IOException e) {
            System.err.println("Loi ket noi: " + e.getMessage());
            System.err.println("Kiem tra:");
            System.err.println("1. Server da chay chua?");
            System.err.println("2. Firewall co chan port " + port + " khong?");
            System.err.println("3. ZeroTier da ket noi chua?");
        }
    }
}