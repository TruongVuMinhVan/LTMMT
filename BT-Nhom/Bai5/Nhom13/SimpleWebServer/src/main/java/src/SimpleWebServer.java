package src;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * BAI05_BT021: Simple Web Server
 * Yêu cầu nâng cao:
 * 1. ✅ Trả về file HTML từ máy chủ
 * 2. ✅ Xử lý nhiều loại HTTP request (GET, POST, PUT, DELETE)
 * 3. ✅ Đa luồng với ExecutorService
 */
public class SimpleWebServer {
    private static final int PORT = 8080;
    private static final int THREAD_POOL_SIZE = 10;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private volatile boolean running = false;

    public SimpleWebServer() {
        // Tạo thread pool với 10 threads
        threadPool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            running = true;
            
            printStartupMessage();

            // Xử lý shutdown gracefully
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nShutting down server...");
                stop();
            }));

            // Lắng nghe và xử lý các kết nối
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    
                    System.out.println("\n[NEW CONNECTION] Client: " + 
                                     clientSocket.getInetAddress().getHostAddress());
                    System.out.println("    Active threads: " + Thread.activeCount());
                    
                    // Sử dụng thread pool để xử lý request
                    threadPool.execute(new ClientHandler(clientSocket));
                    
                } catch (IOException e) {
                    if (running) {
                        System.err.println("Error accepting connection: " + e.getMessage());
                    }
                }
            }
            
        } catch (IOException e) {
            System.err.println("Could not start server on port " + PORT);
            System.err.println("Error: " + e.getMessage());
            System.err.println("\nPossible reasons:");
            System.err.println("   - Port " + PORT + " is already in use");
            System.err.println("   - Insufficient permissions");
            System.err.println("\nSolutions:");
            System.err.println("   - Close other applications using port " + PORT);
            System.err.println("   - Run with administrator privileges");
        }
    }

    public void stop() {
        running = false;
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            
            // Shutdown thread pool gracefully
            threadPool.shutdown();
            
            // Chờ tối đa 60 giây cho threads hoàn thành
            if (!threadPool.awaitTermination(60, TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
                System.out.println("Force shutdown thread pool");
            }
            
            System.out.println("Server stopped successfully.");
            
        } catch (IOException | InterruptedException e) {
            System.err.println("Error stopping server: " + e.getMessage());
            threadPool.shutdownNow();
        }
    }

    private void printStartupMessage() {
        System.out.println("\n=======================================================");
        System.out.println("                                                       ");
        System.out.println("        Simple Web Server Started!                    ");
        System.out.println("                                                       ");
        System.out.println("=======================================================");
        System.out.println("  Server Address: http://localhost:" + PORT + "           ");
        System.out.println("  Port: " + PORT + "                                       ");
        System.out.println("  Thread Pool Size: " + THREAD_POOL_SIZE + "                            ");
        System.out.println("                                                       ");
        System.out.println("  Yeu cau nang cao:                                   ");
        System.out.println("     [x] Tra ve file HTML                             ");
        System.out.println("     [x] Xu ly GET, POST, PUT, DELETE                 ");
        System.out.println("     [x] Da luong voi ExecutorService                 ");
        System.out.println("=======================================================");
        System.out.println("  Open browser and navigate to:                       ");
        System.out.println("     http://localhost:" + PORT + "                          ");
        System.out.println("                                                       ");
        System.out.println("  Press Ctrl+C to stop the server                     ");
        System.out.println("=======================================================\n");
    }

    public static void main(String[] args) {
        SimpleWebServer server = new SimpleWebServer();
        server.start();
    }
}

