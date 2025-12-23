package bai05.bai05_bt03;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Server_BT03 {
    private static final int PORT = 12347;
    private static final String SAVE_DIR = "D:\\STUDY\\LTMMT\\tuan3-p2\\project\\BAI05\\src\\main\\java\\bai05\\BAI05_BT03\\received_files\\";

    public static void main(String[] args) {

        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");

        // Tao thu muc neu chua ton tai
        File directory = new File(SAVE_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.printf("Server nhan file dang chay tren cong %d\n", PORT);
            System.out.printf("Thu muc luu file: %s\n", SAVE_DIR);
            System.out.printf("Dang cho client ket noi...\n");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.printf("Client da ket noi: %s\n",
                        clientSocket.getInetAddress().toString());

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

            // Nhan ten file
            String fileName = dis.readUTF();
            System.out.printf("Dang nhan file: %s\n", fileName);

            // Nhan kich thuoc file
            long fileSize = dis.readLong();
            System.out.printf("Kich thuoc: %d bytes\n", fileSize);

            // Tao file output
            File file = new File(SAVE_DIR + fileName);
            FileOutputStream fos = new FileOutputStream(file);

            byte[] buffer = new byte[4096];
            int bytesRead;
            long totalRead = 0;

            // Ghi noi dung file
            while (totalRead < fileSize &&
                  (bytesRead = dis.read(buffer, 0, (int) Math.min(buffer.length, fileSize - totalRead))) != -1) {
                
                fos.write(buffer, 0, bytesRead);
                totalRead += bytesRead;
            }

            fos.close();

            // Phan hoi cho client
            dos.writeUTF("File da duoc luu thanh cong!");
            System.out.printf("File da luu: %s\n", file.getAbsolutePath());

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
