package com.TruongVuMinhVan.bai02.ex;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.MalformedURLException;

/**
 *
 * @author Truong Vu Minh Van
 */
public class FileInputStreamReadEx1 {
    public static void main(String[] args) throws MalformedURLException, IOException {
        String path = "D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/ex/data.txt";
        File file = new File(path);
        FileInputStream fis = new FileInputStream(file);
        int code;
        while((code = fis.read()) != -1) {
            char ch = (char) code;
            System.out.println(code + " " + ch);
        }
        fis.close();
        System.out.println("Truong Vu Minh Van 2280603646 G4");
    }
}