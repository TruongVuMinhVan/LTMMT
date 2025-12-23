package bai10;

public class Obstacle {
    public double x;        // Toạ độ ngang (thay vì lane)
    public double position; // Vị trí dọc
    public int type;        // 0: Rào chắn, 1: Đá tảng, 2: Dầu

    public Obstacle(double x, double position, int type) {
        this.x = x;
        this.position = position;
        this.type = type;
    }
}