package common;

import javax.sound.sampled.AudioFormat;

public class AppConfig {
    public static final int SERVER_PORT = 5000;
    public static final int BUFFER_SIZE = 4096; // Tăng buffer an toàn
    
    // Cấu hình âm thanh chuẩn
    public static final int AUDIO_FRAME_SIZE = 512; // Gói nhỏ để giảm trễ
    public static final AudioFormat AUDIO_FORMAT = new AudioFormat(8000, 16, 1, true, false);
    
    public static final byte TYPE_CONTROL = 0;
    public static final byte TYPE_AUDIO = 1;
}