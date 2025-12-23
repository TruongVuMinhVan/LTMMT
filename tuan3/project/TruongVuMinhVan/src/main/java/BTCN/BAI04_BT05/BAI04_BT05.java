/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package BTCN.BAI04_BT05;

import java.io.*;
import java.net.InetAddress;
import java.net.URL;
import java.net.URLConnection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author Truong Vu Minh Van 2280603646 22DTHG4
 */
public class BAI04_BT05 {
    private static final String BASE_PATH = "D:/STUDY/LTMMT/tuan3/project/TruongVuMinhVan/src/main/java/BTCN/BAI04_BT05/";
    private static final String SEED_URLS_FILE = BASE_PATH + "seed_urls.txt";
    private static final String URL_IP_LOG = BASE_PATH + "url_ip_log.txt";
    private static final String CRAWLER_LOG = BASE_PATH + "crawler.log";
    private static final String ALL_SITES_DIR = BASE_PATH + "AllSites/";
    
    private static final int MAX_DEPTH = 2; // Do sau crawl toi da
    private static final int MAX_URLS = 50; // Gioi han so URL thu thap
    private static final int TIMEOUT = 10000; // Timeout 10 giay
    
    private static Set<String> visitedUrls = new HashSet<>();
    private static int urlCount = 0;
    
    private static BufferedWriter urlIpLogger;
    private static BufferedWriter crawlerLogger;

    public static void main(String[] args) {
        System.out.println("=== WEB CRAWLER CO BAN ===");
        System.out.println("Do sau toi da: " + MAX_DEPTH);
        System.out.println("So luong URL toi da: " + MAX_URLS);
        System.out.println();

        // Tao thu muc AllSites neu chua ton tai
        File allSitesDir = new File(ALL_SITES_DIR);
        if (!allSitesDir.exists()) {
            allSitesDir.mkdirs();
            System.out.println("Da tao thu muc: " + ALL_SITES_DIR);
        }

        try (
            BufferedReader reader = new BufferedReader(new FileReader(SEED_URLS_FILE))
        ) {
            urlIpLogger = new BufferedWriter(new FileWriter(URL_IP_LOG));
            crawlerLogger = new BufferedWriter(new FileWriter(CRAWLER_LOG));

            // Ghi header vao cac file log
            logCrawler("=== BAT DAU CRAWL LUC: " + getCurrentTime() + " ===");
            logCrawler("Do sau: " + MAX_DEPTH + " | Gioi han URL: " + MAX_URLS);
            logCrawler("");

            urlIpLogger.write("=== BANG GHI DIA CHI IP CUA CAC URL ===");
            urlIpLogger.newLine();
            urlIpLogger.write("Thoi gian: " + getCurrentTime());
            urlIpLogger.newLine();
            urlIpLogger.write("=".repeat(100));
            urlIpLogger.newLine();
            urlIpLogger.newLine();

            // Doc cac URL goc
            List<String> seedUrls = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    seedUrls.add(line);
                }
            }

            System.out.println("Da doc " + seedUrls.size() + " URL goc\n");
            logCrawler("So luong URL goc: " + seedUrls.size());
            logCrawler("");

            // Bat dau crawl tu cac URL goc
            for (String seedUrl : seedUrls) {
                if (urlCount >= MAX_URLS) {
                    System.out.println("Da dat gioi han " + MAX_URLS + " URL. Dung lai.");
                    logCrawler("Da dat gioi han " + MAX_URLS + " URL. Ket thuc crawl.");
                    break;
                }
                crawl(seedUrl, 0);
            }

            // Ghi thong ke cuoi cung
            logCrawler("");
            logCrawler("=== THONG KE CUOI CUNG ===");
            logCrawler("Tong so URL da thu thap: " + urlCount);
            logCrawler("Tong so URL doc nhat: " + visitedUrls.size());
            logCrawler("=== KET THUC CRAWL LUC: " + getCurrentTime() + " ===");

            urlIpLogger.write("=".repeat(100));
            urlIpLogger.newLine();
            urlIpLogger.write("TONG SO URL: " + urlCount);
            urlIpLogger.newLine();

