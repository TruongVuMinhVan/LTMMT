/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bai01;

/**
 *
 * @author Acer
 */
public class Main {
        public static void main(String[] args) {
        CubbyHole c = new CubbyHole();
        Thread producer = new Thread(new Producer(c, 1));
        Thread consumer = new Thread(new Consumer(c));

        producer.start();
        consumer.start();
    }
}

