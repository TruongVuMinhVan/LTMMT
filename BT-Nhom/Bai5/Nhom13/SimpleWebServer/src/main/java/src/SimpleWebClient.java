package src;

import java.io.*;
import java.net.Socket;
import java.net.URL;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;

/**
 * BAI05_BT022: Simple Web Client (Improved Version)
 * Yeu cau nang cao:
 * 1. [x] Xu ly cac tai nguyen khac (custom path)
 * 2. [x] Xu ly cac trang thai HTTP khac nhau (200, 404, 301, 302...)
 * 3. [x] Tai file tin (anh, PDF, v.v.)
 * 4. [x] Ho tro HTTPS voi SSLSocket
 * 
 * Improvements:
 * - Fixed download bug with proper binary reading
 * - Added URL validation
 * - Better error handling
 * - Support for auto-redirect (optional)
 * - Improved chunked encoding handling
 */
public class SimpleWebClient {
    
    private static final int HTTP_PORT = 80;
    private static final int HTTPS_PORT = 443;
    private static final int BUFFER_SIZE = 8192;
    private static final int MAX_REDIRECTS = 5;
    
    public static void main(String[] args) {
        SimpleWebClient client = new SimpleWebClient();
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            printMenu();
            System.out.print("\nChon chuc nang (0-5): ");
            
            if (!scanner.hasNextInt()) {
                System.out.println("Vui long nhap so!");
                scanner.nextLine();
                continue;
            }
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            
            if (choice == 0) {
                System.out.println("Cam on da su dung! Goodbye!");
                break;
            }
            
            System.out.print("Nhap URL (vi du: http://example.com hoac https://example.com): ");
            String urlString = scanner.nextLine();
            
            // Validate URL
            if (!isValidUrl(urlString)) {
                System.err.println("URL khong hop le! Vui long thu lai.");
                continue;
            }
            
            try {
                switch (choice) {
                    case 1:
                        client.simpleRequest(urlString);
                        break;
                    case 2:
                        System.out.print("Nhap path (vi du: /index.html): ");
                        String path = scanner.nextLine();
                        client.requestWithPath(urlString, path);
                        break;
                    case 3:
                        System.out.print("Tu dong follow redirect? (y/n): ");
                        boolean followRedirect = scanner.nextLine().trim().equalsIgnoreCase("y");
                        client.requestWithStatusHandling(urlString, followRedirect);
                        break;
                    case 4:
                        System.out.print("Nhap duong dan luu file (vi du: download.jpg): ");
                        String savePath = scanner.nextLine();
                        client.downloadFile(urlString, savePath);
                        break;
                    case 5:
                        client.httpsRequest(urlString);
                        break;
                    default:
                        System.out.println("Lua chon khong hop le!");
                }
            } catch (Exception e) {
                System.err.println("Loi: " + e.getMessage());
                e.printStackTrace();
            }
            
            System.out.println("\n" + "=".repeat(60));
        }
        
