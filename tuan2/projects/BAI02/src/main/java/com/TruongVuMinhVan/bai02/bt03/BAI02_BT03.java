package com.TruongVuMinhVan.bai02.bt03;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;
/**
 *
 * @author Truong Vu Minh Van
 */

public class BAI02_BT03 {

    public static void main(String[] args) {

        String filePath = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/bt03/orders.dat";

        // 1. Ghi dữ liệu vào orders.dat
        try (FileWriter fw = new FileWriter(filePath)) {
            fw.write("2024-09-01 True Pencil 95 1.99 189.05\n");
            fw.write("2024-09-22 Book 50 19.99 999.50\n");
            fw.write("2024-10-09 True Pencil 36 4.99 179.64\n");
            fw.write("2024-11-20 True Pen 27 19.99 539.73\n");
            fw.write("2024-12-10 Pencil 56 2.99 167.44\n");
            System.out.println("Ghi du lieu vao orders.dat thanh cong.");
        } catch (IOException e) {
            System.err.println("Loi ghi tep: " + e.getMessage());
            return;
        }

        // 2. Đọc dữ liệu KHÔNG dùng BufferedReader
        double tongTienPencil = 0.0;

        try (FileReader fr = new FileReader(filePath)) {

            StringBuilder sb = new StringBuilder();
            int ch;

            // Tự đọc từng ký tự
            while ((ch = fr.read()) != -1) {
                sb.append((char) ch);
            }

            // Tách dòng theo \n
            String[] lines = sb.toString().split("\n");

            for (String line : lines) {
                String[] parts = line.split(" ");
                if (parts.length >= 6) {
                    String sanPham = parts[2];
                    double tongTien = Double.parseDouble(parts[5]);

                    if (sanPham.equalsIgnoreCase("Pencil")) {
                        tongTienPencil += tongTien;
                    }
                }
            }

            System.out.printf("Tong tien cac don hang Pencil (su dung luong ky tu): %.2f\n",
                    tongTienPencil);
            System.out.println("Truong Vu Minh Van 2280603646 G4");

        } catch (IOException e) {
            System.err.println("Loi doc tep: " + e.getMessage());
        }
    }
}
