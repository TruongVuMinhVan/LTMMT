/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package BTCN.BAI04_BT02;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 *
 * @author Truong Vu Minh Van 2280603646 22DTHG4
 */
public class BAI04_BT02 {
    private static final String BASE_PATH = "D:/STUDY/LTMMT/tuan3/project/TruongVuMinhVan/src/main/java/BTCN/BAI04_BT02/";
    private static final String URLS_FILE = BASE_PATH + "urls.txt";
    private static final String RESULTS_FILE = BASE_PATH + "results.txt";
    private static final String HOT_SITES_LOG = BASE_PATH + "hot_sites.log";
    private static final int HOT_THRESHOLD = 10; // Nguong de ghi vao hot_sites.log
    private static final int TIMEOUT = 10000; // Timeout 10 giay

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== TIM KIEM TU KHOA TREN TRANG WEB ===\n");
        
        // Nhap tu khoa can tim
        System.out.print("Nhap tu khoa can tim kiem: ");
        String keyword = scanner.nextLine().trim();
        
        if (keyword.isEmpty()) {
            System.out.println("Tu khoa khong duoc de trong!");
            scanner.close();
            return;
        }
        
        System.out.println("\nDang tim kiem tu khoa: \"" + keyword + "\"\n");
        
        try (
            BufferedReader reader = new BufferedReader(new FileReader(URLS_FILE));
            BufferedWriter writer = new BufferedWriter(new FileWriter(RESULTS_FILE));
            BufferedWriter hotLogger = new BufferedWriter(new FileWriter(HOT_SITES_LOG, true))
        ) {
            String urlString;
            int count = 0;
            int success = 0;
            int failed = 0;
            int hotSites = 0;

            // Ghi header vao file ket qua
            writer.write("=== KET QUA TIM KIEM TU KHOA: \"" + keyword + "\" ===");
            writer.newLine();
            writer.write("Thoi gian: " + getCurrentTime());
            writer.newLine();
            writer.write("----------------------------------------");
            writer.newLine();

            // Ghi vao hot sites log
            hotLogger.write("=== TIM KIEM LUC: " + getCurrentTime() + " | TU KHOA: \"" + keyword + "\" ===");
            hotLogger.newLine();

            while ((urlString = reader.readLine()) != null) {
                urlString = urlString.trim();
                if (urlString.isEmpty() || urlString.startsWith("#")) {
                    continue; // Bo qua dong trong hoac comment
                }

                count++;
                System.out.println("(" + count + ") Dang xu ly: " + urlString);

                try {
                    // Ket noi den URL
                    URL url = new URL(urlString);
                    URLConnection connection = url.openConnection();
                    connection.setConnectTimeout(TIMEOUT);
                    connection.setReadTimeout(TIMEOUT);
                    
                    // Thiet lap User-Agent de tranh bi chan
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0");

                    // Doc noi dung HTML
                    StringBuilder content = new StringBuilder();
                    try (BufferedReader htmlReader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()))) {
                        String line;
                        while ((line = htmlReader.readLine()) != null) {
                            content.append(line).append("\n");
                        }
                    }

                    // Dem so lan xuat hien cua tu khoa (khong phan biet chu hoa/thuong)
                    int occurrences = countOccurrences(content.toString(), keyword);

                    // Ghi ket qua vao file
                    writer.write(urlString + " | So lan xuat hien: " + occurrences);
                    writer.newLine();

                    // Hien thi len man hinh
                    System.out.println("    [THANH CONG] So lan xuat hien: " + occurrences);

                    // Kiem tra neu vuot nguong thi ghi vao hot_sites.log
                    if (occurrences > HOT_THRESHOLD) {
                        hotLogger.write(urlString + " | So lan: " + occurrences + " | Thoi gian: " + getCurrentTime());
                        hotLogger.newLine();
                        hotLogger.flush();
                        System.out.println("    [HOT SITE] Da ghi vao hot_sites.log");
                        hotSites++;
                    }

                    success++;

                } catch (IOException e) {
                    String errorMsg = "Loi ket noi: " + e.getMessage();
                    System.out.println("    [LOI] " + errorMsg);

                    // Ghi loi vao file ket qua
                    writer.write(urlString + " | FAILED | " + errorMsg);
                    writer.newLine();
                    failed++;
                }

                System.out.println(); // Dong trong
            }

            // Ghi footer vao file ket qua
            writer.write("----------------------------------------");
            writer.newLine();
            writer.write("THONG KE:");
            writer.newLine();
            writer.write("Tong so URL: " + count);
            writer.newLine();
            writer.write("Thanh cong: " + success);
            writer.newLine();
            writer.write("That bai: " + failed);
            writer.newLine();
            writer.write("Hot sites (>" + HOT_THRESHOLD + " lan): " + hotSites);
            writer.newLine();

            // Ghi ket thuc vao hot sites log
            hotLogger.write("=== KET THUC TIM KIEM | Tong hot sites: " + hotSites + " ===");
            hotLogger.newLine();
            hotLogger.newLine();

            // Thong ke ket qua
            System.out.println("=== KET QUA TIM KIEM ===");
            System.out.println("Tu khoa: \"" + keyword + "\"");
            System.out.println("Tong so URL: " + count);
            System.out.println("Thanh cong: " + success);
            System.out.println("That bai: " + failed);
            System.out.println("Hot sites (>" + HOT_THRESHOLD + " lan): " + hotSites);
            System.out.println("\nKet qua da duoc luu vao: " + RESULTS_FILE);
            if (hotSites > 0) {
                System.out.println("Hot sites da duoc luu vao: " + HOT_SITES_LOG);
            }
            System.out.println("\nTruong Vu Minh Van 2280603646 G4");

        } catch (FileNotFoundException e) {
            System.err.println("Loi: Khong tim thay file " + URLS_FILE);
            System.err.println("Vui long tao file urls.txt voi danh sach URL.");
        } catch (IOException e) {
            System.err.println("Loi khi xu ly file: " + e.getMessage());
        }
        
        scanner.close();
    }

    /**
     * Dem so lan xuat hien cua tu khoa trong noi dung (khong phan biet chu hoa/thuong)
     */
    private static int countOccurrences(String content, String keyword) {
        if (content == null || keyword == null || keyword.isEmpty()) {
            return 0;
        }

        String lowerContent = content.toLowerCase();
        String lowerKeyword = keyword.toLowerCase();
        int count = 0;
        int index = 0;

        while ((index = lowerContent.indexOf(lowerKeyword, index)) != -1) {
            count++;
            index += lowerKeyword.length();
        }

        return count;
    }

    /**
     * Lay thoi gian hien tai
     */
    private static String getCurrentTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }
}