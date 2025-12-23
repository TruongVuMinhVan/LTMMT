package nhom13.websocket;

import org.java_websocket.server.WebSocketServer;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;

public class AudioWebSocketServer extends WebSocketServer {

    public AudioWebSocketServer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("Client connected: " + conn.getRemoteSocketAddress());
        conn.send("CONNECTED_TO_AUDIO_SERVER");
    }

    @Override
    public void onMessage(WebSocket conn, ByteBuffer message) {
        // Broadcast cho tất cả client KHÁC, trừ người gửi (để tránh Echo)
        for (WebSocket client : getConnections()) {
            if (client != conn) {
                // duplicate() để tạo bản sao buffer, tránh lỗi vị trí đọc/ghi khi gửi nhiều lần
                client.send(message.duplicate()); 
            }
        }
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        System.out.println("Text from " + conn.getRemoteSocketAddress() + ": " + message);
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        System.out.println("Client disconnected: " + conn.getRemoteSocketAddress());
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        ex.printStackTrace();
    }

    @Override
    public void onStart() {
        System.out.println("Audio WebSocket Server started on port: " + getPort());
    }

    public static void main(String[] args) {
        AudioWebSocketServer server = new AudioWebSocketServer(8080);
        server.start();
    }
}