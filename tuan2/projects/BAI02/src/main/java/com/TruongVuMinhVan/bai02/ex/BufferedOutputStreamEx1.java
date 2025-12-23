package com.TruongVuMinhVan.bai02.ex;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
/**
 *
 * @author Truong Vu Minh Van
 */

public class BufferedOutputStreamEx1 {
    public static void main(String[] args) throws IOException {
        String fileName = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/ex/data.txt";
        long n = 50000;

        try {
            // Ghi voi stream co vung dem
            long t = System.currentTimeMillis();
            FileOutputStream fo = new FileOutputStream(fileName);
            BufferedOutputStream bo = new BufferedOutputStream(fo);
            for (int i = 0; i < n; i++)
                bo.write(i);
            bo.close();
            t = System.currentTimeMillis() - t;
            System.out.println("Ghi co vung dem: " + t + " ms");

            // Ghi KHONG co stream vung dem
            t = System.currentTimeMillis();
            fo = new FileOutputStream(fileName);
            for (int i = 0; i < n; i++)
                fo.write(i);
            fo.close();
            t = System.currentTimeMillis() - t;
            System.out.println("Ghi KHONG co vung dem: " + t + " ms");

            System.out.println("Truong Vu Minh Van 2280603646 G4");
        } catch (IOException e) {
            System.err.println("Error:");
        }
    }
}