            System.out.println("\n=== HOAN THANH ===");
            System.out.println("Tong so URL da thu thap: " + urlCount);
            System.out.println("Tong so URL doc nhat: " + visitedUrls.size());
            System.out.println("Noi dung cac trang da luu vao: " + ALL_SITES_DIR);
            System.out.println("Dia chi IP da luu vao: " + URL_IP_LOG);
            System.out.println("Chi tiet crawl da luu vao: " + CRAWLER_LOG);
            System.out.println("\nTruong Vu Minh Van 2280603646 G4");

        } catch (FileNotFoundException e) {
            System.err.println("Loi: Khong tim thay file " + SEED_URLS_FILE);
            System.err.println("Vui long tao file seed_urls.txt voi danh sach URL goc.");
        } catch (IOException e) {
            System.err.println("Loi khi xu ly file: " + e.getMessage());
        } finally {
            // Dong cac writer
            try {
                if (urlIpLogger != null) urlIpLogger.close();
                if (crawlerLogger != null) crawlerLogger.close();
            } catch (IOException e) {
                System.err.println("Loi khi dong file: " + e.getMessage());
            }
        }
    }

    /**
     * Ham crawl de quy
     */
    private static void crawl(String urlString, int depth) {
        // Kiem tra cac dieu kien dung
        if (depth > MAX_DEPTH || urlCount >= MAX_URLS || visitedUrls.contains(urlString)) {
            return;
        }

        // Danh dau URL da tham
        visitedUrls.add(urlString);
        urlCount++;

        String indent = "  ".repeat(depth);
        
        // Rut gon URL de hien thi
        String displayUrl = urlString.length() > 60 ? urlString.substring(0, 57) + "..." : urlString;
        System.out.print(indent + "(" + urlCount + ") [D" + depth + "] " + displayUrl);
        
        long startTime = System.currentTimeMillis();

        try {
            logCrawler(indent + "(" + urlCount + ") [Do sau " + depth + "] " + urlString);

            URL url = new URL(urlString);
            String host = url.getHost();

            // Lay dia chi IP
            String ipAddress = "N/A";
            try {
                InetAddress address = InetAddress.getByName(host);
                ipAddress = address.getHostAddress();
            } catch (Exception e) {
                // Khong hien thi loi IP ra console
            }

            // Ghi URL va IP vao log
            urlIpLogger.write(urlCount + ". " + urlString + " | IP: " + ipAddress);
            urlIpLogger.newLine();
            urlIpLogger.flush();

            // Ket noi va lay noi dung
            URLConnection connection = url.openConnection();
            connection.setConnectTimeout(TIMEOUT);
            connection.setReadTimeout(TIMEOUT);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");

            StringBuilder content = new StringBuilder();
            try (BufferedReader htmlReader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()))) {
                String line;
                while ((line = htmlReader.readLine()) != null) {
                    content.append(line).append("\n");
                }
            }

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            // Hien thi ket qua tren 1 dong
            System.out.println(" => OK | " + formatSize(content.length()) + " | " + duration + "ms | IP: " + ipAddress);

            logCrawler(indent + "  -> IP: " + ipAddress + " | Kich thuoc: " + content.length() + " | Thoi gian: " + duration + "ms");

            // Luu noi dung HTML vao file
            String fileName = sanitizeFileName(urlString) + "_depth" + depth + ".html";
            File htmlFile = new File(ALL_SITES_DIR + fileName);
            try (BufferedWriter htmlWriter = new BufferedWriter(new FileWriter(htmlFile))) {
                htmlWriter.write("<!-- URL: " + urlString + " -->\n");
                htmlWriter.write("<!-- Depth: " + depth + " -->\n");
                htmlWriter.write("<!-- IP: " + ipAddress + " -->\n");
                htmlWriter.write("<!-- Time: " + getCurrentTime() + " -->\n");
                htmlWriter.write("<!-- Duration: " + duration + "ms -->\n\n");
                htmlWriter.write(content.toString());
            }

            // Tim cac lien ket trong trang
            if (depth < MAX_DEPTH && urlCount < MAX_URLS) {
                List<String> links = extractLinks(content.toString(), urlString);
                
                if (links.size() > 0) {
                    System.out.println(indent + "  => Tim thay " + links.size() + " lien ket, crawl " + Math.min(links.size(), 5) + " lien ket dau");
                }
                
                logCrawler(indent + "  -> Tim thay " + links.size() + " lien ket");

                // Luu danh sach lien ket vao file rieng
                File linksFile = new File(ALL_SITES_DIR + sanitizeFileName(urlString) + "_links.txt");
                try (BufferedWriter linksWriter = new BufferedWriter(new FileWriter(linksFile))) {
                    linksWriter.write("Lien ket tu: " + urlString);
                    linksWriter.newLine();
                    linksWriter.write("Do sau: " + depth);
                    linksWriter.newLine();
                    linksWriter.write("Thoi gian: " + getCurrentTime());
                    linksWriter.newLine();
                    linksWriter.write("=".repeat(80));
                    linksWriter.newLine();
                    for (int i = 0; i < links.size(); i++) {
                        linksWriter.write((i + 1) + ". " + links.get(i));
                        linksWriter.newLine();
                    }
                }

                // Crawl cac lien ket tim duoc (gioi han 5 lien ket dau tien)
                int linkLimit = Math.min(links.size(), 5);
                for (int i = 0; i < linkLimit && urlCount < MAX_URLS; i++) {
                    crawl(links.get(i), depth + 1);
                }
            }

        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            // Rut gon thong bao loi
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 40) {
                errorMsg = errorMsg.substring(0, 37) + "...";
            }
            System.out.println(" => LOI: " + errorMsg + " | " + duration + "ms");
            
            try {
                logCrawler(indent + "  -> LOI: " + e.getMessage() + " | Thoi gian: " + duration + "ms");
            } catch (IOException logError) {
                System.err.println("Loi khi ghi log: " + logError.getMessage());
            }
        }
    }
    
    /**
     * Dinh dang kich thuoc file
     */
    private static String formatSize(int bytes) {
        if (bytes < 1024) return bytes + "B";
        if (bytes < 1024 * 1024) return String.format("%.1fKB", bytes / 1024.0);
        return String.format("%.1fMB", bytes / (1024.0 * 1024.0));
    }

    /**
     * Trich xuat cac lien ket tu noi dung HTML
     */
    private static List<String> extractLinks(String html, String baseUrl) {
        List<String> links = new ArrayList<>();
        Pattern pattern = Pattern.compile("<a\\s+(?:[^>]*?\\s+)?href=([\"'])(.*?)\\1", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(html);

        while (matcher.find()) {
            String link = matcher.group(2);
            
            // Xu ly URL tuong doi
            try {
                URL base = new URL(baseUrl);
                URL absolute = new URL(base, link);
                String absoluteUrl = absolute.toString();
                
                // Chi lay cac URL http/https va chua duoc tham
                if ((absoluteUrl.startsWith("http://") || absoluteUrl.startsWith("https://"))
                        && !visitedUrls.contains(absoluteUrl)) {
                    links.add(absoluteUrl);
                }
            } catch (Exception e) {
                // Bo qua URL khong hop le
            }
        }

        return links;
    }

    /**
     * Lam sach ten file
     */
    private static String sanitizeFileName(String url) {
        String cleaned = url.replaceAll("https?://", "")
                            .replaceAll("[^a-zA-Z0-9.-]", "_");
        if (cleaned.length() > 100) {
            cleaned = cleaned.substring(0, 100);
        }
        return cleaned;
    }

    /**
     * Ghi log crawl
     */
    private static void logCrawler(String message) throws IOException {
        crawlerLogger.write("[" + getCurrentTime() + "] " + message);
        crawlerLogger.newLine();
        crawlerLogger.flush();
    }

    /**
     * Lay thoi gian hien tai
     */
    private static String getCurrentTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }
}