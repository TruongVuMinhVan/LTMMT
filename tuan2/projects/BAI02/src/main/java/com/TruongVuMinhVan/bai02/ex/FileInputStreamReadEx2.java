package com.TruongVuMinhVan.bai02.ex;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.MalformedURLException;
/**
 *
 * @author Truong Vu Minh Van
 */
public class FileInputStreamReadEx2 {
    public static void main(String[] args) throws MalformedURLException, IOException {
        String path = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/ex/data.txt";
        File file = new File(path);
        FileInputStream fis = new FileInputStream(file);

        // Create a temporary byte array.
        byte[] tempByteArray = new byte[2];

        int byteCount = -1;

        int nth = 0;
        while ((byteCount = fis.read(tempByteArray)) != -1) {
            nth++;
            System.out.println("---- Read th: " + nth + " ----");
            System.out.println(">> Number of bytes read: " + byteCount + "\n");

            for(int i = 0; i < byteCount; i++) {
                // bytes are in range [-128,127]
                // Convert byte to unsigned byte. [0, 255]
                int code = tempByteArray[i] & 0xff;

                System.out.println(tempByteArray[i] + " => " + code + " => " + (char)code);
            }
        }

        fis.close();
        System.out.println("Truong Vu Minh Van 2280603646 G4");
    }
}