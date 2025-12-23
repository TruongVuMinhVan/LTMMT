package com.TruongVuMinhVan.bai02.bt01;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Scanner;
/**
 *
 * @author Truong Vu Minh Van
 */

public class BAI02_BT01 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Nhap duong dan tep nguon
        System.out.print("Nhap duong dan tep nguon(hoac Enter): ");
        String sourcePath = scanner.nextLine();

        // Duong dan tep dich
        String destPath = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/bt01/data.out";

        try (
            FileInputStream fis = new FileInputStream(sourcePath);
            FileOutputStream fos = new FileOutputStream(destPath)
        ) {
            int byteData;
            while ((byteData = fis.read()) != -1) {
                fos.write(byteData);
            }

            System.out.println("Sao chep thanh cong tu " + sourcePath + " sang " + destPath);
            System.out.println("Truong Vu Minh Van 2280603646 G4");
        } catch (IOException e) {
            System.err.println("Loi khi xu ly tep: " + e.getMessage());
        }

        scanner.close();
    }
}