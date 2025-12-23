package com.TruongVuMinhVan.bai02.ex;

import java.io.ByteArrayOutputStream;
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
public class FileOutputInputStreamEx1 {
    public static void main(String [] args) throws IOException{
        FileInputStream in = null;
        FileOutputStream out = null;
        try{
            in = new FileInputStream("D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/ex/inp.txt");
            out = new FileOutputStream("D:/STUDY/LTMMT/tuan2/projects/BAI02/src/main/java/com/TruongVuMinhVan/bai02/ex/out.txt");
            int c;
            while((c=in.read())!=-1)
                out.write(c);
        }finally{
            if(in != null)
                in.close();
            if((out != null))
                out.close();
        }
        System.out.println("Sao chep thanh cong \n");
        System.out.println("Truong Vu Minh Van 2280603646 G4");
    }
}