/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package BTCN.BAI04_BT01;

import java.io.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author Truong Vu Minh Van
 */
public class BAI04_BT01 {
    private static final String BASE_PATH = "D:/STUDY/LTMMT/tuan3/project/TruongVuMinhVan/src/main/java/BTCN/BAI04_BT01/";
    private static final String DOMAINS_FILE = BASE_PATH + "domains.txt";
    private static final String RESULT_FILE = BASE_PATH + "domain_ip.txt";
    private static final String ERROR_LOG = BASE_PATH + "errors.log";
    private static final long TIMEOUT_MS = 5000; // Nguong thoi gian ket noi 5 giay

    public static void main(String[] args) {
        System.out.println("=== BAT DAU KIEM TRA DANH SACH IP TU TEP ===\n");
        
        try (
            BufferedReader reader = new BufferedReader(new FileReader(DOMAINS_FILE));
            BufferedWriter writer = new BufferedWriter(new FileWriter(RESULT_FILE));
            BufferedWriter errorLogger = new BufferedWriter(new FileWriter(ERROR_LOG, true))
        ) {
            String domain;
            int count = 0;
            int success = 0;
            int failed = 0;

            // Ghi thoi gian bat dau vao log
            logMessage(errorLogger, "=== Bat dau kiem tra luc: " + getCurrentTime() + " ===");

            while ((domain = reader.readLine()) != null) {
                domain = domain.trim();
                if (domain.isEmpty() || domain.startsWith("#")) {
                    continue; // Bo qua dong trong hoac comment
                }

                count++;
                System.out.println("(" + count + ") Dang kiem tra: " + domain);

                try {
                    long startTime = System.currentTimeMillis();
                    
                    // Lay dia chi IP cua ten mien
                    InetAddress address = InetAddress.getByName(domain);
                    String ip = address.getHostAddress();
                    
                    // Kiem tra xem co phai la IP gia (DNS hijacking) khong
                    // Nhieu ISP redirect cac domain khong ton tai ve cung 1 IP
                    if (ip.equals("125.235.4.59") || ip.equals("127.0.0.1")) {
                        throw new UnknownHostException("Domain co the khong ton tai (DNS hijacking suspected)");
                    }
                    
                    // Thu ket noi that su den domain (kiem tra port 80)
                    try {
                        java.net.Socket socket = new java.net.Socket();
                        socket.connect(new java.net.InetSocketAddress(address, 80), 3000);
                        socket.close();
                    } catch (Exception e) {
                        // Neu khong ket noi duoc, co the domain khong hoat dong
                        String errorMsg = "Khong the ket noi den domain (port 80)";
                        System.out.println("    [CANH BAO] IP: " + ip + " nhung " + errorMsg);
                        logMessage(errorLogger, domain + " | " + errorMsg + " | IP: " + ip);
                    }
                    
                    long endTime = System.currentTimeMillis();
                    long duration = endTime - startTime;

                    // Kiem tra thoi gian ket noi
                    if (duration > TIMEOUT_MS) {
                        String errorMsg = "Thoi gian ket noi qua lon (" + duration + "ms)";
                        System.out.println("    [CANH BAO] " + errorMsg);
                        logMessage(errorLogger, domain + " | " + errorMsg);
                    }
                    
                    // Ghi vao file ket qua
                    writer.write(domain + " | " + ip + " | Thoi gian: " + duration + "ms");
                    writer.newLine();
                    
                    // Hien thi len man hinh
                    System.out.println("    [THANH CONG] IP: " + ip + " (Thoi gian: " + duration + "ms)");
                    success++;

                } catch (UnknownHostException e) {
                    String errorMsg = "Khong tim thay ten mien hoac khong the ket noi";
                    System.out.println("    [LOI] " + errorMsg);
                    
                    // Ghi log loi
                    logMessage(errorLogger, domain + " | " + errorMsg + " | Exception: " + e.getMessage());
                    
                    // Ghi vao file ket qua
                    writer.write(domain + " | FAILED | " + errorMsg);
                    writer.newLine();
                    failed++;

                } catch (Exception e) {
                    String errorMsg = "Loi khong xac dinh";
                    System.out.println("    [LOI] " + errorMsg + ": " + e.getMessage());
                    
                    // Ghi log loi
                    logMessage(errorLogger, domain + " | " + errorMsg + " | Exception: " + e.toString());
                    
                    // Ghi vao file ket qua
                    writer.write(domain + " | ERROR | " + e.getMessage());
                    writer.newLine();
                    failed++;
                }
                
                System.out.println(); // Dong trong de doc de hon
            }

            // Ghi ket thuc vao log
            logMessage(errorLogger, "=== Ket thuc kiem tra luc: " + getCurrentTime() + " ===");
            logMessage(errorLogger, "Tong so: " + count + " | Thanh cong: " + success + " | That bai: " + failed);
            logMessage(errorLogger, ""); // Dong trong

            // Thong ke ket qua
            System.out.println("\n=== KET QUA KIEM TRA ===");
            System.out.println("Tong so ten mien: " + count);
            System.out.println("Thanh cong: " + success);
            System.out.println("That bai: " + failed);
            System.out.println("\nKet qua da duoc luu vao: " + RESULT_FILE);
            System.out.println("Log loi da duoc luu vao: " + ERROR_LOG);
            System.out.println("\nTruong Vu Minh Van 2280603646 G4");

        } catch (FileNotFoundException e) {
            System.err.println("Loi: Khong tim thay file " + DOMAINS_FILE);
            System.err.println("Vui long tao file domains.txt voi danh sach ten mien.");
        } catch (IOException e) {
            System.err.println("Loi khi xu ly file: " + e.getMessage());
        }
    }

    private static void logMessage(BufferedWriter logger, String message) throws IOException {
        String logLine = "[" + getCurrentTime() + "] " + message;
        logger.write(logLine);
        logger.newLine();
        logger.flush();
    }

    private static String getCurrentTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }
}