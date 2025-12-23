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

public class SenderGUI extends JFrame {

    private static final String MULTICAST_IP = "230.0.0.1";
    private static final int PORT = 4446;
    private static final int PACKET_SIZE = 1024;

    private JTextField txtFile;
    private JTextArea txtLog;
    private File selectedFile;

    public SenderGUI() {
        setTitle("Multicast File Sender");
        setSize(500, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JLabel lbl = new JLabel("File:");
        lbl.setBounds(20, 20, 50, 25);
        add(lbl);

        txtFile = new JTextField();
        txtFile.setBounds(70, 20, 300, 25);
        txtFile.setEditable(false);
        add(txtFile);

        JButton btnChoose = new JButton("Chọn file");
        btnChoose.setBounds(380, 20, 90, 25);
        add(btnChoose);

        JButton btnSend = new JButton("Gửi file");
        btnSend.setBounds(180, 60, 120, 30);
        add(btnSend);

        txtLog = new JTextArea();
        JScrollPane scroll = new JScrollPane(txtLog);
        scroll.setBounds(20, 110, 450, 180);
        add(scroll);

        // Chọn file
        btnChoose.addActionListener(e -> chooseFile());

        // Gửi file
        btnSend.addActionListener(e -> sendFile());
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            txtFile.setText(selectedFile.getAbsolutePath());
        }
    }

    private void sendFile() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn file!");
            return;
        }

        new Thread(() -> {
            try (MulticastSocket socket = new MulticastSocket()) {
                InetAddress group = InetAddress.getByName(MULTICAST_IP);
                FileInputStream fis = new FileInputStream(selectedFile);

                byte[] buffer = new byte[PACKET_SIZE];
                int bytesRead, seq = 0;

                while ((bytesRead = fis.read(buffer)) != -1) {
                    ByteBuffer bb = ByteBuffer.allocate(8 + bytesRead);
                    bb.putInt(seq);
                    bb.putInt(bytesRead);
                    bb.put(buffer, 0, bytesRead);

                    DatagramPacket packet =
                            new DatagramPacket(bb.array(), bb.array().length, group, PORT);
                    socket.send(packet);
                    txtLog.append("Đã gửi gói: " + seq + "\n");
                    seq++;
                    Thread.sleep(5);
                }

                // Gói kết thúc
                ByteBuffer end = ByteBuffer.allocate(4);
                end.putInt(-1);
                socket.send(new DatagramPacket(end.array(), end.array().length, group, PORT));

                fis.close();
                txtLog.append("Gửi file hoàn tất!\n");

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    public static void main(String[] args) {
        new SenderGUI().setVisible(true);
    }
}

