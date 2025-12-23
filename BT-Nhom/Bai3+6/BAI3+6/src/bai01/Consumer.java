/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bai01;
import java.util.Random;
/**
 *
 * @author Acer
 */
public class Consumer implements Runnable {
    private CubbyHole cubby;
    private Random rand = new Random();

    public Consumer(CubbyHole c) {
        this.cubby = c;
    }

    public void run() {
        try {
            for (int i = 1; i <= 10; i++) {
                Thread.sleep(rand.nextInt(600) + 300);
                cubby.get();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

