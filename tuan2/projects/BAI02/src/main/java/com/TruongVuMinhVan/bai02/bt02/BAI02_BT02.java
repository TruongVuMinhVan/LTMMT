package com.TruongVuMinhVan.bai02.bt02;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;
/**
 *
 * @author Truong Vu Minh Van
 */

public class BAI02_BT02 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Nhap duong dan tep nguon tu nguoi dung
        System.out.print("Nhap duong dan tep nguon: ");
        String sourcePath = scanner.nextLine();

        // Duong dan tep dich
        String destPath = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/bt02/data.out";

        try (
            FileReader fr = new FileReader(sourcePath);
            FileWriter fw = new FileWriter(destPath)
        ) {
            int charData;
            while ((charData = fr.read()) != -1) {
                fw.write(charData);
            }

            System.out.println("Sao chep thanh cong tu " + sourcePath + " sang " + destPath);
            System.out.println("Truong Vu Minh Van 2280603646 G4");
        } catch (IOException e) {
            System.err.println("Loi khi xu ly tep: " + e.getMessage());
        }

        scanner.close();
    }
}