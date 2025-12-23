package client;

import common.AppConfig;
import common.RtpPacket;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.sound.sampled.*;

public class AudioService {
    private TargetDataLine mic;
    private volatile boolean isRecording = false;
    private Thread recordThread;

    // Map quản lý loa riêng cho từng người dùng
    private Map<String, SourceDataLine> userAudioLines = new ConcurrentHashMap<>();

    public void playAudioForUser(String userId, byte[] audioData) {
        try {
            // Lấy Line loa của người này, nếu chưa có thì tạo mới
            SourceDataLine line = userAudioLines.get(userId);
            if (line == null || !line.isOpen()) {
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, AppConfig.AUDIO_FORMAT);
                if (!AudioSystem.isLineSupported(info)) {
                    System.err.println("Audio format không được hỗ trợ cho user: " + userId);
                    return;
                }

                line = (SourceDataLine) AudioSystem.getLine(info);
                line.open(AppConfig.AUDIO_FORMAT);
                line.start();
                userAudioLines.put(userId, line);
                System.out.println("✓ Tạo kênh âm thanh cho: " + userId);
            }
            
            // Ghi dữ liệu vào Line riêng -> OS tự trộn tiếng
            line.write(audioData, 0, audioData.length);
            
        } catch (LineUnavailableException e) { 
            System.err.println("Không thể tạo audio line cho " + userId + ": " + e.getMessage());
        }
    }

    public void startMic(DatagramSocket socket, InetAddress serverIp) {
        if (isRecording) {
            System.out.println("Mic đang chạy rồi!");
            return;
        }
        
        isRecording = true;
        recordThread = new Thread(() -> {
            try {
                DataLine.Info info = new DataLine.Info(TargetDataLine.class, AppConfig.AUDIO_FORMAT);
                
                if (!AudioSystem.isLineSupported(info)) {
                    System.err.println("Microphone không được hỗ trợ!");
                    isRecording = false;
                    return;
                }
                
                mic = (TargetDataLine) AudioSystem.getLine(info);
                mic.open(AppConfig.AUDIO_FORMAT);
                mic.start();
                
                System.out.println("🎤 Mic BẬT");
                
                byte[] buf = new byte[AppConfig.AUDIO_FRAME_SIZE];
                
                while (isRecording) {
                    int read = mic.read(buf, 0, buf.length);
                    if (read > 0) {
                        // Gửi Audio thô, Server sẽ gắn tên người gửi
                        RtpPacket p = new RtpPacket(AppConfig.TYPE_AUDIO, buf);
                        byte[] raw = p.toBytes();
                        DatagramPacket dp = new DatagramPacket(raw, raw.length, serverIp, AppConfig.SERVER_PORT);
                        socket.send(dp);
                    }
                }
                
                mic.stop();
                mic.close();
                System.out.println("🎤 Mic TẮT");
                
            } catch (Exception e) { 
                System.err.println("Lỗi mic: " + e.getMessage());
                e.printStackTrace();
                isRecording = false;
            }
        });
        recordThread.start();
    }

    public void stopMic() {
        if (isRecording) {
            isRecording = false;
            
            // Đợi thread kết thúc
            if (recordThread != null) {
                try {
                    recordThread.join(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        
        closeAllSpeakers();
    }
    
    private void closeAllSpeakers() {
        for (SourceDataLine line : userAudioLines.values()) {
            if (line != null && line.isOpen()) {
                line.drain();
                line.stop();
                line.close();
            }
        }
        userAudioLines.clear();
        System.out.println("Đã đóng tất cả audio lines");
    }
}