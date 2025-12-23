package nhom13.websocket;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import javax.sound.sampled.*;
import java.net.URI;
import java.nio.ByteBuffer;

public class AudioWebSocketClient extends WebSocketClient {

    private TargetDataLine microphone; // Thu âm
    private SourceDataLine speaker;    // Phát âm
    private boolean isRunning = false;
    
    // Thêm trường cho tên người dùng
    private final String userName; 

    // Định dạng âm thanh chuẩn cho thoại (16kHz, Mono)
    private final AudioFormat format = new AudioFormat(16000, 16, 1, true, false);

    // Cập nhật Constructor để nhận tên
    public AudioWebSocketClient(URI serverURI, String userName) {
        super(serverURI);
        this.userName = userName; // Lưu tên
        setupAudio();
    }

    private void setupAudio() {
        try {
            // Cấu hình Microphone
            DataLine.Info micInfo = new DataLine.Info(TargetDataLine.class, format);
            if (!AudioSystem.isLineSupported(micInfo)) {
                System.err.println("Microphone not supported");
            }
            microphone = (TargetDataLine) AudioSystem.getLine(micInfo);
            microphone.open(format);

            // Cấu hình Loa (Speaker)
            DataLine.Info speakerInfo = new DataLine.Info(SourceDataLine.class, format);
            if (!AudioSystem.isLineSupported(speakerInfo)) {
                System.err.println("Speaker not supported");
            }
            speaker = (SourceDataLine) AudioSystem.getLine(speakerInfo);
            speaker.open(format);
            speaker.start(); // Bắt đầu loa ngay lập tức

        } catch (LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        // Gửi tên người dùng dưới dạng thông điệp văn bản ngay khi kết nối
        this.send("USERNAME:" + userName); 
        
        System.out.println("Connected as **" + userName + "**. Start talking...");
        isRunning = true;
        microphone.start();

        new Thread(() -> {
            byte[] buffer = new byte[1024]; // Buffer nhỏ để giảm độ trễ (latency)
            try {
                while (isRunning && microphone.isOpen()) {
                    int bytesRead = microphone.read(buffer, 0, buffer.length);
                    if (bytesRead > 0) {
                        // Gửi dữ liệu binary lên server
                        this.send(ByteBuffer.wrap(buffer, 0, bytesRead));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public void onMessage(ByteBuffer audioData) {
        // Nhận dữ liệu từ server và phát ra loa
        try {
            byte[] data = new byte[audioData.remaining()];
            audioData.get(data);
            
            if (speaker != null && speaker.isOpen()) {
                speaker.write(data, 0, data.length);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onMessage(String message) {
        System.out.println("Server text: " + message);
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("Disconnected: " + reason);
        isRunning = false;
        closeAudio();
    }

    @Override
    public void onError(Exception ex) {
        ex.printStackTrace();
    }

    private void closeAudio() {
        if (microphone != null) {
            microphone.close();
        }
        if (speaker != null) {
            speaker.close();
        }
    }
    
    public static void main(String[] args) throws Exception {
        String myName = "Client MAY A"; 
        
        // Lưu ý: Nếu chạy local thì dùng ws://localhost:8080
        URI uri = new URI("wss://immedicable-unfeverish-cornelia.ngrok-free.dev/ws"); 

        AudioWebSocketClient client = new AudioWebSocketClient(uri, myName);
        client.connectBlocking();
    }
}