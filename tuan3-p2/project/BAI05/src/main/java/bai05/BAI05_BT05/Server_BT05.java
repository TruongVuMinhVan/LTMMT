package bai05.bai05_bt05;

import java.io.*;
import java.net.*;
import java.util.*;

/**
 * BAI05_BT05 - Chat Server (Multi-client)
 * @author Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Server_BT05 {
    private static final int PORT = 12349;
    // Sử dụng lớp ClientHandler đã tách ra
    private static Set<ClientHandler> clientHandlers = new HashSet<>(); 
    
    public static void main(String[] args) {
        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.printf("Chat Server dang chay tren cong %d\n", PORT);
            System.out.printf("Dang cho client ket noi...\n");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket);
                clientHandlers.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.printf("Loi server: %s\n", e.getMessage());
        }
    }
    
    public static void broadcastMessage(String message, ClientHandler sender) {
        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }
    
    public static void removeClient(ClientHandler client) {
        synchronized (clientHandlers) {
            clientHandlers.remove(client);
        }
    }
}