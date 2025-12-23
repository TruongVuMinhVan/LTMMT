package bai05.BAI05_BT010;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI05_BT10 - Client nhan streaming du lieu lien tuc
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Client_BT10 {
    private static final String HOST = "localhost";
    private static final int PORT = 12354;
    // Thay doi thanh duong dan tuong doi de de dang chay tren moi OS
    private static final String DOWNLOAD_DIR = "D:/STUDY/LTMMT/tuan3-p2/project/BAI05/src/main/java/bai05/BAI05_BT010/streamed_files/";
    private static final int BUFFER_SIZE = 8192;
    
    public static void main(String[] args) {
        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");
        
        // Tao thu muc download neu chua co
        File directory = new File(DOWNLOAD_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        
        try (
            Socket socket = new Socket(HOST, PORT);
            PrintWriter cmdOut = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader cmdIn = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            BufferedInputStream dataIn = new BufferedInputStream(socket.getInputStream())
        ) {
            System.out.printf("=== Streaming Client ===\n");
            System.out.printf("Da ket noi den server\n\n");
            
            // Nhan danh sach file tu server
            String line;
            while (!(line = cmdIn.readLine()).equals("---END---")) {
                System.out.println(line);
            }
            
            System.out.printf("\nNhap ten file can stream: ");
            String fileName = scanner.nextLine().trim();
            
            if (fileName.isEmpty()) {
                System.out.printf("Ten file khong hop le!\n");
                return;
            }
            
            // Gui yeu cau
            cmdOut.println(fileName);
            
            // Nhan phan hoi
            String response = cmdIn.readLine();
            
            if (response.equals("ERROR")) {
                String errorMsg = cmdIn.readLine();
                System.out.printf("Loi: %s\n", errorMsg);
                return;
            }
            
            // Nhan kich thuoc file
            long fileSize = Long.parseLong(cmdIn.readLine());
            System.out.printf("\nDang nhan stream...\n");
            System.out.printf("Kich thuoc: %s\n", formatBytes(fileSize));
            
            // Nhan du lieu streaming
            File outputFile = new File(DOWNLOAD_DIR + fileName);
            try (BufferedOutputStream fileOut = new BufferedOutputStream(
                         new FileOutputStream(outputFile))) {
                
                byte[] buffer = new byte[BUFFER_SIZE];
                int bytesRead;
                long totalReceived = 0;
                long startTime = System.currentTimeMillis();
                
                while (totalReceived < fileSize) {
                    int toRead = (int) Math.min(buffer.length, fileSize - totalReceived);
                    bytesRead = dataIn.read(buffer, 0, toRead);
                    
                    if (bytesRead == -1) {
                        break;
                    }
                    
                    fileOut.write(buffer, 0, bytesRead);
                    totalReceived += bytesRead;
                    
                    // Hien thi tien trinh
                    int percent = (int)((totalReceived * 100) / fileSize);
                    System.out.printf("\rTien trinh: %d%% (%s/%s)", percent, 
                        formatBytes(totalReceived), formatBytes(fileSize));
                }
                
                System.out.println();
                
                long endTime = System.currentTimeMillis();
                double duration = (endTime - startTime) / 1000.0;
                
                System.out.printf("\n=== KET QUA ===\n");
                System.out.printf("Hoan thanh nhan stream!\n");
                System.out.printf("Tong du lieu: %s\n", formatBytes(totalReceived));
                System.out.printf("Thoi gian: %.2f giay\n", duration);
                System.out.printf("Toc do trung binh: %.2f MB/s\n", 
                    (totalReceived / 1024.0 / 1024.0) / duration);
                System.out.printf("File da duoc luu: %s\n", outputFile.getAbsolutePath());
                
                if (totalReceived == fileSize) {
                    System.out.printf("Trang thai: THANH CONG ✓\n");
                } else {
                    System.out.printf("CANH BAO: Nhan khong day du (%d/%d bytes)\n", 
                        totalReceived, fileSize);
                }
            }
            
        } catch (UnknownHostException e) {
            System.err.printf("Khong tim thay host: %s\n", HOST);
        } catch (IOException e) {
            System.err.printf("Loi I/O: %s\n", e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
            System.out.printf("\nDa dong ket noi!\n");
        }
    }
    
    // Ham format bytes sang KB/MB/GB
    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char pre = "KMGTPE".charAt(exp - 1);
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), pre);
    }
}