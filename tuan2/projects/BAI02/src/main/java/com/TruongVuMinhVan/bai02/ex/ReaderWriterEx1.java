package com.TruongVuMinhVan.bai02.ex;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
/**
 *
 * @author Truong Vu Minh Van
 */

public class ReaderWriterEx1 {
    public static void main(String[] args) {
        try {
            String filename = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/ex/data.txt";
            String s = "Hello file Reader-Writer";
            System.out.println("Du lieu ban dau: " + s);

            // Ghi chuoi s vao tep
            FileWriter fw = new FileWriter(filename);
            fw.write(s);
            fw.close();

            // Doc noi dung tep vao chuoi sb
            FileReader fr = new FileReader(filename);
            StringBuffer sb = new StringBuffer();
            char ca[] = new char[5]; 

            while (fr.ready()) {
                int len = fr.read(ca); // So ky tu doc duoc thuc su
                sb.append(ca, 0, len);
            }

            fr.close();

            // Xuat chuoi sb
            System.out.println("Du lieu doc duoc: " + sb);
            System.out.println("Ghi va doc du lieu thanh cong \n");
            System.out.println("Truong Vu Minh Van 2280603646 G4");
        } catch (IOException e) {
            System.err.println("Error:");
        }
    }
}