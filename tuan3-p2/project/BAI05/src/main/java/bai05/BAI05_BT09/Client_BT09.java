package bai05.bai05_bt09;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Scanner;

/**
 * BAI05_BT09 - Client gui du lieu nhi phan (hinh anh/video)
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Client_BT09 {
    private static final String HOST = "localhost";
    private static final int PORT = 12353;
    
    public static void main(String[] args) {
        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");
        
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        
        System.out.printf("=== Client Gui Du Lieu Nhi Phan ===\n");
        System.out.printf("Ho tro: anh (jpg, png, gif), video (mp4, avi), am thanh (mp3, wav)\n");
        System.out.printf("Nhap duong dan file (VD: C:\\data\\image.jpg): ");
        String filePath = scanner.nextLine();
        
        File file = new File(filePath);
        
        if (!file.exists() || !file.isFile()) {
            System.out.printf("File khong ton tai hoac khong hop le!\n");
            scanner.close();
            return;
        }
        
        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(socket.getOutputStream()));
            DataInputStream dis = new DataInputStream(
                new BufferedInputStream(socket.getInputStream()));
            FileInputStream fis = new FileInputStream(file)
        ) {
            System.out.printf("Da ket noi den server\n");
            System.out.printf("Dang tinh toan checksum...\n");
            
            // 1. Tinh checksum MD5
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int bytesRead;
            
            while ((bytesRead = fis.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }
            
            byte[] digest = md.digest();
            String checksum = bytesToHex(digest);
            
            System.out.printf("Checksum: %s\n", checksum);
            
            // Reset file input stream de doc lai tu dau
            fis.close();
            FileInputStream fis2 = new FileInputStream(file); 
            
            // 2. Gui thong tin file
            dos.writeUTF(file.getName());
            dos.writeLong(file.length());
            dos.writeUTF(checksum);
            
            // 3. Gui noi dung file
            long totalSent = 0;
            
            System.out.printf("Dang gui file: %s (%s)\n", 
                file.getName(), formatBytes(file.length()));
            
            while ((bytesRead = fis2.read(buffer)) != -1) {
                dos.write(buffer, 0, bytesRead);
                totalSent += bytesRead;
                
                // Hien thi tien trinh
                int percent = (int)((totalSent * 100) / file.length());
                System.out.printf("\rTien trinh: %d%% (%s/%s)", percent,
                    formatBytes(totalSent), formatBytes(file.length()));
            }
            System.out.println();
            
            dos.flush();
            fis2.close();
            
            // 4. Nhan ket qua tu server
            boolean isValid = dis.readBoolean();
            String serverChecksum = dis.readUTF();
            double duration = dis.readDouble();
            
            System.out.printf("\n=== KET QUA ===");
            System.out.printf("\nChecksum goc: %s", checksum);
            System.out.printf("\nChecksum nhan: %s", serverChecksum);
            System.out.printf("\nTinh toan ven: %s", (isValid ? "HOP LE ✓" : "KHONG HOP LE ✗"));
            System.out.printf("\nThoi gian: %.2f giay", duration);
            System.out.printf("\nToc do: %.2f MB/s\n", (file.length() / 1024.0 / 1024.0) / duration);
            
            if (isValid) {
                System.out.printf("\nFile da duoc gui thanh cong!\n");
            } else {
                System.out.printf("\nCANH BAO: File co the bi loi trong qua trinh truyen!\n");
            }
            
        } catch (Exception e) {
            System.err.printf("Loi: %s\n", e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
            System.out.printf("\nDa ngat ket noi!\n");
        }
    }
    
    // Ham format bytes sang KB/MB/GB
    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char pre = "KMGTPE".charAt(exp - 1);
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), pre);
    }
    
    // Ham chuyen byte array thanh chuoi Hex
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}