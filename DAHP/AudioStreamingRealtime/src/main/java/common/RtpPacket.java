package common;

import java.net.DatagramPacket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class RtpPacket {
    private int payloadType;
    private byte[] data;
    
    // --- Constructor Gửi ---
    public RtpPacket(int payloadType, byte[] data) {
        this.payloadType = payloadType;
        this.data = data;
    }

    // --- Constructor Nhận ---
    public RtpPacket(DatagramPacket packet) {
        byte[] rawData = packet.getData();
        this.payloadType = rawData[0];
        
        int length = packet.getLength() - 1;
        if (length > 0) {
            this.data = new byte[length];
            System.arraycopy(rawData, 1, this.data, 0, length);
        } else {
            this.data = new byte[0];
        }
    }

    public byte[] toBytes() {
        byte[] buffer = new byte[data.length + 1];
        buffer[0] = (byte) payloadType;
        System.arraycopy(data, 0, buffer, 1, data.length);
        return buffer;
    }

    public int getPayloadType() { return payloadType; }
    public byte[] getData() { return data; }
    public String getTextContent() { return new String(data, StandardCharsets.UTF_8).trim(); }

    // --- STATIC HELPER: Đóng gói ID người nói vào Audio ---
    public static byte[] packAudioWithId(byte[] audioData, String senderId) {
        byte[] idBytes = senderId.getBytes(StandardCharsets.UTF_8);
        // Cấu trúc: [TYPE] [Len ID] [ID Bytes] [Audio Data]
        int totalLen = 1 + 1 + idBytes.length + audioData.length;
        byte[] buffer = new byte[totalLen];

        buffer[0] = (byte) AppConfig.TYPE_AUDIO;
        buffer[1] = (byte) idBytes.length;
        System.arraycopy(idBytes, 0, buffer, 2, idBytes.length);
        System.arraycopy(audioData, 0, buffer, 2 + idBytes.length, audioData.length);

        return buffer;
    }

    // --- STATIC HELPER: Bóc tách ID và Audio ---
    public static Object[] unpackAudioWithId(byte[] rawPacketData) {
        // rawPacketData[0] là TYPE (đã biết)
        int idLen = rawPacketData[1];
        String senderId = new String(rawPacketData, 2, idLen, StandardCharsets.UTF_8);
        
        int audioStart = 2 + idLen;
        int audioLen = rawPacketData.length - audioStart;
        byte[] audioData = new byte[audioLen];
        System.arraycopy(rawPacketData, audioStart, audioData, 0, audioLen);
        
        // Trả về {Tên người nói, Dữ liệu âm thanh}
        return new Object[]{senderId, audioData};
    }
}