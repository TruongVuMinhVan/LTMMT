package com.TruongVuMinhVan.bai02.bt04;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
/**
 *
 * @author Truong Vu Minh Van
 */

public class BAI02_BT04 {
    public static void main(String[] args) {
        String filePath = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/bt04/orders.dat";

        // 1. Ghi du lieu vao file bang luong byte
        String[] data = {
            "2024-09-01 True Pencil 95 1.99 189.05",
            "2024-09-22 Book 50 19.99 999.50",
            "2024-10-09 True Pencil 36 4.99 179.64",
            "2024-11-20 True Pen 27 19.99 539.73",
            "2024-12-10 Pencil 56 2.99 167.44"
        };

        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            for (String line : data) {
                fos.write((line + "\n").getBytes());
            }
            System.out.println("Ghi du lieu vao orders.dat thanh cong.");
        } catch (IOException e) {
            System.err.println("Loi ghi tep: " + e.getMessage());
            return;
        }

        // 2. Doc du lieu va tinh tong tien cac don hang "Pencil"
        double tongTienPencil = 0.0;
        StringBuilder content = new StringBuilder();

        try (FileInputStream fis = new FileInputStream(filePath)) {
            int ch;
            while ((ch = fis.read()) != -1) {
                content.append((char) ch);
            }

            String[] lines = content.toString().split("\n");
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

            System.out.printf("Tong tien cac don hang Pencil (su dung luong byte): %.2f\n", tongTienPencil);
            System.out.println("Truong Vu Minh Van 2280603646 G4");
        } catch (IOException e) {
            System.err.println("Loi doc tep: " + e.getMessage());
        }
    }
}