package bai10;

import java.awt.Color;

public class Car {
    public int id;
    public String colorName;
    public Color color;
    
    public double x;
    public double startX; // Vị trí làn ban đầu
    public double position;
    public double currentSpeed;
    
    public boolean active;
    public boolean isReady;
    public boolean finished;
    
    public boolean movingLeft, movingRight, isAccelerating, isBraking;

    public Car(int id, String colorName, int startLane) {
        this.id = id;
        this.colorName = colorName;
        this.startX = startLane * 100 + 50; 
        this.x = startX;
        
        reset(); // Gọi reset ngay khi khởi tạo
        
        switch(colorName) {
            case "RED": this.color = Color.RED; break;
            case "YELLOW": this.color = Color.YELLOW; break;
            case "GREEN": this.color = Color.GREEN; break;
            case "BLUE": this.color = Color.BLUE; break;
            case "PURPLE": this.color = new Color(128, 0, 128); break;
            default: this.color = Color.WHITE;
        }
    }
    
    // Hàm Reset quan trọng
    public void reset() {
        this.x = startX; // Về lại làn cũ
        this.position = 0;
        this.currentSpeed = 0;
        this.active = true;
        this.isReady = false;
        this.finished = false;
        
        // Reset phím bấm
        this.movingLeft = false;
        this.movingRight = false;
        this.isAccelerating = false;
        this.isBraking = false;
    }
}