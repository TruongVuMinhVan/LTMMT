package bai05.bai05_bt04;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI05_BT04 - Client tai file tu Server
 * Tac gia: Truong Vu Minh Van - 2280603646 - 22DTHG4
 */
public class Client_BT04 {
    private static final String HOST = "localhost";
    private static final int PORT = 12348;
    private static final String DOWNLOAD_DIR = "D:\\STUDY\\LTMMT\\tuan3-p2\\project\\BAI05\\BAI05_BT04\\downloads\\";

    public static void main(String[] args) {

        System.out.printf("========================================\n");
        System.out.printf("Ho ten: Truong Vu Minh Van\n");
        System.out.printf("MSSV: 2280603646\n");
        System.out.printf("========================================\n\n");

        // Tao thu muc download neu chua ton tai
        File directory = new File(DOWNLOAD_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.printf("=== Client Tai File ===\n");
        System.out.printf("Nhap ten file can tai tu server: ");
        String fileName = scanner.nextLine();

        try (
            Socket socket = new Socket(HOST, PORT);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream())
        ) {
            System.out.printf("Da ket noi den server\n");

            // Gui ten file can tai
            dos.writeUTF(fileName);

            // Nhan xac nhan file co ton tai khong
            boolean fileExists = dis.readBoolean();

            if (!fileExists) {
                String error = dis.readUTF();
                System.out.printf("Loi: %s\n", error);
                return;
            }

            // Nhan kich thuoc file
            long fileSize = dis.readLong();
            System.out.printf("Kich thuoc file: %d bytes\n", fileSize);

            // Nhan noi dung file
            File file = new File(DOWNLOAD_DIR + fileName);
            FileOutputStream fos = new FileOutputStream(file);

            byte[] buffer = new byte[4096];
            int bytesRead;
            long totalRead = 0;

            System.out.printf("Dang tai file...\n");
            while (totalRead < fileSize &&
                  (bytesRead = dis.read(buffer, 0,
                   (int)Math.min(buffer.length, fileSize - totalRead))) != -1) {
                fos.write(buffer, 0, bytesRead);
                totalRead += bytesRead;
                System.out.printf("\rDa tai: %d/%d bytes", totalRead, fileSize);
            }
            System.out.printf("\n");

            fos.close();
            System.out.printf("File da duoc luu tai: %s\n", file.getAbsolutePath());

        } catch (UnknownHostException e) {
            System.err.printf("Khong tim thay host: %s\n", HOST);
        } catch (IOException e) {
            System.err.printf("Loi I/O: %s\n", e.getMessage());
        } finally {
            scanner.close();
        }
    }
}
