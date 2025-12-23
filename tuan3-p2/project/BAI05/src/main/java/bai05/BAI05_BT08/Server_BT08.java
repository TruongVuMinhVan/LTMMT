package bai05.bai05_bt08;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

/**
 * BAI05_BT08 - Server tra ve trang thai he thong
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Server_BT08 {
    private static final int PORT = 12352;
    
    public static void main(String[] args) {
        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.printf("Server trang thai he thong dang chay tren cong %d\n", PORT);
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
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            // Gui Menu cho Client
            out.println("=== SERVER TRANG THAI HE THONG ===");
            out.println("Lenh:");
            out.println("  STATUS - Xem trang thai he thong co ban");
            out.println("  MEMORY - Xem thong tin bo nho (JVM)");
            out.println("  CPU - Xem so loi CPU");
            out.println("  ALL - Xem tat ca thong tin");
            out.println("  EXIT - Thoat");
            
            String command;
            while ((command = in.readLine()) != null) {
                System.out.printf("Lenh nhan: %s\n", command);
                
                if (command.equalsIgnoreCase("exit")) {
                    out.println("Tam biet!");
                    break;
                }
                
                String result = processCommand(command);
                out.println(result);
                // Dấu hiệu kết thúc tin nhắn
                out.println("---END---"); 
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
    
    private static String processCommand(String command) {
        command = command.toUpperCase().trim();
        
        switch (command) {
            case "STATUS":
                return getSystemStatus();
            case "MEMORY":
                return getMemoryInfo();
            case "CPU":
                return getCPUInfo();
            case "ALL":
                return getAllSystemInfo();
            default:
                return "Lenh khong hop le! Go STATUS, MEMORY, CPU, ALL hoac EXIT";
        }
    }
    
    private static String getSystemStatus() {
        Runtime runtime = Runtime.getRuntime();
        StringBuilder sb = new StringBuilder();
        
        sb.append("=== TRANG THAI HE THONG ===\n");
        sb.append("He dieu hanh: ").append(System.getProperty("os.name")).append("\n");
        sb.append("Phien ban: ").append(System.getProperty("os.version")).append("\n");
        sb.append("Kien truc: ").append(System.getProperty("os.arch")).append("\n");
        sb.append("Java Version: ").append(System.getProperty("java.version")).append("\n");
        sb.append("So loi CPU: ").append(runtime.availableProcessors()).append("\n");
        
        return sb.toString();
    }
    
    private static String getMemoryInfo() {
        Runtime runtime = Runtime.getRuntime();
        StringBuilder sb = new StringBuilder();
        
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        
        sb.append("=== THONG TIN BO NHO (JVM) ===\n");
        sb.append("Bo nho toi da (Max): ").append(formatBytes(maxMemory)).append("\n");
        sb.append("Bo nho da cap phat (Total): ").append(formatBytes(totalMemory)).append("\n");
        sb.append("Bo nho dang su dung (Used): ").append(formatBytes(usedMemory)).append("\n");
        sb.append("Bo nho con trong (Free): ").append(formatBytes(freeMemory)).append("\n");
        sb.append(String.format("Ty le su dung: %.2f%%", 
             (usedMemory * 100.0 / totalMemory))).append("\n");
        
        return sb.toString();
    }
    
    private static String getCPUInfo() {
        Runtime runtime = Runtime.getRuntime();
        StringBuilder sb = new StringBuilder();
        
        sb.append("=== THONG TIN CPU ===\n");
        sb.append("So loi xu ly (Available Processors): ")
          .append(runtime.availableProcessors()).append(" cores\n");
        sb.append("Kien truc: ").append(System.getProperty("os.arch")).append("\n");
        
        return sb.toString();
    }
    
    private static String getAllSystemInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append(getSystemStatus()).append("\n");
        sb.append(getMemoryInfo()).append("\n");
        sb.append(getCPUInfo());
        return sb.toString();
    }
    
    // Hàm format bytes sang KB/MB/GB
    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char pre = "KMGTPE".charAt(exp - 1);
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), pre);
    }
}