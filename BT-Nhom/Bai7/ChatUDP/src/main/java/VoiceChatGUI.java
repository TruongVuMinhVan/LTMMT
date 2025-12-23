

import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class VoiceChatGUI extends JFrame {

    // --- GUI Components ---
    private JTextField remoteIpField, remotePortField, localPortField;
    private JButton connectButton;
    private JLabel statusLabel;

    // --- Cấu hình Mạng & Âm thanh ---
    private static final int SAMPLE_RATE = 8000;
    private static final int SAMPLE_SIZE_IN_BITS = 16;
    private static final int CHANNELS = 1;
    private static final boolean SIGNED = true;
    private static final boolean BIG_ENDIAN = false;
    private static final int FRAME_DURATION_MS = 20; 
    private static final int FRAME_SIZE = SAMPLE_RATE * (SAMPLE_SIZE_IN_BITS / 8) * CHANNELS * FRAME_DURATION_MS / 1000;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, SAMPLE_SIZE_IN_BITS, CHANNELS, SIGNED, BIG_ENDIAN);

    // --- Jitter Buffer ---
    private static final int BUFFER_SIZE_FRAMES = 10;
    // Buffer phải là static vì nó được chia sẻ giữa Receiver Thread và Playback Worker Thread
    private static BlockingQueue<byte[]> audioBuffer = new LinkedBlockingQueue<>(BUFFER_SIZE_FRAMES);

    public VoiceChatGUI() {
        super("UDP Voice Chat Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- 1. Panel Nhập liệu ---
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        
        remoteIpField = new JTextField("10.167.212.254"); // IP mặc định
        remotePortField = new JTextField("5001"); // Port đích mặc định
        localPortField = new JTextField("5000"); // Port lắng nghe mặc định
        connectButton = new JButton("Bắt đầu Chat");
        
        inputPanel.add(new JLabel("IP Đối diện (Remote IP):"));
        inputPanel.add(remoteIpField);
        inputPanel.add(new JLabel("Cổng Đối diện (Remote Port):"));
        inputPanel.add(remotePortField);
        inputPanel.add(new JLabel("Cổng Lắng nghe (Local Port):"));
        inputPanel.add(localPortField);
        inputPanel.add(new JLabel("")); // Ô trống cho cân đối
        inputPanel.add(connectButton);

        // --- 2. Panel Trạng thái ---
        statusLabel = new JLabel("Chưa kết nối. Nhập IP và nhấn Bắt đầu.", SwingConstants.CENTER);
        statusLabel.setForeground(Color.BLUE);

        // --- Cấu hình Main Frame ---
        add(inputPanel, BorderLayout.NORTH);
        add(statusLabel, BorderLayout.SOUTH);
        
        // --- Gắn Sự kiện (ActionListener) ---
        connectButton.addActionListener(new ConnectAction());
        
        pack(); // Tự động điều chỉnh kích thước
        setVisible(true);
    }
    
    // =================================================================
    // Action Listener khi nhấn nút Bắt đầu
    // =================================================================
    private class ConnectAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String remoteIp = remoteIpField.getText().trim();
                int remotePort = Integer.parseInt(remotePortField.getText().trim());
                int localPort = Integer.parseInt(localPortField.getText().trim());
                
                // Khởi tạo và chạy luồng Nhận
                Thread receiverThread = new Thread(new AudioReceiverThread(localPort));
                receiverThread.start();

                // Khởi tạo và chạy luồng Gửi
                Thread senderThread = new Thread(new AudioSenderThread(remoteIp, remotePort));
                senderThread.start();
                
                statusLabel.setText(String.format("Đã khởi động! Gửi đến %s:%d | Nhận trên cổng %d", remoteIp, remotePort, localPort));
                connectButton.setEnabled(false); // Vô hiệu hóa nút sau khi kết nối
                
            } catch (NumberFormatException ex) {
                statusLabel.setText("LỖI: Port phải là số nguyên hợp lệ!");
                statusLabel.setForeground(Color.RED);
            } catch (Exception ex) {
                statusLabel.setText("LỖI KHỞI ĐỘNG: " + ex.getMessage());
                statusLabel.setForeground(Color.RED);
                ex.printStackTrace();
            }
        }
    }


    // =================================================================
    // CLASS CHÍNH: Main Method
    // =================================================================
    public static void main(String[] args) {
        // Đảm bảo GUI chạy trên Event Dispatch Thread (luồng chính của Swing)
        SwingUtilities.invokeLater(() -> new VoiceChatGUI());
    }
    
    // -----------------------------------------------------------------
    // CÁC LỚP LUỒNG (Được điều chỉnh để nhận tham số qua Constructor)
    // -----------------------------------------------------------------

    // Luồng 1: NHẬN VÀ PHÁT LẠI (Receiver Thread)
    private static class AudioReceiverThread implements Runnable {
        private final int receivePort;
        
        public AudioReceiverThread(int receivePort) {
            this.receivePort = receivePort;
        }

        @Override
        public void run() {
            DatagramSocket socket = null;
            SourceDataLine line = null;
            // ... (Phần còn lại giữ nguyên logic khởi tạo Loa, Socket, và Vòng lặp Nhận)
            try {
                // 1. Khởi tạo Loa
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, FORMAT);
                line = (SourceDataLine) AudioSystem.getLine(info);
                line.open(FORMAT, FRAME_SIZE * 5); 
                line.start();

                // 2. Khởi tạo UDP Socket để lắng nghe
                socket = new DatagramSocket(receivePort);
                byte[] buffer = new byte[FRAME_SIZE];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                // Chạy luồng Playback độc lập
                Thread playbackThread = new Thread(new PlaybackWorker(line));
                playbackThread.start();

                // Vòng lặp Nhận gói tin mạng
                while (!Thread.currentThread().isInterrupted()) {
                    socket.receive(packet);
                    byte[] data = new byte[packet.getLength()];
                    System.arraycopy(packet.getData(), packet.getOffset(), data, 0, packet.getLength());
                    
                    if (audioBuffer.size() < BUFFER_SIZE_FRAMES) {
                        audioBuffer.put(data);
                    } // else: Bỏ gói tin
                }
            } catch (LineUnavailableException | IOException | InterruptedException e) {
                 System.err.println("[RECEIVER ERROR]: " + e.getMessage());
            } finally {
                if (line != null) line.close();
                if (socket != null) socket.close();
            }
        }
    }

    // Luồng Phụ: PLAYBACK (Phát lại dữ liệu từ buffer)
    private static class PlaybackWorker implements Runnable {
        private final SourceDataLine line;
        // ... (Logic Playback giữ nguyên)
        public PlaybackWorker(SourceDataLine line) { this.line = line; }

        @Override
        public void run() {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    byte[] audioData = audioBuffer.take(); 
                    line.write(audioData, 0, audioData.length);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); 
            }
        }
    }


    // Luồng 2: THU ÂM VÀ GỬI (Sender Thread)
    private static class AudioSenderThread implements Runnable {
        private final String remoteIp;
        private final int remotePort;

        public AudioSenderThread(String remoteIp, int remotePort) {
            this.remoteIp = remoteIp;
            this.remotePort = remotePort;
        }

        @Override
        public void run() {
            TargetDataLine line = null;
            DatagramSocket socket = null;
            byte[] buffer = new byte[FRAME_SIZE];
            
            // ... (Phần còn lại giữ nguyên logic khởi tạo Mic, Socket, và Vòng lặp Gửi)
            try {
                // 1. Khởi tạo Microphone
                DataLine.Info info = new DataLine.Info(TargetDataLine.class, FORMAT);
                line = (TargetDataLine) AudioSystem.getLine(info);
                line.open(FORMAT, FRAME_SIZE);
                line.start();

                // 2. Khởi tạo UDP Socket gửi
                InetAddress address = InetAddress.getByName(remoteIp);
                socket = new DatagramSocket();
                
                // Vòng lặp Gửi
                while (!Thread.currentThread().isInterrupted()) {
                    int bytesRead = line.read(buffer, 0, buffer.length);
                    DatagramPacket packet = new DatagramPacket(buffer, bytesRead, address, remotePort);
                    socket.send(packet);
                }
            } catch (LineUnavailableException | IOException e) {
                 System.err.println("[SENDER ERROR]: " + e.getMessage());
            } finally {
                if (line != null) line.close();
                if (socket != null) socket.close();
            }
        }
    }
}