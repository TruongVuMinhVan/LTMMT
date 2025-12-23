/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package BAI08_BT03;

/**
 *
 * @author tam18
 */
import javax.swing.*;
import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.TreeMap;

public class ReceiverGUI extends JFrame {

    private static final String MULTICAST_IP = "230.0.0.1";
    private static final int PORT = 4446;

    private JTextArea txtLog;

    public ReceiverGUI() {
        setTitle("Multicast File Receiver");
        setSize(500, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JButton btnReceive = new JButton("Bắt đầu nhận");
        btnReceive.setBounds(180, 20, 140, 30);
        add(btnReceive);

        txtLog = new JTextArea();
        JScrollPane scroll = new JScrollPane(txtLog);
        scroll.setBounds(20, 70, 450, 220);
        add(scroll);

        btnReceive.addActionListener(e -> receiveFile());
    }

    private void receiveFile() {
        new Thread(() -> {
            Map<Integer, byte[]> packets = new TreeMap<>();

            try (MulticastSocket socket = new MulticastSocket(PORT)) {
                InetAddress group = InetAddress.getByName(MULTICAST_IP);
                socket.joinGroup(group);

                txtLog.append("Đang chờ file...\n");

                while (true) {
                    byte[] buf = new byte[2048];
                    DatagramPacket packet = new DatagramPacket(buf, buf.length);
                    socket.receive(packet);

                    ByteBuffer bb = ByteBuffer.wrap(packet.getData());
                    int seq = bb.getInt();

                    if (seq == -1) {
                        txtLog.append("Nhận xong file!\n");
                        break;
                    }

                    int len = bb.getInt();
                    byte[] data = new byte[len];
                    bb.get(data, 0, len);

                    packets.put(seq, data);
                    txtLog.append("Nhận gói: " + seq + "\n");
                }

                socket.leaveGroup(group);

                String fileName = "received_" + System.currentTimeMillis() + ".txt";
                FileOutputStream fos = new FileOutputStream(fileName);
                for (byte[] data : packets.values()) {
                    fos.write(data);
                }
                fos.close();

                txtLog.append("File đã lưu: " + fileName + "\n");

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    public static void main(String[] args) {
        new ReceiverGUI().setVisible(true);
    }
}
