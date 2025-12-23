/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package BTCN.BAI04_BT04;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author Truong Vu Minh Van 2280603646 22DTHG4
 */
public class BAI04_BT04 {
    private static final String BASE_PATH = "D:/STUDY/LTMMT/tuan3/project/TruongVuMinhVan/src/main/java/BTCN/BAI04_BT04/";
    private static final String WEBSITES_FILE = BASE_PATH + "websites.txt";
    private static final String ANALYSIS_FILE = BASE_PATH + "site_analysis.txt";
    private static final String IMPORTANT_LOG = BASE_PATH + "important_sites.log";
    private static final int IMPORTANT_THRESHOLD = 5; // Nguong de ghi vao important_sites.log
    private static final int TIMEOUT = 15000; // Timeout 15 giay

    public static void main(String[] args) {
        System.out.println("=== THU THAP VA PHAN TICH DU LIEU NHIEU TRANG WEB ===\n");

        try (
            BufferedReader reader = new BufferedReader(new FileReader(WEBSITES_FILE));
            BufferedWriter writer = new BufferedWriter(new FileWriter(ANALYSIS_FILE));
            BufferedWriter importantLogger = new BufferedWriter(new FileWriter(IMPORTANT_LOG, true))
        ) {
            String line;
            int count = 0;
            int success = 0;
            int failed = 0;
            int importantSites = 0;
            long totalLoadTime = 0;

            // Ghi header vao file phan tich
            writer.write("=== PHAN TICH TRANG WEB VA TU KHOA ===");
            writer.newLine();
            writer.write("Thoi gian bat dau: " + getCurrentTime());
            writer.newLine();
            writer.write("=".repeat(100));
            writer.newLine();
            writer.newLine();

            // Ghi header vao important log
            importantLogger.write("=== PHIEN PHAN TICH LUC: " + getCurrentTime() + " ===");
            importantLogger.newLine();

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue; // Bo qua dong trong hoac comment
                }

                // Phan tach URL va tu khoa (dinh dang: URL|TU_KHOA hoac URL SPACE TU_KHOA)
                String[] parts = line.contains("|") ? line.split("\\|") : line.split("\\s+", 2);
                
                if (parts.length < 2) {
                    System.out.println("Dinh dang khong hop le (bo qua): " + line);
                    continue;
                }

                String urlString = parts[0].trim();
                String keyword = parts[1].trim();

                count++;
                System.out.println("(" + count + ") URL: " + urlString);
                System.out.println("    Tu khoa: \"" + keyword + "\"");

                long startTime = System.currentTimeMillis();

                try {
                    // Ket noi den URL
                    URL url = new URL(urlString);
                    URLConnection connection = url.openConnection();
                    connection.setConnectTimeout(TIMEOUT);
                    connection.setReadTimeout(TIMEOUT);
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0");

                    // Doc noi dung HTML
                    StringBuilder content = new StringBuilder();
                    try (BufferedReader htmlReader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()))) {
                        String htmlLine;
                        while ((htmlLine = htmlReader.readLine()) != null) {
                            content.append(htmlLine).append("\n");
                        }
                    }

                    long endTime = System.currentTimeMillis();
                    long loadTime = endTime - startTime;
                    totalLoadTime += loadTime;

                    // Dem so lan xuat hien cua tu khoa
                    int occurrences = countOccurrences(content.toString(), keyword);

                    System.out.println("    [KET QUA] So lan xuat hien: " + occurrences);
                    System.out.println("    [THOI GIAN TAI] " + loadTime + " ms");
                    System.out.println("    [TRANG THAI] Thanh cong");

                    // Ghi vao file phan tich
                    writer.write("STT: " + count);
                    writer.newLine();
                    writer.write("URL: " + urlString);
                    writer.newLine();
                    writer.write("Tu khoa: " + keyword);
                    writer.newLine();
                    writer.write("So lan xuat hien: " + occurrences);
                    writer.newLine();
                    writer.write("Thoi gian tai trang: " + loadTime + " ms");
                    writer.newLine();
                    writer.write("Trang thai: THANH CONG");
                    writer.newLine();

                    // Kiem tra neu vuot nguong thi ghi vao important_sites.log
                    if (occurrences > IMPORTANT_THRESHOLD) {
                        System.out.println("    [QUAN TRONG] Da ghi vao important_sites.log");
                        
                        importantLogger.write("-".repeat(100));
                        importantLogger.newLine();
                        importantLogger.write("STT: " + count + " | Thoi gian: " + getCurrentTime());
                        importantLogger.newLine();
                        importantLogger.write("URL: " + urlString);
                        importantLogger.newLine();
                        importantLogger.write("Tu khoa: \"" + keyword + "\"");
                        importantLogger.newLine();
                        importantLogger.write("So lan xuat hien: " + occurrences + " lan (vuot nguong " + IMPORTANT_THRESHOLD + " lan)");
                        importantLogger.newLine();
                        importantLogger.write("Thoi gian tai: " + loadTime + " ms");
                        importantLogger.newLine();
                        importantLogger.write("Do quan trong: " + getImportanceLevel(occurrences));
                        importantLogger.newLine();
                        importantLogger.newLine();
                        importantLogger.flush();
                        
                        writer.write("Muc do quan trong: " + getImportanceLevel(occurrences) + " [DA GHI VAO LOG]");
                        writer.newLine();
                        
                        importantSites++;
                    }

