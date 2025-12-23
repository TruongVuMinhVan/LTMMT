package com.TruongVuMinhVan.bai02.ex;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
/**
 *
 * @author Truong Vu Minh Van
 */

public class DataInputOutputStreamEx1 {
    public static void main(String args[]) throws IOException {
        // Ghi file co dinh dang
        try (DataOutputStream dout = new DataOutputStream(new FileOutputStream("file.dat"))) {
            dout.writeDouble(1.1);
            dout.writeInt(55);
            dout.writeBoolean(true);
            dout.writeChar('A');
        } catch (FileNotFoundException ex) {
            System.out.println("Khong the mo file ghi!");
            return;
        }

        // Doc file co dinh dang
        try (DataInputStream din = new DataInputStream(new FileInputStream("file.dat"))) {
            double a = din.readDouble();
            int b = din.readInt();
            boolean c = din.readBoolean();
            char d = din.readChar();
            System.out.println("Values: " + a + " " + b + " " + c + " " + d);
            System.out.println("Ghi du lieu thanh cong \n");
            System.out.println("Truong Vu Minh Van 2280603646 G4");
        } catch (FileNotFoundException e) {
            System.out.println("Khong the mo file doc!");
        }
    }
}