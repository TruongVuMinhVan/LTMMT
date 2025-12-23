/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package BT01;

/**
 *
 * @author TruongVuMinhVan_3646
 */
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;

public class MulticastReceiver {
    // Địa chỉ Multicast và Cổng
    private static final String MULTICAST_GROUP = "224.1.1.1";
    private static final int PORT = 4444;
    private static final int MAX_LEN = 1024; // Kích thước buffer tối đa
    
    public static void main(String[] args) {
        MulticastSocket socket = null;
        try {
            // 1. Lấy địa chỉ IP của nhóm Multicast
            InetAddress group = InetAddress.getByName(MULTICAST_GROUP);

            // 2. Tạo MulticastSocket và gắn vào cổng lắng nghe
            socket = new MulticastSocket(PORT);

            // 3. Tham gia vào nhóm Multicast
            socket.joinGroup(group);
            // SỬA: Tiếng Việt không dấu
            System.out.println("Da tham gia nhom Multicast: " + MULTICAST_GROUP + ":" + PORT + ". Dang cho thong diep...");

            // Chuẩn bị gói tin để nhận
            byte[] buffer = new byte[MAX_LEN];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            
            // 4. Nhận gói tin
            socket.receive(packet); // Chương trình sẽ bị chặn tại đây cho đến khi nhận được gói tin

            // Giải mã và hiển thị thông điệp
            String receivedMessage = new String(packet.getData(), 0, packet.getLength());
            // SỬA: Tiếng Việt không dấu
            System.out.println("Da nhan thong diep tu " + packet.getAddress().getHostAddress() + ": " + receivedMessage);

            // 5. Rời khỏi nhóm Multicast (kết thúc chương trình)
            socket.leaveGroup(group);
            // SỬA: Tiếng Việt không dấu
            System.out.println("Da roi khoi nhom Multicast.");

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }
}