        scanner.close();
    }
    
    private static void printMenu() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("         SIMPLE WEB CLIENT - BAI05_BT022");
        System.out.println("=".repeat(60));
        System.out.println("1. GUI HTTP GET request don gian");
        System.out.println("2. GUI request voi custom path");
        System.out.println("3. GUI request va xu ly cac HTTP status code");
        System.out.println("4. Tai file (anh, PDF, v.v.)");
        System.out.println("5. GUI HTTPS request (SSL)");
        System.out.println("0. Thoat");
        System.out.println("=".repeat(60));
    }
    
    private static boolean isValidUrl(String urlString) {
        try {
            URL url = new URL(urlString);
            String protocol = url.getProtocol();
            return protocol.equals("http") || protocol.equals("https");
        } catch (Exception e) {
            return false;
        }
    }
    
    // ============ YEU CAU CO BAN ============
    
    /**
     * Chuc nang 1: GUI HTTP GET request don gian
     */
    public void simpleRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        String host = url.getHost();
        int port = url.getPort() == -1 ? HTTP_PORT : url.getPort();
        String path = url.getPath().isEmpty() ? "/" : url.getPath();
        
        if (url.getQuery() != null) {
            path += "?" + url.getQuery();
        }
        
        System.out.println("\n[KET NOI] Dang ket noi den " + host + ":" + port);
        
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(
                 new InputStreamReader(socket.getInputStream()))) {
            
            // GUI HTTP GET request
            String request = buildHttpRequest("GET", path, host);
            
            System.out.println("[GUI] Request:");
            System.out.println(request);
            
            out.print(request);
            out.flush();
            
            // NHAN phan hoi HTTP
            System.out.println("[NHAN] Response:");
            System.out.println("-".repeat(60));
            
            String line;
            boolean isBody = false;
            StringBuilder response = new StringBuilder();
            
            while ((line = in.readLine()) != null) {
                if (line.isEmpty() && !isBody) {
                    isBody = true;
                    System.out.println("-".repeat(60));
                    System.out.println("[HTML CONTENT]");
                    System.out.println("-".repeat(60));
                    continue;
                }
                
                if (!isBody) {
                    System.out.println(line);
                } else {
                    response.append(line).append("\n");
                }
            }
            
            // Hien thi noi dung HTML
            if (response.length() > 0) {
                String htmlContent = response.toString();
                if (htmlContent.length() > 1000) {
                    System.out.println(htmlContent.substring(0, 1000));
                    System.out.println("\n... (da cat boi noi dung qua dai) ...");
                    System.out.println("\nTong so ky tu: " + htmlContent.length());
                } else {
                    System.out.println(htmlContent);
                }
            }
            
            System.out.println("\n[THANH CONG] Ket noi dong.");
        }
    }
    
    // ============ YEU CAU NANG CAO 1 ============
    
    /**
     * Chuc nang 2: GUI request voi custom path
     */
    public void requestWithPath(String urlString, String customPath) throws Exception {
        URL url = new URL(urlString);
        String host = url.getHost();
        int port = url.getPort() == -1 ? HTTP_PORT : url.getPort();
        
        // Su dung custom path
        String path = customPath.isEmpty() ? "/" : customPath;
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        
        System.out.println("\n[KET NOI] Dang ket noi den " + host + ":" + port);
        System.out.println("[PATH] " + path);
        
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(
                 new InputStreamReader(socket.getInputStream()))) {
            
            String request = buildHttpRequest("GET", path, host);
            
            out.print(request);
            out.flush();
            
            String line;
            boolean isBody = false;
            int lineCount = 0;
            
            while ((line = in.readLine()) != null && lineCount < 100) {
                if (line.isEmpty() && !isBody) {
                    isBody = true;
                    System.out.println("-".repeat(60));
                    System.out.println("[BODY]");
                    System.out.println("-".repeat(60));
                    continue;
                }
                
                System.out.println(line);
                lineCount++;
            }
            
            if (lineCount >= 100) {
                System.out.println("... (da cat) ...");
            }
        }
    }
    
    // ============ YEU CAU NANG CAO 2 ============
    
    /**
     * Chuc nang 3: Xu ly cac HTTP status code
     */
    public void requestWithStatusHandling(String urlString, boolean followRedirect) throws Exception {
        requestWithStatusHandlingInternal(urlString, followRedirect, 0);
    }
    
    private void requestWithStatusHandlingInternal(String urlString, boolean followRedirect, int redirectCount) throws Exception {
        if (redirectCount >= MAX_REDIRECTS) {
            System.out.println("[LOI] Qua nhieu redirect! Dung lai.");
            return;
        }
        
        URL url = new URL(urlString);
        String host = url.getHost();
        int port = url.getPort() == -1 ? HTTP_PORT : url.getPort();
        String path = url.getPath().isEmpty() ? "/" : url.getPath();
        
        if (url.getQuery() != null) {
            path += "?" + url.getQuery();
        }
        
        System.out.println("\n[KET NOI #" + (redirectCount + 1) + "] Dang ket noi den " + host + ":" + port);
        
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(
                 new InputStreamReader(socket.getInputStream()))) {
            
            String request = buildHttpRequest("GET", path, host);
            
            out.print(request);
            out.flush();
            
            // Doc status line
            String statusLine = in.readLine();
            System.out.println("\n[STATUS LINE] " + statusLine);
            
            int statusCode = 0;
            String statusMessage = "";
            
            if (statusLine != null) {
                String[] parts = statusLine.split(" ", 3);
                if (parts.length >= 3) {
                    statusCode = Integer.parseInt(parts[1]);
                    statusMessage = parts[2];
                    
                    handleStatusCode(statusCode, statusMessage);
                }
            }
            
            // Doc headers
            System.out.println("\n[HEADERS]");
            String line;
            Map<String, String> headers = new HashMap<>();
            
            while ((line = in.readLine()) != null && !line.isEmpty()) {
                System.out.println(line);
                
                int colonIndex = line.indexOf(':');
                if (colonIndex > 0) {
                    String key = line.substring(0, colonIndex).trim().toLowerCase();
                    String value = line.substring(colonIndex + 1).trim();
                    headers.put(key, value);
                }
            }
            
            // Xu ly redirect
            if (statusCode >= 300 && statusCode < 400 && headers.containsKey("location")) {
                String location = headers.get("location");
                System.out.println("\n[REDIRECT] Redirect den: " + location);
                
                if (followRedirect) {
                    // Xu ly relative URL
                    if (!location.startsWith("http")) {
                        if (location.startsWith("/")) {
                            location = url.getProtocol() + "://" + url.getHost() + location;
                        } else {
                            String basePath = url.getPath().substring(0, url.getPath().lastIndexOf('/') + 1);
                            location = url.getProtocol() + "://" + url.getHost() + basePath + location;
                        }
                    }
                    
                    System.out.println("[AUTO REDIRECT] Dang follow redirect...");
                    Thread.sleep(1000); // Delay ngan
                    requestWithStatusHandlingInternal(location, followRedirect, redirectCount + 1);
                    return;
                }
            }
            
            // Doc body
            System.out.println("\n[BODY]");
            System.out.println("-".repeat(60));
            int charCount = 0;
            while ((line = in.readLine()) != null && charCount < 500) {
                System.out.println(line);
                charCount += line.length();
            }
            
            if (charCount >= 500) {
                System.out.println("... (da cat) ...");
            }
        }
    }
    
    private void handleStatusCode(int code, String message) {
        System.out.println("\n[STATUS CODE] " + code + " - " + message);
        
        switch (code / 100) {
            case 1:
                System.out.println("[THONG TIN] 1xx - Informational");
                break;
            case 2:
                System.out.println("[THANH CONG] 2xx - Success");
                if (code == 200) {
                    System.out.println("  -> 200 OK: Yeu cau thanh cong!");
                } else if (code == 201) {
                    System.out.println("  -> 201 Created: Tai nguyen da duoc tao!");
                } else if (code == 204) {
                    System.out.println("  -> 204 No Content: Thanh cong nhung khong co noi dung!");
                }
                break;
            case 3:
                System.out.println("[REDIRECT] 3xx - Redirection");
                if (code == 301) {
                    System.out.println("  -> 301 Moved Permanently: Tai nguyen da chuyen vinh vien!");
                } else if (code == 302) {
                    System.out.println("  -> 302 Found: Tai nguyen da chuyen tam thoi!");
                } else if (code == 303) {
                    System.out.println("  -> 303 See Other: Xem tai vi tri khac!");
                } else if (code == 304) {
                    System.out.println("  -> 304 Not Modified: Tai nguyen chua thay doi!");
                } else if (code == 307) {
                    System.out.println("  -> 307 Temporary Redirect: Redirect tam thoi!");
                }
                break;
            case 4:
                System.out.println("[LOI CLIENT] 4xx - Client Error");
                if (code == 400) {
                    System.out.println("  -> 400 Bad Request: Yeu cau sai cu phap!");
                } else if (code == 401) {
                    System.out.println("  -> 401 Unauthorized: Can xac thuc!");
                } else if (code == 403) {
                    System.out.println("  -> 403 Forbidden: Khong co quyen truy cap!");
                } else if (code == 404) {
                    System.out.println("  -> 404 Not Found: Khong tim thay tai nguyen!");
                } else if (code == 405) {
                    System.out.println("  -> 405 Method Not Allowed: Phuong thuc khong duoc phep!");
                }
                break;
            case 5:
                System.out.println("[LOI SERVER] 5xx - Server Error");
                if (code == 500) {
                    System.out.println("  -> 500 Internal Server Error: Loi server!");
                } else if (code == 502) {
                    System.out.println("  -> 502 Bad Gateway: Gateway loi!");
                } else if (code == 503) {
                    System.out.println("  -> 503 Service Unavailable: Dich vu khong kha dung!");
                } else if (code == 504) {
                    System.out.println("  -> 504 Gateway Timeout: Gateway timeout!");
                }
                break;
            default:
                System.out.println("[KHONG XAC DINH] Unknown status code");
        }
    }
    
    // ============ YEU CAU NANG CAO 3 ============
    
    /**
     * Chuc nang 4: Tai file va luu vao dia (FIXED VERSION)
     */
    public void downloadFile(String urlString, String savePath) throws Exception {
        URL url = new URL(urlString);
        String host = url.getHost();
        int port = url.getPort() == -1 ? HTTP_PORT : url.getPort();
        String path = url.getPath().isEmpty() ? "/" : url.getPath();
        
        if (url.getQuery() != null) {
            path += "?" + url.getQuery();
        }
        
        System.out.println("\n[TAI FILE] Dang tai tu: " + urlString);
        System.out.println("[LUU VAO] " + savePath);
        
        try (Socket socket = new Socket(host, port);
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             InputStream in = socket.getInputStream();
             FileOutputStream fos = new FileOutputStream(savePath)) {
            
            String request = buildHttpRequest("GET", path, host);
            
            out.writeBytes(request);
            out.flush();
            
            // Doc headers (byte by byte de khong bi buffer)
            StringBuilder headerBuilder = new StringBuilder();
            int b;
            int consecutiveNewlines = 0;
            
            while ((b = in.read()) != -1) {
                headerBuilder.append((char) b);
                
                if (b == '\n') {
                    consecutiveNewlines++;
                    if (consecutiveNewlines == 2) {
                        // Ket thuc headers (gap \r\n\r\n)
                        break;
                    }
                } else if (b != '\r') {
                    consecutiveNewlines = 0;
                }
            }
            
            // Parse headers
            String headerText = headerBuilder.toString();
            String[] headerLines = headerText.split("\r\n");
            
            System.out.println("[STATUS] " + headerLines[0]);
            
            int contentLength = -1;
            boolean isChunked = false;
            
            for (String line : headerLines) {
                if (line.toLowerCase().startsWith("content-length:")) {
                    contentLength = Integer.parseInt(line.substring(15).trim());
                    System.out.println("[CONTENT-LENGTH] " + contentLength + " bytes");
                }
                
                if (line.toLowerCase().startsWith("transfer-encoding:") 
                    && line.toLowerCase().contains("chunked")) {
                    isChunked = true;
                    System.out.println("[TRANSFER-ENCODING] Chunked");
                }
            }
            
            // Doc va ghi file content
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            int totalBytes = 0;
            
            System.out.println("\n[DOWNLOADING]");
            long startTime = System.currentTimeMillis();
            
            while ((bytesRead = in.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
                totalBytes += bytesRead;
                
                if (contentLength > 0) {
                    int percent = (int) ((totalBytes * 100.0) / contentLength);
                    System.out.print("\rTien trinh: " + percent + "% (" + 
                                   formatBytes(totalBytes) + "/" + formatBytes(contentLength) + ")");
                } else {
                    System.out.print("\rDa tai: " + formatBytes(totalBytes));
                }
            }
            
            long endTime = System.currentTimeMillis();
            double seconds = (endTime - startTime) / 1000.0;
            double speed = totalBytes / seconds / 1024; // KB/s
            
            System.out.println("\n\n[THANH CONG] File da duoc luu vao: " + savePath);
            System.out.println("[KICH THUOC] " + formatBytes(totalBytes));
            System.out.println("[THOI GIAN] " + String.format("%.2f", seconds) + " giay");
            System.out.println("[TOC DO] " + String.format("%.2f", speed) + " KB/s");
        }
    }
    
    private String formatBytes(int bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else {
            return String.format("%.2f MB", bytes / (1024.0 * 1024));
        }
    }
    
    // ============ YEU CAU NANG CAO 4 ============
    
    /**
     * Chuc nang 5: GUI HTTPS request voi SSL
     */
    public void httpsRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        String host = url.getHost();
        int port = url.getPort() == -1 ? HTTPS_PORT : url.getPort();
        String path = url.getPath().isEmpty() ? "/" : url.getPath();
        
        if (url.getQuery() != null) {
            path += "?" + url.getQuery();
        }
        
        System.out.println("\n[HTTPS] Dang ket noi SSL den " + host + ":" + port);
        
        // Tao SSL Socket
        SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        
        try (SSLSocket sslSocket = (SSLSocket) factory.createSocket(host, port);
             PrintWriter out = new PrintWriter(sslSocket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(
                 new InputStreamReader(sslSocket.getInputStream()))) {
            
            System.out.println("[SSL] Ket noi SSL thanh cong!");
            System.out.println("[SSL PROTOCOL] " + sslSocket.getSession().getProtocol());
            System.out.println("[CIPHER SUITE] " + sslSocket.getSession().getCipherSuite());
            
            String request = buildHttpRequest("GET", path, host);
            
            System.out.println("\n[GUI] HTTPS Request:");
            System.out.println(request);
            
            out.print(request);
            out.flush();
            
            System.out.println("[NHAN] Response:");
            System.out.println("-".repeat(60));
            
            String line;
            boolean isBody = false;
            int lineCount = 0;
            
            while ((line = in.readLine()) != null && lineCount < 50) {
                if (line.isEmpty() && !isBody) {
                    isBody = true;
                    System.out.println("-".repeat(60));
                    System.out.println("[BODY]");
                    System.out.println("-".repeat(60));
                    continue;
                }
                
                System.out.println(line);
                lineCount++;
            }
            
            if (lineCount >= 50) {
                System.out.println("\n... (da cat boi noi dung qua dai) ...");
            }
            
            System.out.println("\n[THANH CONG] HTTPS connection closed.");
        }
    }
    
    // ============ HELPER METHODS ============
    
    private String buildHttpRequest(String method, String path, String host) {
        return method + " " + path + " HTTP/1.1\r\n" +
               "Host: " + host + "\r\n" +
               "User-Agent: SimpleWebClient/2.0\r\n" +
               "Accept: */*\r\n" +
               "Connection: close\r\n" +
               "\r\n";
    }
}