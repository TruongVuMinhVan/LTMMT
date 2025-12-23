/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bai01;

/**
 *
 * @author Acer
 */
public class CubbyHole {
   private int item;
    private boolean available = false;

    public synchronized void put(int value) throws InterruptedException {
        while (available) { 
            System.out.println(">> Producer dang CHO... (Kho dang day)");
            wait();
        }

        item = value;
        available = true;
        System.out.println("Producer tao hang: " + value);

        notifyAll();
    }

    public synchronized int get() throws InterruptedException {
        while (!available) { 
            System.out.println(">> Consumer dang CHO... (Kho dang trong)");
            wait();
        }

        available = false;
        System.out.println("Consumer nhan hang: " + item);

        notifyAll();
        return item;
    }
}

