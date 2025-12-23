

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class VoiceChatClient {

    private static final String REMOTE_IP = "10.167.212.110"; 
    private static final int REMOTE_PORT = 5001; 
    private static final int RECEIVE_PORT = 5000; 

    private static final int SAMPLE_RATE = 8000;
    private static final int SAMPLE_SIZE_IN_BITS = 16;
    private static final int CHANNELS = 1;
    private static final boolean SIGNED = true;
    private static final boolean BIG_ENDIAN = false;
    private static final int FRAME_DURATION_MS = 20; // 20ms frame
    private static final int FRAME_SIZE = SAMPLE_RATE * (SAMPLE_SIZE_IN_BITS / 8) * CHANNELS * FRAME_DURATION_MS / 1000;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, SAMPLE_SIZE_IN_BITS, CHANNELS, SIGNED, BIG_ENDIAN);
    
    // --- Jitter Buffer ---
    private static final int BUFFER_SIZE_FRAMES = 10; 
    private static BlockingQueue<byte[]> audioBuffer = new LinkedBlockingQueue<>(BUFFER_SIZE_FRAMES);

    public static void main(String[] args) {
        System.out.println("=== Ứng dụng Voice Chat UDP 2 Chiều ===");
        System.out.println("Máy này lắng nghe trên cổng: " + RECEIVE_PORT);
        System.out.println("Máy này gửi đến: " + REMOTE_IP + ":" + REMOTE_PORT);

        // Khởi tạo luồng Nhận và Phát lại
        Thread receiverThread = new Thread(new AudioReceiverThread());
        receiverThread.start();

        // Khởi tạo luồng Thu âm và Gửi
        Thread senderThread = new Thread(new AudioSenderThread());
        senderThread.start();
    }

    // =================================================================
    // Luồng 1: NHẬN VÀ PHÁT LẠI (Receiver Thread)
    // =================================================================
    private static class AudioReceiverThread implements Runnable {
        @Override
        public void run() {
            DatagramSocket socket = null;
            SourceDataLine line = null;
            try {
                // 1. Khởi tạo Loa (SourceDataLine)
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, FORMAT);
                line = (SourceDataLine) AudioSystem.getLine(info);
                line.open(FORMAT, FRAME_SIZE * 5); 
                line.start();

                // 2. Khởi tạo UDP Socket để lắng nghe
                socket = new DatagramSocket(RECEIVE_PORT);
                byte[] buffer = new byte[FRAME_SIZE];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                System.out.println(" [RECEIVER] Đã bắt đầu lắng nghe.");

                // Chạy luồng Playback độc lập (để phát âm thanh từ buffer)
                Thread playbackThread = new Thread(new PlaybackWorker(line));
                playbackThread.start();

                // Vòng lặp Nhận gói tin mạng
                while (!Thread.currentThread().isInterrupted()) {
                    socket.receive(packet);
                    
                    // Copy dữ liệu và đưa vào buffer
                    byte[] data = new byte[packet.getLength()];
                    System.arraycopy(packet.getData(), packet.getOffset(), data, 0, packet.getLength());
                    
                    // Quản lý Jitter Buffer
                    if (audioBuffer.size() < BUFFER_SIZE_FRAMES) {
                        audioBuffer.put(data);
                    } else {
                        // Bỏ gói tin để giảm độ trễ
                        // System.out.println("Buffer đầy. Drop gói.");
                    }
                }
            } catch (LineUnavailableException | IOException | InterruptedException e) {
                // Không in lỗi InterruptedException khi luồng bị ngắt
                if (!(e instanceof InterruptedException)) e.printStackTrace();
            } finally {
                if (line != null) line.close();
                if (socket != null) socket.close();
            }
        }
    }

    // =================================================================
    // Luồng Phụ: PLAYBACK (Phát lại dữ liệu từ buffer)
    // =================================================================
    private static class PlaybackWorker implements Runnable {
        private final SourceDataLine line;

        public PlaybackWorker(SourceDataLine line) {
            this.line = line;
        }

        @Override
        public void run() {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    // Lấy gói tin từ buffer. Nếu rỗng, thread sẽ chờ.
                    byte[] audioData = audioBuffer.take(); 
                    
                    // Phát dữ liệu âm thanh
                    line.write(audioData, 0, audioData.length);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); 
            }
        }
    }


    // =================================================================
    // Luồng 2: THU ÂM VÀ GỬI (Sender Thread)
    // =================================================================
    private static class AudioSenderThread implements Runnable {
        @Override
        public void run() {
            TargetDataLine line = null;
            DatagramSocket socket = null;
            byte[] buffer = new byte[FRAME_SIZE];
            
            try {
                // 1. Khởi tạo Microphone (TargetDataLine)
                DataLine.Info info = new DataLine.Info(TargetDataLine.class, FORMAT);
                line = (TargetDataLine) AudioSystem.getLine(info);
                line.open(FORMAT, FRAME_SIZE);
                line.start();

                // 2. Khởi tạo UDP Socket gửi
                InetAddress address = InetAddress.getByName(REMOTE_IP);
                socket = new DatagramSocket(); // Bind vào port ngẫu nhiên
                
                System.out.println(" [SENDER] Đã bắt đầu gửi âm thanh.");

                // Vòng lặp Gửi
                while (!Thread.currentThread().isInterrupted()) {
                    // Đọc một khung (frame) dữ liệu từ microphone
                    int bytesRead = line.read(buffer, 0, buffer.length);
                    
                    // Tạo gói tin UDP
                    DatagramPacket packet = new DatagramPacket(buffer, bytesRead, address, REMOTE_PORT);
                    
                    // Gửi gói tin
                    socket.send(packet);

                    // Tùy chọn: Thêm độ trễ để điều chỉnh tốc độ gửi chính xác hơn
                    // Thread.sleep(FRAME_DURATION_MS); 
                }
            } catch (LineUnavailableException | IOException e) {
                e.printStackTrace();
            } finally {
                if (line != null) line.close();
                if (socket != null) socket.close();
            }
        }
    }
}