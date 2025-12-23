package bai05.bai05_bt09;

import java.io.*;
import java.net.*;
import java.security.MessageDigest;

/**
 * BAI05_BT09 - Server nhan du lieu nhi phan (hinh anh/video)
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Server_BT09 {
    private static final int PORT = 12353;
    // Thay doi SAVE_DIR thanh mot duong dan co the ghi duoc
    private static final String SAVE_DIR = "D:/STUDY/LTMMT/tuan3-p2/project/BAI05/src/main/java/bai05/BAI05_BT09/binary_files_received/"; 
    
    public static void main(String[] args) {
        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");
        
        // Tao thu muc luu file neu chua co
        File directory = new File(SAVE_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.printf("Server nhan du lieu nhi phan dang chay tren cong %d\n", PORT);
            System.out.printf("Thu muc luu file: %s\n", new File(SAVE_DIR).getAbsolutePath());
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
            DataInputStream dis = new DataInputStream(
                new BufferedInputStream(socket.getInputStream()));
            DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(socket.getOutputStream()))
        ) {
            // 1. Nhan thong tin file (Ten, Kich thuoc, Checksum goc)
            String fileName = dis.readUTF();
            System.out.printf("Dang nhan file: %s\n", fileName);
            
            long fileSize = dis.readLong();
            System.out.printf("Kich thuoc: %s\n", formatBytes(fileSize));
            
            String originalChecksum = dis.readUTF();
            System.out.printf("Checksum goc: %s\n", originalChecksum);
            
            // 2. Nhan noi dung file
            File file = new File(SAVE_DIR + fileName);
            FileOutputStream fos = new FileOutputStream(file);
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            long totalRead = 0;
            MessageDigest md = MessageDigest.getInstance("MD5");
            
            long startTime = System.currentTimeMillis();
            
            while (totalRead < fileSize && 
                   (bytesRead = dis.read(buffer, 0, 
                       (int)Math.min(buffer.length, fileSize - totalRead))) != -1) {
                fos.write(buffer, 0, bytesRead);
                md.update(buffer, 0, bytesRead); // Cap nhat checksum trong khi nhan
                totalRead += bytesRead;
                
                // Hien thi tien trinh
                int percent = (int)((totalRead * 100) / fileSize);
                System.out.printf("\rTien trinh: %d%% (%s/%s)", percent, 
                    formatBytes(totalRead), formatBytes(fileSize));
            }
            System.out.println(); // Xuong dong sau khi ket thuc tien trinh
            
            fos.close();
            
            long endTime = System.currentTimeMillis();
            double duration = (endTime - startTime) / 1000.0;
            
            // 3. Tinh checksum cua file nhan duoc
            byte[] digest = md.digest();
            String receivedChecksum = bytesToHex(digest);
            
            // Kiem tra tinh toan ven
            boolean isValid = originalChecksum.equalsIgnoreCase(receivedChecksum);
            
            System.out.printf("Checksum nhan: %s\n", receivedChecksum);
            System.out.printf("Tinh toan ven: %s\n", (isValid ? "HOP LE" : "KHONG HOP LE"));
            System.out.printf("Thoi gian nhan: %.2f giay\n", duration);
            System.out.printf("Toc do trung binh: %.2f MB/s\n", 
                (fileSize / 1024.0 / 1024.0) / duration);
            
            // 4. Gui ket qua ve client
            dos.writeBoolean(isValid);
            dos.writeUTF(receivedChecksum);
            dos.writeDouble(duration);
            dos.flush();
            
            if (isValid) {
                System.out.printf("File da duoc luu: %s\n", file.getAbsolutePath());
            } else {
                System.out.printf("CANH BAO: File co the bi hong!\n");
            }
            
        } catch (Exception e) {
            System.err.printf("Loi xu ly client: %s\n", e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                socket.close();
                System.out.printf("Da dong ket noi voi client\n\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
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