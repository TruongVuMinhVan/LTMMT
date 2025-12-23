package bai05.BAI05_BT010;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

/**
 * BAI05_BT10 - Server streaming du lieu lien tuc
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Server_BT10 {
    private static final int PORT = 12354;
    // Thay doi thanh duong dan tuong doi de de dang chay tren moi OS
    private static final String MEDIA_DIR = "D:/STUDY/LTMMT/tuan3-p2/project/BAI05/src/main/java/bai05/BAI05_BT010/media_files/"; 
    private static final int BUFFER_SIZE = 8192;
    
    public static void main(String[] args) {
        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");
        
        // Tao thu muc media neu chua co
        File directory = new File(MEDIA_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.printf("Streaming Server dang chay tren cong %d\n", PORT);
            System.out.printf("Thu muc media: %s\n", new File(MEDIA_DIR).getAbsolutePath());
            listAvailableFiles();
            System.out.printf("\nDang cho client ket noi...\n");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.printf("\nClient da ket noi: %s\n", clientSocket.getInetAddress());
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.printf("Loi server: %s\n", e.getMessage());
        }
    }
    
    private static void handleClient(Socket socket) {
        try (
            BufferedReader cmdIn = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter cmdOut = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedOutputStream dataOut = new BufferedOutputStream(socket.getOutputStream())
        ) {
            // Gui danh sach file
            cmdOut.println("=== DANH SACH FILE MEDIA ===");
            File[] files = new File(MEDIA_DIR).listFiles();
            if (files != null && files.length > 0) {
                for (int i = 0; i < files.length; i++) {
                    if (files[i].isFile()) {
                        cmdOut.printf("%d. %s (%s)\n", (i + 1), files[i].getName(),
                             formatBytes(files[i].length()));
                    }
                }
            } else {
                cmdOut.println("Khong co file nao!");
            }
            cmdOut.println("---END---");
            
            // Nhan ten file can stream
            String fileName = cmdIn.readLine();
            
            if (fileName == null || fileName.trim().isEmpty()) {
                cmdOut.println("ERROR: Khong nhan duoc ten file");
                return;
            }
            
            File mediaFile = new File(MEDIA_DIR + fileName);
            
            if (!mediaFile.exists() || !mediaFile.isFile()) {
                cmdOut.println("ERROR: File khong ton tai");
                System.out.printf("File khong ton tai: %s\n", fileName);
                return;
            }
            
            // Gui thong tin file
            cmdOut.println("OK");
            cmdOut.println(String.valueOf(mediaFile.length()));
            cmdOut.flush();
            
            System.out.printf("Dang stream file: %s\n", fileName);
            System.out.printf("Kich thuoc: %s\n", formatBytes(mediaFile.length()));
            
            // Stream du lieu
            try (BufferedInputStream fileIn = new BufferedInputStream(
                         new FileInputStream(mediaFile))) {
                
                byte[] buffer = new byte[BUFFER_SIZE];
                int bytesRead;
                long totalSent = 0;
                long startTime = System.currentTimeMillis();
                
                while ((bytesRead = fileIn.read(buffer)) != -1) {
                    dataOut.write(buffer, 0, bytesRead);
                    dataOut.flush();
                    
                    totalSent += bytesRead;
                    
                    // Hien thi tien trinh
                    int percent = (int)((totalSent * 100) / mediaFile.length());
                    System.out.printf("\rTien trinh streaming: %d%% (%s/%s)", percent, 
                        formatBytes(totalSent), formatBytes(mediaFile.length()));
                    
                    // Giam toc do de de quan sat qua trinh streaming
                    // Thread.sleep(1);
                }
                
                System.out.println();
                
                long endTime = System.currentTimeMillis();
                double duration = (endTime - startTime) / 1000.0;
                
                System.out.printf("Hoan thanh streaming!\n");
                System.out.printf("Tong du lieu: %s\n", formatBytes(totalSent));
                System.out.printf("Thoi gian: %.2f giay\n", duration);
                System.out.printf("Toc do: %.2f MB/s\n", 
                    (totalSent / 1024.0 / 1024.0) / duration);
            } catch (IOException e) {
                // Xu ly truong hop Thread.sleep bi ngat hoac loi I/O trong khi stream
                System.err.printf("\nLoi trong khi stream: %s\n", e.getMessage());
            }
            
        } catch (IOException e) {
            System.err.printf("Loi xu ly client: %s\n", e.getMessage());
        } finally {
            try {
                socket.close();
                System.out.printf("Da dong ket noi voi client\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    // Liet ke cac file media co san trong thu muc
    private static void listAvailableFiles() {
        System.out.printf("\nFile media co san:\n");
        File[] files = new File(MEDIA_DIR).listFiles();
        if (files != null && files.length > 0) {
            for (File file : files) {
                if (file.isFile()) {
                    System.out.printf("  - %s (%s)\n", file.getName(),
                        formatBytes(file.length()));
                }
            }
        } else {
            System.out.printf("  (Chua co file nao)\n");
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