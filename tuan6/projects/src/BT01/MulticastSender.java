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

public class MulticastSender {
    // Địa chỉ Multicast và Cổng
    private static final String MULTICAST_GROUP = "224.1.1.1";
    private static final int PORT = 4444;

    public static void main(String[] args) {
        MulticastSocket socket = null;
        try {
            // 1. Lấy địa chỉ IP của nhóm Multicast
            InetAddress group = InetAddress.getByName(MULTICAST_GROUP);

            // 2. Tạo MulticastSocket
            socket = new MulticastSocket();
            
            // Thiết lập TTL (Time-To-Live) để giới hạn phạm vi, ví dụ: 1 cho mạng cục bộ
            socket.setTimeToLive(1); 

            // Thông điệp gửi (SỬA: Tiếng Việt không dấu)
            String message = "Xin chao! Day la thong diep Multicast tu Sender.";
            byte[] data = message.getBytes();

            // 3. Tạo DatagramPacket chứa dữ liệu, địa chỉ và cổng đích
            DatagramPacket packet = new DatagramPacket(data, data.length, group, PORT);

            // 4. Gửi gói tin (SỬA: Tiếng Việt không dấu)
            System.out.println("Dang gui thong diep toi nhom: " + MULTICAST_GROUP + ":" + PORT);
            socket.send(packet);
            
            // (SỬA: Tiếng Việt không dấu)
            System.out.println("Da gui thanh cong: " + message);

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }
}