                    writer.write("-".repeat(100));
                    writer.newLine();
                    writer.newLine();

                    success++;

                } catch (IOException e) {
                    long endTime = System.currentTimeMillis();
                    long loadTime = endTime - startTime;

                    String errorMsg = e.getMessage();
                    System.out.println("    [LOI] " + errorMsg);
                    System.out.println("    [THOI GIAN] " + loadTime + " ms");
                    System.out.println("    [TRANG THAI] That bai");

                    // Ghi loi vao file phan tich
                    writer.write("STT: " + count);
                    writer.newLine();
                    writer.write("URL: " + urlString);
                    writer.newLine();
                    writer.write("Tu khoa: " + keyword);
                    writer.newLine();
                    writer.write("So lan xuat hien: 0");
                    writer.newLine();
                    writer.write("Thoi gian tai trang: " + loadTime + " ms");
                    writer.newLine();
                    writer.write("Trang thai: THAT BAI");
                    writer.newLine();
                    writer.write("Loi: " + errorMsg);
                    writer.newLine();
                    writer.write("-".repeat(100));
                    writer.newLine();
                    writer.newLine();

                    failed++;
                }

                System.out.println(); // Dong trong
            }

            // Tinh thoi gian trung binh
            double avgLoadTime = count > 0 ? (double) totalLoadTime / count : 0;

            // Ghi thong ke vao file phan tich
            writer.write("=".repeat(100));
            writer.newLine();
            writer.write("THONG KE TONG KET:");
            writer.newLine();
            writer.write("Tong so trang web: " + count);
            writer.newLine();
            writer.write("Phan tich thanh cong: " + success);
            writer.newLine();
            writer.write("Phan tich that bai: " + failed);
            writer.newLine();
            writer.write("Trang web quan trong (>" + IMPORTANT_THRESHOLD + " lan): " + importantSites);
            writer.newLine();
            writer.write("Tong thoi gian tai: " + totalLoadTime + " ms");
            writer.newLine();
            writer.write("Thoi gian tai trung binh: " + String.format("%.2f", avgLoadTime) + " ms");
            writer.newLine();
            writer.write("Ty le thanh cong: " + String.format("%.2f", (count > 0 ? (success * 100.0 / count) : 0)) + "%");
            writer.newLine();
            writer.write("Thoi gian ket thuc: " + getCurrentTime());
            writer.newLine();

            // Ghi ket thuc vao important log
            importantLogger.write("=== KET THUC PHIEN | Tong so trang quan trong: " + importantSites + " ===");
            importantLogger.newLine();
            importantLogger.newLine();

            // Hien thi thong ke len man hinh
            System.out.println("=== THONG KE KET QUA ===");
            System.out.println("Tong so trang web: " + count);
            System.out.println("Phan tich thanh cong: " + success);
            System.out.println("Phan tich that bai: " + failed);
            System.out.println("Trang web quan trong (>" + IMPORTANT_THRESHOLD + " lan): " + importantSites);
            System.out.println("Tong thoi gian tai: " + totalLoadTime + " ms");
            System.out.println("Thoi gian tai trung binh: " + String.format("%.2f", avgLoadTime) + " ms");
            System.out.println("Ty le thanh cong: " + String.format("%.2f", (count > 0 ? (success * 100.0 / count) : 0)) + "%");
            System.out.println("\nKet qua da duoc luu vao: " + ANALYSIS_FILE);
            if (importantSites > 0) {
                System.out.println("Cac trang quan trong da duoc luu vao: " + IMPORTANT_LOG);
            }
            System.out.println("\nTruong Vu Minh Van 2280603646 G4");

        } catch (FileNotFoundException e) {
            System.err.println("Loi: Khong tim thay file " + WEBSITES_FILE);
            System.err.println("Vui long tao file websites.txt voi dinh dang: URL|TU_KHOA");
            System.err.println("Vi du: https://www.example.com|java");
        } catch (IOException e) {
            System.err.println("Loi khi xu ly file: " + e.getMessage());
        }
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
     * Xac dinh muc do quan trong dua tren so lan xuat hien
     */
    private static String getImportanceLevel(int occurrences) {
        if (occurrences > 50) {
            return "RAT CAO";
        } else if (occurrences > 20) {
            return "CAO";
        } else if (occurrences > 10) {
            return "TRUNG BINH";
        } else {
            return "THAP";
        }
    }

    /**
     * Lay thoi gian hien tai
     */
    private static String getCurrentTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }
}