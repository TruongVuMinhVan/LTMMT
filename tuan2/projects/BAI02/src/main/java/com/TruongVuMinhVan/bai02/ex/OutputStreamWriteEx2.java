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
public class OutputStreamWriteEx2 {

    public static void main(String[] args) throws IOException {

        // ByteArrayOutputStream is a subclass of OutputStream.
        OutputStream outputStream = new ByteArrayOutputStream();

        byte[] bytes = new byte[] {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};

        outputStream.write(bytes, 2, 5);

        String s = outputStream.toString();
        System.out.println(s);
        System.out.println("Da ghi vao bo nho tam va in ra man hinh \n");
        System.out.println("Truong Vu Minh Van 2280603646 G4");
        outputStream.close();
    }
}