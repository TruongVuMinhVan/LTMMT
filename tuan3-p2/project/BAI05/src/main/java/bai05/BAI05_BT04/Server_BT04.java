package bai05.bai05_bt04;

import java.io.*;
import java.net.*;

/**
 * BAI05_BT04 - Server gui file cho Client
 * Tac gia: Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Server_BT04 {
    private static final int PORT = 12348;
    private static final String FILES_DIR = "D:\\STUDY\\LTMMT\\tuan3-p2\\project\\BAI05\\src\\main\\java\\bai05\\BAI05_BT04\\server_files\\";

    public static void main(String[] args) {
        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");

        // Tao thu muc chua file neu chua ton tai
        File directory = new File(FILES_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.printf("Server gui file dang chay tren cong %d\n", PORT);
            System.out.printf("Thu muc chua file: %s\n", FILES_DIR);
            System.out.printf("Dang cho client ket noi...\n");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.printf("Client da ket noi: %s\n", clientSocket.getInetAddress().toString());
                new Thread(() -> handleClient(clientSocket)).start();
            }

        } catch (IOException e) {
            System.err.printf("Loi server: %s\n", e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        try (
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream())
        ) {
            // Nhan ten file client muon tai
            String fileName = dis.readUTF();
            System.out.printf("Client yeu cau file: %s\n", fileName);

            File file = new File(FILES_DIR + fileName);

            if (!file.exists() || !file.isFile()) {
                dos.writeBoolean(false);
                dos.writeUTF("File khong ton tai!");
                System.out.printf("File khong ton tai: %s\n", fileName);
                return;
            }

            // Xac nhan file ton tai
            dos.writeBoolean(true);

            // Gui kich thuoc file
            dos.writeLong(file.length());

            // Gui noi dung file
            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[4096];
            int bytesRead;
            long totalSent = 0;

            System.out.printf("Dang gui file: %s\n", fileName);
            while ((bytesRead = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, bytesRead);
                totalSent += bytesRead;
            }

            fis.close();
            System.out.printf("Da gui xong: %d bytes\n", totalSent);

        } catch (IOException e) {
            System.err.printf("Loi xu ly client: %s\n", e.getMessage());
        } finally {
            try {
                socket.close();
                System.out.printf("Da dong ket noi voi client\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
