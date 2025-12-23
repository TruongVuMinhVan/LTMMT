/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package BTCN.BAI04_BT03;

import java.io.*;
import java.net.InetAddress;
import java.net.URL;
import java.net.URLConnection;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author Truong Vu Minh Van 2280603646 22DTHG4
 */
public class BAI04_BT03 {
    private static final String BASE_PATH = "D:/STUDY/LTMMT/tuan3/project/TruongVuMinhVan/src/main/java/BTCN/BAI04_BT03/";
    private static final String URLS_FILE = BASE_PATH + "urls.txt";
    private static final String RESULT_FILE = BASE_PATH + "url_info.txt";
    private static final int TIMEOUT = 10000; // Timeout 10 giay

    public static void main(String[] args) {
        System.out.println("=== KIEM TRA DANH SACH URL VA LAY DIA CHI IP ===\n");

        try (
            BufferedReader reader = new BufferedReader(new FileReader(URLS_FILE));
            BufferedWriter writer = new BufferedWriter(new FileWriter(RESULT_FILE))
        ) {
            String urlString;
            int count = 0;
            int success = 0;
            int failed = 0;

            // Ghi header vao file ket qua
            writer.write("=== THONG TIN URL VA DIA CHI IP ===");
            writer.newLine();
            writer.write("Thoi gian: " + getCurrentTime());
            writer.newLine();
            writer.write("=".repeat(80));
            writer.newLine();
            writer.newLine();

            while ((urlString = reader.readLine()) != null) {
                urlString = urlString.trim();
                if (urlString.isEmpty() || urlString.startsWith("#")) {
                    continue; // Bo qua dong trong hoac comment
                }

                count++;
                System.out.println("(" + count + ") Dang xu ly: " + urlString);

                long startTime = System.currentTimeMillis();

                try {
                    // Tao URL object
                    URL url = new URL(urlString);
                    
                    // Lay ten mien tu URL
                    String host = url.getHost();
                    
                    // Lay dia chi IP
                    String ipAddress = "N/A";
                    try {
                        InetAddress address = InetAddress.getByName(host);
                        ipAddress = address.getHostAddress();
                        System.out.println("    [IP] " + ipAddress);
                    } catch (UnknownHostException e) {
                        System.out.println("    [CANH BAO] Khong lay duoc IP: " + e.getMessage());
                    }

                    // Ket noi den URL de lay noi dung
                    URLConnection connection = url.openConnection();
                    connection.setConnectTimeout(TIMEOUT);
                    connection.setReadTimeout(TIMEOUT);
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0");

                    // Doc noi dung va dem so ky tu
                    int charCount = 0;
                    try (BufferedReader htmlReader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()))) {
                        String line;
                        while ((line = htmlReader.readLine()) != null) {
                            charCount += line.length();
                        }
                    }

                    long endTime = System.currentTimeMillis();
                    long duration = endTime - startTime;

                    System.out.println("    [NOI DUNG] So ky tu: " + charCount);
                    System.out.println("    [THOI GIAN] " + duration + " ms");
                    System.out.println("    [TRANG THAI] Thanh cong");

                    // Ghi vao file ket qua
                    writer.write("URL: " + urlString);
                    writer.newLine();
                    writer.write("Host: " + host);
                    writer.newLine();
                    writer.write("Dia chi IP: " + ipAddress);
                    writer.newLine();
                    writer.write("So ky tu: " + formatNumber(charCount));
                    writer.newLine();
                    writer.write("Thoi gian xu ly: " + duration + " ms");
                    writer.newLine();
                    writer.write("Trang thai: THANH CONG");
                    writer.newLine();
                    writer.write("-".repeat(80));
                    writer.newLine();
                    writer.newLine();

                    success++;

                } catch (IOException e) {
                    long endTime = System.currentTimeMillis();
                    long duration = endTime - startTime;

                    String errorMsg = e.getMessage();
                    System.out.println("    [LOI] " + errorMsg);
                    System.out.println("    [THOI GIAN] " + duration + " ms");
                    System.out.println("    [TRANG THAI] That bai");

                    // Ghi loi vao file ket qua
                    writer.write("URL: " + urlString);
                    writer.newLine();
                    writer.write("Dia chi IP: N/A");
                    writer.newLine();
                    writer.write("So ky tu: 0");
                    writer.newLine();
                    writer.write("Thoi gian xu ly: " + duration + " ms");
                    writer.newLine();
                    writer.write("Trang thai: THAT BAI");
                    writer.newLine();
                    writer.write("Loi: " + errorMsg);
                    writer.newLine();
                    writer.write("-".repeat(80));
                    writer.newLine();
                    writer.newLine();

                    failed++;
                }

                System.out.println(); // Dong trong
            }

            // Ghi thong ke vao file
            writer.write("=".repeat(80));
            writer.newLine();
            writer.write("THONG KE TONG KET:");
            writer.newLine();
            writer.write("Tong so URL: " + count);
            writer.newLine();
            writer.write("Thanh cong: " + success);
            writer.newLine();
            writer.write("That bai: " + failed);
            writer.newLine();
            writer.write("Ty le thanh cong: " + String.format("%.2f", (count > 0 ? (success * 100.0 / count) : 0)) + "%");
            writer.newLine();
            writer.write("Thoi gian hoan tat: " + getCurrentTime());
            writer.newLine();

            // Hien thi thong ke len man hinh
            System.out.println("=== THONG KE KET QUA ===");
            System.out.println("Tong so URL: " + count);
            System.out.println("Thanh cong: " + success);
            System.out.println("That bai: " + failed);
            System.out.println("Ty le thanh cong: " + String.format("%.2f", (count > 0 ? (success * 100.0 / count) : 0)) + "%");
            System.out.println("\nKet qua da duoc luu vao: " + RESULT_FILE);
            System.out.println("\nTruong Vu Minh Van 2280603646 G4");

        } catch (FileNotFoundException e) {
            System.err.println("Loi: Khong tim thay file " + URLS_FILE);
            System.err.println("Vui long tao file urls.txt voi danh sach URL.");
        } catch (IOException e) {
            System.err.println("Loi khi xu ly file: " + e.getMessage());
        }
    }

    /**
     * Dinh dang so voi dau phan cach hang ngan
     */
    private static String formatNumber(int number) {
        return String.format("%,d", number);
    }

    /**
     * Lay thoi gian hien tai
     */
    private static String getCurrentTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }
}