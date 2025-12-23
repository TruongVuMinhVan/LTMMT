/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package BAI08_BT03;

/**
 *
 * @author tam18
 */
import java.io.FileOutputStream;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.TreeMap;

public class MulticastFileReceiver {

    private static final String MULTICAST_IP = "230.0.0.1";
    private static final int PORT = 4446;
    private static final int BUFFER_SIZE = 2048;

    public static void main(String[] args) {
        Map<Integer, byte[]> receivedPackets = new TreeMap<>();

        try (MulticastSocket socket = new MulticastSocket(PORT)) {
            InetAddress group = InetAddress.getByName(MULTICAST_IP);
            socket.joinGroup(group);

            System.out.println("Đang chờ nhận file...");

            while (true) {
                byte[] buffer = new byte[BUFFER_SIZE];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                ByteBuffer byteBuffer = ByteBuffer.wrap(packet.getData());
                int sequenceNumber = byteBuffer.getInt();

                if (sequenceNumber == -1) {
                    System.out.println("Đã nhận gói kết thúc!");
                    break;
                }

                int dataLength = byteBuffer.getInt();
                byte[] data = new byte[dataLength];
                byteBuffer.get(data, 0, dataLength);

                receivedPackets.put(sequenceNumber, data);
                System.out.println("Nhận gói số: " + sequenceNumber);
            }

            socket.leaveGroup(group);
            socket.close();

            // Ghi file
            FileOutputStream fos = new FileOutputStream("received.txt");
            for (byte[] data : receivedPackets.values()) {
                fos.write(data);
            }
            fos.close();

            System.out.println("File đã được lưu thành công!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

