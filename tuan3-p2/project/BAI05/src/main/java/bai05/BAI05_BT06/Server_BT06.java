package bai05.bai05_bt06;

import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * BAI05_BT06 - Server nhan file va luu lich su ket noi
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Server_BT06 {
    private static final int PORT = 12350;
    // Lưu ý: Đảm bảo đường dẫn này tồn tại hoặc chương trình có quyền ghi
    private static final String SAVE_DIR = "D:\\STUDY\\LTMMT\\tuan3-p2\\project\\BAI05\\src\\main\\java\\bai05\\BAI05_BT06\\received_files\\";
    private static final String LOG_FILE = "D:\\STUDY\\LTMMT\\tuan3-p2\\project\\BAI05\\src\\main\\java\\bai05\\BAI05_BT06\\connection_history.txt";
    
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
            System.out.printf("Server nhan file dang chay tren cong %d\n", PORT);
            System.out.printf("Thu muc luu file: %s\n", SAVE_DIR);
            System.out.printf("File lich su: %s\n", LOG_FILE);
            System.out.printf("Dang cho client ket noi...\n");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                
                // Luu thong tin ket noi
                String clientIP = clientSocket.getInetAddress().getHostAddress();
                String connectTime = getCurrentTime();
                logConnection(clientIP, connectTime);
                
                System.out.printf("Client da ket noi: %s luc %s\n", clientIP, connectTime);
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.printf("Loi server: %s\n", e.getMessage());
        }
    }
    
    private static void handleClient(Socket socket) {
        try (
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream())
        ) {
            // Nhan ten file
            String fileName = dis.readUTF();
            System.out.printf("Dang nhan file: %s\n", fileName);
            
            // Nhan kich thuoc file
            long fileSize = dis.readLong();
            System.out.printf("Kich thuoc: %d bytes\n", fileSize);
            
            // Nhan noi dung file
            File file = new File(SAVE_DIR + fileName);
            FileOutputStream fos = new FileOutputStream(file);
            
            byte[] buffer = new byte[4096];
            int bytesRead;
            long totalRead = 0;
            
            while (totalRead < fileSize && (bytesRead = dis.read(buffer, 0, 
                    (int)Math.min(buffer.length, fileSize - totalRead))) != -1) {
                fos.write(buffer, 0, bytesRead);
                totalRead += bytesRead;
            }
            
            fos.close();
            
            // Gui xac nhan
            dos.writeUTF("File da duoc luu thanh cong!");
            System.out.printf("File da duoc luu: %s\n", file.getAbsolutePath());
            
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
    
    private static String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        return sdf.format(new Date());
    }
    
    private static synchronized void logConnection(String clientIP, String connectTime) {
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            
            out.println("========================================");
            out.println("Dia chi IP: " + clientIP);
            out.println("Thoi gian ket noi: " + connectTime);
            out.println("========================================");
            out.println();
            
        } catch (IOException e) {
            System.err.printf("Loi ghi log: %s\n", e.getMessage());
        }
    }
}