package bai05.bai05_bt06;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI05_BT06 - Client gui file den Server (co luu lich su)
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Client_BT06 {
    private static final String HOST = "localhost";
    private static final int PORT = 12350;
    
    public static void main(String[] args) {
        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");
        
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        
        System.out.printf("=== Client Gui File (Co Luu Lich Su) ===\n");
        System.out.printf("Nhap duong dan file can gui: ");
        String filePath = scanner.nextLine();
        // Xóa dấu ngoặc kép nếu người dùng copy paste đường dẫn có ngoặc (Win 11 hay bị)
        filePath = filePath.replace("\"", ""); 
        
        File file = new File(filePath);
        
        if (!file.exists() || !file.isFile()) {
            System.out.printf("File khong ton tai hoac khong hop le!\n");
            scanner.close();
            return;
        }
        
        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            FileInputStream fis = new FileInputStream(file)
        ) {
            System.out.printf("Da ket noi den server\n");
            System.out.printf("Lich su ket noi cua ban da duoc luu tren server\n");
            
            // Gui ten file
            dos.writeUTF(file.getName());
            
            // Gui kich thuoc file
            dos.writeLong(file.length());
            
            // Gui noi dung file
            byte[] buffer = new byte[4096];
            int bytesRead;
            long totalSent = 0;
            
            System.out.printf("Dang gui file: %s\n", file.getName());
            while ((bytesRead = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, bytesRead);
                totalSent += bytesRead;
                System.out.printf("\rDa gui: %d/%d bytes", totalSent, file.length());
            }
            System.out.println(); // Xuống dòng sau khi chạy xong thanh tiến trình
            
            // Nhan xac nhan tu server
            String response = dis.readUTF();
            System.out.printf("Server: %s\n", response);
            
        } catch (UnknownHostException e) {
            System.err.printf("Khong tim thay host: %s\n", HOST);
        } catch (IOException e) {
            System.err.printf("Loi I/O: %s\n", e.getMessage());
        } finally {
            scanner.close();
        }
    }
}