// ============================================================
// ClientHandler - Xử lý từng client request
// ============================================================
class ClientHandler implements Runnable {
    private Socket clientSocket;
    private static final String HTML_FILE_PATH = "D:\\STUDY\\LTMMT\\BT-Nhom\\Bai5\\Nhom13\\SimpleWebServer\\src\\main\\java\\resources\\index.html";
    private static final boolean USE_FILE = true; // true = doc file, false = dung string

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream())
            );
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream());
            BufferedOutputStream dataOut = new BufferedOutputStream(
                clientSocket.getOutputStream()
            )
        ) {
            // Đọc yêu cầu HTTP từ client
            String requestLine = in.readLine();
            
            if (requestLine == null || requestLine.isEmpty()) {
                return;
            }

            System.out.println("Request: " + requestLine);
            
            // Đọc headers và tìm Content-Length
            int contentLength = 0;
            String headerLine;
            while ((headerLine = in.readLine()) != null) {
                if (headerLine.isEmpty()) break;
                
                // Lấy Content-Length cho POST/PUT
                if (headerLine.toLowerCase().startsWith("content-length:")) {
                    contentLength = Integer.parseInt(
                        headerLine.substring(15).trim()
                    );
                }
            }

            // Parse HTTP request: "GET /path HTTP/1.1"
            String[] requestParts = requestLine.split(" ");
            if (requestParts.length < 2) {
                sendBadRequest(out, dataOut);
                return;
            }
            
            String method = requestParts[0];
            String path = requestParts[1];

            // Xử lý các loại request
            switch (method.toUpperCase()) {
                case "GET":
                    handleGetRequest(out, dataOut, path);
                    break;
                case "POST":
                    handlePostRequest(out, dataOut, in, contentLength);
                    break;
                case "PUT":
                    handlePutRequest(out, dataOut, in, contentLength);
                    break;
                case "DELETE":
                    handleDeleteRequest(out, dataOut, path);
                    break;
                default:
                    handleUnsupportedMethod(out, dataOut, method);
                    break;
            }

            logRequest(method, path);

        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing socket: " + e.getMessage());
            }
        }
    }

    // ============ YEU CAU 1: TRA VE FILE HTML ============
    private void handleGetRequest(PrintWriter out, BufferedOutputStream dataOut, String path) throws IOException {
        if (USE_FILE) {
            // Đọc file HTML từ ổ cứng
            File htmlFile = new File(HTML_FILE_PATH);
            
            if (htmlFile.exists() && htmlFile.isFile()) {
                byte[] fileData = readFileData(htmlFile);
                
                // Gửi HTTP response với file content
                out.println("HTTP/1.1 200 OK");
                out.println("Server: Java Simple Web Server");
                out.println("Date: " + new Date());
                out.println("Content-Type: text/html; charset=UTF-8");
                out.println("Content-Length: " + fileData.length);
                out.println("Connection: close");
                out.println();
                out.flush();
                
                dataOut.write(fileData, 0, fileData.length);
                dataOut.flush();
                
                System.out.println("✅ Sent file: " + HTML_FILE_PATH);
            } else {
                // File không tồn tại → trả về 404
                send404Error(out, dataOut);
            }
        } else {
            // Sử dụng HTML string (fallback)
            String htmlContent = getHtmlContent();
            byte[] htmlBytes = htmlContent.getBytes("UTF-8");

            out.println("HTTP/1.1 200 OK");
            out.println("Server: Java Simple Web Server");
            out.println("Date: " + new Date());
            out.println("Content-Type: text/html; charset=UTF-8");
            out.println("Content-Length: " + htmlBytes.length);
            out.println("Connection: close");
            out.println();
            out.flush();

            dataOut.write(htmlBytes, 0, htmlBytes.length);
            dataOut.flush();
            
            System.out.println("✅ Sent HTML string");
        }
    }

    // ============ YEU CAU 2: XU LY POST REQUEST ============
    private void handlePostRequest(PrintWriter out, BufferedOutputStream dataOut, 
                                   BufferedReader in, int contentLength) throws IOException {
        System.out.println("Handling POST request");
        
        // Doc body data
        String body = readBody(in, contentLength);
        System.out.println("POST Body: " + body);
        
        String responseBody = "<!DOCTYPE html>\n" +
                             "<html lang='vi'>\n" +
                             "<head><meta charset='UTF-8'><title>POST Response</title></head>\n" +
                             "<body style='font-family: Arial; padding: 40px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);'>\n" +
                             "  <div style='background: white; padding: 30px; border-radius: 15px; box-shadow: 0 10px 30px rgba(0,0,0,0.3);'>\n" +
                             "    <h1 style='color: #667eea;'>POST Request Received</h1>\n" +
                             "    <p><strong>Data received:</strong></p>\n" +
                             "    <pre style='background: #f0f4ff; padding: 15px; border-radius: 8px;'>" + 
                             escapeHtml(body) + "</pre>\n" +
                             "    <p style='color: green;'>Du lieu da duoc xu ly thanh cong!</p>\n" +
                             "    <a href='/' style='color: #667eea;'>Quay lai trang chu</a>\n" +
                             "  </div>\n" +
                             "</body>\n" +
                             "</html>";
        
        sendResponse(out, dataOut, 201, "Created", responseBody);
    }

    // ============ YEU CAU 2: XU LY PUT REQUEST ============
    private void handlePutRequest(PrintWriter out, BufferedOutputStream dataOut, 
                                  BufferedReader in, int contentLength) throws IOException {
        System.out.println("🔄 Handling PUT request");
        
        String body = readBody(in, contentLength);
        System.out.println("📦 PUT Body: " + body);
        
        String responseBody = "<!DOCTYPE html>\n" +
                             "<html lang='vi'>\n" +
                             "<head><meta charset='UTF-8'><title>PUT Response</title></head>\n" +
                             "<body style='font-family: Arial; padding: 40px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);'>\n" +
                             "  <div style='background: white; padding: 30px; border-radius: 15px; box-shadow: 0 10px 30px rgba(0,0,0,0.3);'>\n" +
                             "    <h1 style='color: #667eea;'>🔄 PUT Request Received</h1>\n" +
                             "    <p><strong>Updated data:</strong></p>\n" +
                             "    <pre style='background: #f0f4ff; padding: 15px; border-radius: 8px;'>" + 
                             escapeHtml(body) + "</pre>\n" +
                             "    <p style='color: green;'>✓ Dữ liệu đã được cập nhật!</p>\n" +
                             "    <a href='/' style='color: #667eea;'>← Quay lại trang chủ</a>\n" +
                             "  </div>\n" +
                             "</body>\n" +
                             "</html>";
        
        sendResponse(out, dataOut, 200, "OK", responseBody);
    }

    // ============ YEU CAU 2: XU LY DELETE REQUEST ============
    private void handleDeleteRequest(PrintWriter out, BufferedOutputStream dataOut, 
                                     String path) throws IOException {
        System.out.println("Handling DELETE request for: " + path);
        
        String responseBody = "<!DOCTYPE html>\n" +
                             "<html lang='vi'>\n" +
                             "<head><meta charset='UTF-8'><title>DELETE Response</title></head>\n" +
                             "<body style='font-family: Arial; padding: 40px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);'>\n" +
                             "  <div style='background: white; padding: 30px; border-radius: 15px; box-shadow: 0 10px 30px rgba(0,0,0,0.3);'>\n" +
                             "    <h1 style='color: #667eea;'>DELETE Request Received</h1>\n" +
                             "    <p><strong>Resource path:</strong> " + escapeHtml(path) + "</p>\n" +
                             "    <p style='color: green;'>Resource da duoc xoa thanh cong!</p>\n" +
                             "    <a href='/' style='color: #667eea;'>Quay lai trang chu</a>\n" +
                             "  </div>\n" +
                             "</body>\n" +
                             "</html>";
        
        sendResponse(out, dataOut, 200, "OK", responseBody);
    }

    // ============ XU LY METHOD KHONG HO TRO ============
    private void handleUnsupportedMethod(PrintWriter out, BufferedOutputStream dataOut, 
                                         String method) throws IOException {
        System.out.println("❌ Unsupported method: " + method);
        
        String responseBody = "<!DOCTYPE html>\n" +
                             "<html lang='vi'>\n" +
                             "<head><meta charset='UTF-8'><title>405 Error</title></head>\n" +
                             "<body style='font-family: Arial; padding: 40px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);'>\n" +
                             "  <div style='background: white; padding: 30px; border-radius: 15px; box-shadow: 0 10px 30px rgba(0,0,0,0.3);'>\n" +
                             "    <h1 style='color: #e74c3c;'>❌ 405 Method Not Allowed</h1>\n" +
                             "    <p>HTTP method <strong>" + escapeHtml(method) + "</strong> is not supported.</p>\n" +
                             "    <p><strong>Supported methods:</strong> GET, POST, PUT, DELETE</p>\n" +
                             "    <a href='/' style='color: #667eea;'>← Quay lại trang chủ</a>\n" +
                             "  </div>\n" +
                             "</body>\n" +
                             "</html>";
        
        sendResponse(out, dataOut, 405, "Method Not Allowed", responseBody);
    }

    // ============ GUI 404 ERROR ============
    private void send404Error(PrintWriter out, BufferedOutputStream dataOut) throws IOException {
        System.out.println("File not found: " + HTML_FILE_PATH);
        
        String responseBody = "<!DOCTYPE html>\n" +
                             "<html lang='vi'>\n" +
                             "<head><meta charset='UTF-8'><title>404 Error</title></head>\n" +
                             "<body style='font-family: Arial; padding: 40px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);'>\n" +
                             "  <div style='background: white; padding: 30px; border-radius: 15px; box-shadow: 0 10px 30px rgba(0,0,0,0.3);'>\n" +
                             "    <h1 style='color: #e74c3c;'>404 - File Not Found</h1>\n" +
                             "    <p>The requested file <strong>" + HTML_FILE_PATH + "</strong> does not exist.</p>\n" +
                             "    <p><strong>Solution:</strong> Please create the file or check the path.</p>\n" +
                             "  </div>\n" +
                             "</body>\n" +
                             "</html>";
        
        sendResponse(out, dataOut, 404, "Not Found", responseBody);
    }

    // ============ GUI 400 BAD REQUEST ============
    private void sendBadRequest(PrintWriter out, BufferedOutputStream dataOut) throws IOException {
        String responseBody = "<!DOCTYPE html>\n" +
                             "<html><head><meta charset='UTF-8'><title>400 Error</title></head>\n" +
                             "<body><h1>400 Bad Request</h1></body></html>";
        
        sendResponse(out, dataOut, 400, "Bad Request", responseBody);
    }

    // ============ HELPER METHODS ============
    
    private byte[] readFileData(File file) throws IOException {
        FileInputStream fileIn = null;
        byte[] fileData = new byte[(int) file.length()];
        
        try {
            fileIn = new FileInputStream(file);
            fileIn.read(fileData);
        } finally {
            if (fileIn != null) {
                fileIn.close();
            }
        }
        
        return fileData;
    }

    private String readBody(BufferedReader in, int contentLength) throws IOException {
        if (contentLength <= 0) return "";
        
        char[] buffer = new char[contentLength];
        int bytesRead = in.read(buffer, 0, contentLength);
        return new String(buffer, 0, bytesRead);
    }

    private void sendResponse(PrintWriter out, BufferedOutputStream dataOut, 
                             int statusCode, String statusMessage, String body) throws IOException {
        byte[] bodyBytes = body.getBytes("UTF-8");
        
        out.println("HTTP/1.1 " + statusCode + " " + statusMessage);
        out.println("Server: Java Simple Web Server");
        out.println("Date: " + new Date());
        out.println("Content-Type: text/html; charset=UTF-8");
        out.println("Content-Length: " + bodyBytes.length);
        out.println("Connection: close");
        out.println();
        out.flush();

        dataOut.write(bodyBytes, 0, bodyBytes.length);
        dataOut.flush();
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#x27;");
    }

    private void logRequest(String method, String path) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println("[" + sdf.format(new Date()) + "] " + 
                         method + " " + path + " - 200 OK");
    }

    private String getHtmlContent() {
        return "<!DOCTYPE html>\n" +
               "<html lang=\"vi\">\n" +
               "<head>\n" +
               "    <meta charset=\"UTF-8\">\n" +
               "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
               "    <title>Simple Web Server</title>\n" +
               "    <style>\n" +
               "        body {\n" +
               "            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;\n" +
               "            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n" +
               "            margin: 0;\n" +
               "            padding: 0;\n" +
               "            display: flex;\n" +
               "            justify-content: center;\n" +
               "            align-items: center;\n" +
               "            min-height: 100vh;\n" +
               "        }\n" +
               "        .container {\n" +
               "            background: white;\n" +
               "            padding: 40px;\n" +
               "            border-radius: 15px;\n" +
               "            box-shadow: 0 10px 30px rgba(0,0,0,0.3);\n" +
               "            text-align: center;\n" +
               "            max-width: 600px;\n" +
               "        }\n" +
               "        h1 {\n" +
               "            color: #667eea;\n" +
               "            margin-bottom: 20px;\n" +
               "        }\n" +
               "        p {\n" +
               "            color: #555;\n" +
               "            line-height: 1.6;\n" +
               "            font-size: 18px;\n" +
               "        }\n" +
               "        .info {\n" +
               "            background: #f0f4ff;\n" +
               "            padding: 15px;\n" +
               "            border-radius: 8px;\n" +
               "            margin-top: 20px;\n" +
               "        }\n" +
               "        .timestamp {\n" +
               "            color: #888;\n" +
               "            font-size: 14px;\n" +
               "            margin-top: 20px;\n" +
               "        }\n" +
               "    </style>\n" +
               "</head>\n" +
               "<body>\n" +
               "    <div class=\"container\">\n" +
               "        <h1>🌐 Simple Java Web Server</h1>\n" +
               "        <p>Hello, this is a simple web server!</p>\n" +
               "        <div class=\"info\">\n" +
               "            <p><strong>Thông tin:</strong></p>\n" +
               "            <p>Web server này được viết bằng Java và đang chạy trên port 8080.</p>\n" +
               "            <p>Hỗ trợ đa luồng và xử lý nhiều request đồng thời.</p>\n" +
               "        </div>\n" +
               "        <div class=\"timestamp\">\n" +
               "            <p>Server started successfully ✓</p>\n" +
               "        </div>\n" +
               "    </div>\n" +
               "</body>\n" +
               "</html>";
    }
}