package com.TruongVuMinhVan.bai02.ex;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
/**
 *
 * @author Truong Vu Minh Van
 */
public class OutputStreamWriteEx1{
    // Windows path
    private static final String file_path = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/ex/data.txt";

    public static void main(String[] args) throws IOException {
        byte b[] = new byte[20];
        File file = new File(file_path);
        // FileOutputStream
        OutputStream os = new FileOutputStream(file);
        // Ghi cac byte rieng le
        os.write(73);
        os.write((int)'T');
        // Ghi mang byte
        String s = "HUTECH";
        char c[] = s.toCharArray();
        for(int i = 0; i < c.length; i++) {
            b[i] = (byte)c[i];
        }
        os.write(b);
        System.out.println("Da ghi vao file thanh cong \n");
        System.out.println("Truong Vu Minh Van 2280603646 G4");
        // Close
        os.close();
    }
}