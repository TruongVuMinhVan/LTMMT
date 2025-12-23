package com.TruongVuMinhVan.bai02.bt05;
import java.io.*;
/**
 *
 * @author Truong Vu Minh Van
 */

public class BAI02_BT05 {
    public static void main(String[] args) {
        String sourceFile = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/bt05/100MB-TESTFILE.ORG.pdf";
        String destNoBuffer = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/bt05/copy_nobuffer.dat";
        String destBuffered = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/bt05/copy_buffered.dat";

        // 1. Doc/ghi KHONG dung vung dem
        long startTime = System.currentTimeMillis();
        try (FileInputStream fis = new FileInputStream(sourceFile);
             FileOutputStream fos = new FileOutputStream(destNoBuffer)) {

            int byteData;
            while ((byteData = fis.read()) != -1) {
                fos.write(byteData);
            }
        } catch (IOException e) {
            System.err.println("Loi khong dung vung dem: " + e.getMessage());
        }
        long timeNoBuffer = System.currentTimeMillis() - startTime;
        System.out.println("Thoi gian KHONG dung vung dem: " + timeNoBuffer + " ms");

        // 2. Doc/ghi CO dung vung dem
        startTime = System.currentTimeMillis();
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(sourceFile));
             BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(destBuffered))) {

            int byteData;
            while ((byteData = bis.read()) != -1) {
                bos.write(byteData);
            }
        } catch (IOException e) {
            System.err.println("Loi dung vung dem: " + e.getMessage());
        }
        long timeBuffered = System.currentTimeMillis() - startTime;
        System.out.println("Thoi gian CO dung vung dem: " + timeBuffered + " ms");

        System.out.println("Truong Vu Minh Van 2280603646 G4");
    }
}