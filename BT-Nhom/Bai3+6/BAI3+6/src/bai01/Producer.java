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
public class Producer implements Runnable{
    private CubbyHole cubby;
    private int id;
    private Random rand = new Random();

    public Producer(CubbyHole c, int id) {
        this.cubby = c;
        this.id = id;
    }

    public void run() {
        try {
            for (int i = 1; i <= 10; i++) {
                Thread.sleep(rand.nextInt(500) + 300);
                cubby.put(id * 100 + i);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

