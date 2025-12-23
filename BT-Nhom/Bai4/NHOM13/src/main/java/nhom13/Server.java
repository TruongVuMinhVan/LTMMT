package nhom13;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Server {
    private static Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();
    private static int clientCounter = 0;
    
    public static void main(String[] args) {
        int port = 5000;
        
        System.out.println("===   TEN THANH VIEN TRONG NHOM 13  ===\n");
        System.out.println("1.TruongVuMinhVan_2280603646_G4\n");
        System.out.println("2.TrinhKhanhDuy_2280605780_G4 (MAY B - SERVER)\n");
        System.out.println("3.VoMinhTam_2280602852_G4\n");
        System.out.println("4.PhamManhHung_2280618866_G4\n");
        System.out.println("5.NguyenHuuPhuoc_2280602501_G4\n");
        
        try {
            ServerSocket serverSocket = new ServerSocket(port, 50, InetAddress.getByName("0.0.0.0"));
            System.out.println("\n=== SERVER CHAT ===");
            System.out.println("Dang lang nghe tren port " + port);
            System.out.println("IP ZeroTier: " + getZeroTierIP());
            System.out.println("Cho cac client ket noi...\n");
            
            // Thread nhan lenh tu server
            Thread serverInputThread = new Thread(() -> {
                Scanner scanner = new Scanner(System.in);
                while (true) {
                    System.out.print("Server (MAY B): ");
                    String message = scanner.nextLine();
                    if (message.equals("exit")) {
                        System.out.println("Dang dong server...");
                        broadcast("SERVER_SHUTDOWN", null);
                        System.exit(0);
                    } else if (message.equals("list")) {
                        listClients();
                    } else {
                        broadcast("[Server]: " + message, null);
                    }
                }
            });
            serverInputThread.start();
            
            // Chap nhan nhieu client
            while (true) {
                Socket socket = serverSocket.accept();
                clientCounter++;
                ClientHandler handler = new ClientHandler(socket, clientCounter);
                clients.add(handler);
                new Thread(handler).start();
                System.out.println("Client " + clientCounter + " da ket noi: " + socket.getInetAddress());
                System.out.println("Tong so client: " + clients.size() + "\n");
            }
            
        } catch (IOException e) {
            System.err.println("Loi server: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }
    
    public static void listClients() {
        System.out.println("\n=== DANH SACH CLIENT ===");
        for (ClientHandler client : clients) {
            System.out.println("Client " + client.getId() + ": " + client.getAddress());
        }
        System.out.println("Tong: " + clients.size() + " client\n");
    }
    
    private static String getZeroTierIP() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.getDisplayName().contains("ZeroTier") || ni.getName().startsWith("zt")) {
                    Enumeration<InetAddress> addresses = ni.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        InetAddress addr = addresses.nextElement();
                        if (addr instanceof Inet4Address) {
                            return addr.getHostAddress();
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        return "Khong tim thay";
    }
    
    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private int clientId;
        
        public ClientHandler(Socket socket, int id) {
            this.socket = socket;
            this.clientId = id;
        }
        
        public int getId() {
            return clientId;
        }
        
        public String getAddress() {
            return socket.getInetAddress().getHostAddress();
        }
        
        public void sendMessage(String message) {
            if (out != null) {
                out.println(message);
            }
        }
        
        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                
                String message;
                while ((message = in.readLine()) != null) {
                    if (message.equals("exit")) {
                        break;
                    }
                    System.out.println("Client " + clientId + ": " + message);
                    broadcast("[Client " + clientId + "]: " + message, this);
                }
                
            } catch (IOException e) {
                System.out.println("Client " + clientId + " mat ket noi");
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                clients.remove(this);
                System.out.println("Client " + clientId + " da ngat ket noi");
                System.out.println("Con lai: " + clients.size() + " client\n");
                broadcast("[Server]: Client " + clientId + " da roi khoi phong", this);
            }
        }
    }
}