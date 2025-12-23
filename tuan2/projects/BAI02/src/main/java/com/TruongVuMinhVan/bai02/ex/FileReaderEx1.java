package com.TruongVuMinhVan.bai02.ex;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.MalformedURLException;
/**
 *
 * @author Truong Vu Minh Van
 */

public class FileReaderEx1 {

    public static void main(String[] args) throws MalformedURLException, IOException {
        File file = new File("D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/ex/data.txt");

        FileReader fis = new FileReader(file);

        int charCode;
        while((charCode = fis.read()) != -1) {
            System.out.println((char)charCode + " = " + charCode);
        }
        System.out.println("Da in thanh cong \n");
        System.out.println("Truong Vu Minh Van 2280603646 G4");
        fis.close();
    }
}