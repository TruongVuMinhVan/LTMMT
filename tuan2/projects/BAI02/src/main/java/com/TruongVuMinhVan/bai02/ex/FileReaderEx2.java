package com.TruongVuMinhVan.bai02.ex;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.Reader;
import java.io.IOException;
import java.net.MalformedURLException;
/**
 *
 * @author Truong Vu Minh Van
 */

public class FileReaderEx2 {

    public static void main(String[] args) throws MalformedURLException, IOException {
        File file = new File("D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/ex/data.txt");

        Reader reader = new FileReader(file);
        BufferedReader br = new BufferedReader(reader);

        String line;
        while((line = br.readLine()) != null) {
            System.out.println(line);
        }

        br.close();

        System.out.println("Da in thanh cong \n");
        System.out.println("Truong Vu Minh Van 2280603646 G4");
    }
}