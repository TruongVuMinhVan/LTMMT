/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package BAI08_BT03;

/**
 *
 * @author tam18
 */
import java.io.File;
import java.io.FileInputStream;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.nio.ByteBuffer;

public class MulticastFileSender {

    private static final String MULTICAST_IP = "230.0.0.1";
    private static final int PORT = 4446;
    private static final int PACKET_SIZE = 1024; // 1KB data mỗi gói

    public static void main(String[] args) {
        File file = new File("send.txt"); // file cần gửi

        try (MulticastSocket socket = new MulticastSocket()) {
            InetAddress group = InetAddress.getByName(MULTICAST_IP);
            FileInputStream fis = new FileInputStream(file);

            byte[] buffer = new byte[PACKET_SIZE];
            int bytesRead;
            int sequenceNumber = 0;

            while ((bytesRead = fis.read(buffer)) != -1) {
                ByteBuffer packetBuffer = ByteBuffer.allocate(8 + bytesRead);
                packetBuffer.putInt(sequenceNumber);     // số thứ tự gói
                packetBuffer.putInt(bytesRead);           // độ dài dữ liệu
                packetBuffer.put(buffer, 0, bytesRead);   // dữ liệu file

                byte[] packetData = packetBuffer.array();
                DatagramPacket packet =
                        new DatagramPacket(packetData, packetData.length, group, PORT);

                socket.send(packet);
                System.out.println("Đã gửi gói số: " + sequenceNumber);

                sequenceNumber++;
                Thread.sleep(10); // giảm nghẽn mạng
            }

            // Gửi gói kết thúc
            ByteBuffer endBuffer = ByteBuffer.allocate(4);
            endBuffer.putInt(-1);
            DatagramPacket endPacket =
                    new DatagramPacket(endBuffer.array(), endBuffer.array().length, group, PORT);
            socket.send(endPacket);

            fis.close();
            System.out.println("Gửi file hoàn tất!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

