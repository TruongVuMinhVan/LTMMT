package bai10;

import java.net.*;
import java.util.*;

public class GameServer {
    public static final int STATE_WAITING = 0;
    public static final int STATE_COUNTDOWN = 1;
    public static final int STATE_RACING = 2;
    public static final int STATE_FINISHED = 3;

    private int gameState = STATE_WAITING;
    private int countdownTimer = 5;
    
    // CẤU HÌNH GAME
    private final int MAX_DISTANCE = 3000;      
    private final double BASE_ACCEL = 0.005;    
    private final double BOOST_ACCEL = 0.015;   
    private final double BRAKE_FORCE = 0.03;    
    
    // Cấu hình Lane Physics
    private final double BASE_LANE_SPEED = 1.5; 
    private final double LANE_STEP = 0.3;       
    private final double LANE_DRAG = 0.02;      
    
    private final int LANE_WIDTH = 100;
    private final int MAX_WIDTH = 500;

    private List<Car> cars = new ArrayList<>();
    private List<Obstacle> obstacles = new ArrayList<>();
    private List<ClientHandler> clients = new ArrayList<>();
    private boolean isRunning = true;
    
    private String winnerMsg = ""; 

    public void startServer() throws Exception {
        ServerSocket serverSocket = new ServerSocket(12345);
        System.out.println("Server started on 12345...");

        // Tạo 5 xe
        String[] colors = {"RED", "YELLOW", "GREEN", "BLUE", "PURPLE"};
        for (int i = 0; i < 5; i++) {
            cars.add(new Car(i, colors[i], i));
        }

        generateObstacles(); 

        new Thread(() -> {
            try {
                while (isRunning) {
                    Socket clientSocket = serverSocket.accept();
                    if (clients.size() < 5 && gameState == STATE_WAITING) {
                        int id = clients.size();
                        ClientHandler handler = new ClientHandler(clientSocket, id, this);
                        clients.add(handler);
                        handler.start();
                        System.out.println("Client " + id + " connected.");
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
        }).start();

        while (isRunning) {
            updateGameLogic();
            broadcastState();
            Thread.sleep(30); 
        }
    }
    
    private void generateObstacles() {
        obstacles.clear();
        Random rand = new Random();
        for (int i = 0; i < 80; i++) { 
            int lane = rand.nextInt(5);
            int pos = rand.nextInt(MAX_DISTANCE - 200) + 100; 
            int type = rand.nextInt(3); 
            
            double obsX;
            if (type == 1) { // Đá tảng có thể nằm trên vạch kẻ
                obsX = (lane + 1) * 100; 
                if(rand.nextBoolean()) obsX = lane * 100 + 50;
            } else {
                obsX = lane * 100 + 50;
            }
            obstacles.add(new Obstacle(obsX, pos, type));
        }
    }

    private void startCountdownThread() {
        new Thread(() -> {
            try {
                gameState = STATE_COUNTDOWN;
                countdownTimer = 5; 
                while (countdownTimer > 0) {
                    Thread.sleep(1000);
                    countdownTimer--;
                }
                gameState = STATE_RACING;
            } catch (InterruptedException e) {}
        }).start();
    }
    
    private void checkStartCondition() {
        if (clients.size() < 2) return; 
        boolean allReady = true;
        for (int i = 0; i < clients.size(); i++) {
            if (!cars.get(i).isReady) allReady = false;
        }
        if (allReady) startCountdownThread();
    }

    public void updateGameLogic() {
        if (gameState == STATE_WAITING) checkStartCondition();
        
        else if (gameState == STATE_RACING) {
            int activeCount = 0;
            boolean someoneFinished = false;
            
            for (int i = 0; i < clients.size(); i++) {
                Car car = cars.get(i);
                
                if (car.active) activeCount++;
                if (car.finished) {
                    someoneFinished = true;
                    if(winnerMsg.isEmpty()) winnerMsg = "XE SỐ " + (car.id + 1) + " CHIẾN THẮNG!";
                }

                if (car.active && !car.finished) {
                    // 1. TỐC ĐỘ THEO LÀN
                    int currentLane = (int) (car.x / LANE_WIDTH);
                    if (currentLane < 0) currentLane = 0;
                    if (currentLane > 4) currentLane = 4;
                    double laneLimit = BASE_LANE_SPEED + (currentLane * LANE_STEP);

                    // 2. VẬT LÝ DI CHUYỂN
                    if (car.isBraking) {
                        car.currentSpeed -= BRAKE_FORCE;
                        if (car.currentSpeed < 0) car.currentSpeed = 0;
                    } else {
                        if (car.currentSpeed > laneLimit) {
                             car.currentSpeed -= LANE_DRAG; // Quá tốc độ làn -> Bị ghìm lại
                        } else {
                            if (car.isAccelerating) {
                                if (car.currentSpeed < laneLimit * 1.2) car.currentSpeed += BOOST_ACCEL;
                            } else {
                                if (car.currentSpeed < laneLimit) car.currentSpeed += BASE_ACCEL;
                            }
                        }
                    }

                    car.position += car.currentSpeed;

                    if (car.position >= MAX_DISTANCE) {
                        car.position = MAX_DISTANCE;
                        car.finished = true;
                    }

                    double moveSpeed = 6.0; 
                    if (car.movingLeft && car.x > 25) car.x -= moveSpeed;
                    if (car.movingRight && car.x < MAX_WIDTH - 25) car.x += moveSpeed;

                    checkObstacleCollision(car);
                    checkCarCollision(car);
                }
            }
            
            // --- KẾT THÚC GAME ---
            if (someoneFinished || (activeCount == 0) || (activeCount == 1 && clients.size() > 1)) {
                if (activeCount == 0 && winnerMsg.isEmpty()) {
                    winnerMsg = "KHÔNG CÓ AI CHIẾN THẮNG!";
                } else if (activeCount == 1 && clients.size() > 1 && winnerMsg.isEmpty()) {
                    for(Car c : cars) {
                        if(c.active) winnerMsg = "XE SỐ " + (c.id + 1) + " THẮNG (SỐNG SÓT)!";
                    }
                }
                gameState = STATE_FINISHED;
                // Không gọi hàm Reset nữa
            }
        }
    }
    
    private void checkObstacleCollision(Car car) {
        for (Obstacle obs : obstacles) {
            double width = (obs.type == 1) ? 30 : 50; 
            if (Math.abs(car.x - obs.x) < (width/2 + 20) && Math.abs(car.position - obs.position) < 2.0) {
                car.active = false; 
                car.currentSpeed = 0;
            }
        }
    }
    
    // --- XE SAU TÔNG XE TRƯỚC -> XE SAU CHẾT ---
    private void checkCarCollision(Car car1) {
        for (Car car2 : cars) {
            if (car1.id == car2.id) continue; 
            if (!car2.active) continue;

            if (Math.abs(car1.x - car2.x) < 40 && Math.abs(car1.position - car2.position) < 4.0) {
                if (car1.position < car2.position) {
                    car1.active = false; // Xe 1 ở sau -> Xe 1 chết
                    car1.currentSpeed = 0;
                } else {
                    car2.active = false; // Xe 2 ở sau -> Xe 2 chết
                    car2.currentSpeed = 0;
                }
            }
        }
    }

    public void processCommand(int carId, String command) {
        if (carId >= cars.size()) return;
        Car car = cars.get(carId);

        if (command.equals("READY") && gameState == STATE_WAITING) {
            car.isReady = !car.isReady;
        }
        else if (gameState == STATE_RACING && car.active) {
            if (command.equals("PRESS_LEFT")) car.movingLeft = true;
            if (command.equals("RELEASE_LEFT")) car.movingLeft = false;
            if (command.equals("PRESS_RIGHT")) car.movingRight = true;
            if (command.equals("RELEASE_RIGHT")) car.movingRight = false;
            if (command.equals("PRESS_UP")) car.isAccelerating = true;
            if (command.equals("RELEASE_UP")) car.isAccelerating = false;
            if (command.equals("PRESS_DOWN")) car.isBraking = true;
            if (command.equals("RELEASE_DOWN")) car.isBraking = false;
        }
    }

    public void broadcastState() {
        StringBuilder sb = new StringBuilder();
        sb.append("STATUS ").append(gameState).append(" ").append(countdownTimer).append(";");
        sb.append("META ").append(MAX_DISTANCE).append(";");
        
        if (!winnerMsg.isEmpty()) {
            sb.append("WINNER ").append(winnerMsg).append(";");
        }

        for (Car c : cars) {
            sb.append("CAR ").append(c.id).append(" ")
              .append(c.colorName).append(" ")
              .append(String.format(Locale.US, "%.1f", c.x)).append(" ")
              .append(String.format(Locale.US, "%.1f", c.position)).append(" ")
              .append(c.active ? "1" : "0").append(" ")
              .append(c.isReady ? "1" : "0").append(" ")
              .append(String.format(Locale.US, "%.2f", c.currentSpeed)).append(" ")
              .append(c.finished ? "1" : "0").append(";");
        }
        
        for (Obstacle o : obstacles) {
             sb.append("OBS ").append(o.type).append(" ")
               .append(String.format(Locale.US, "%.1f", o.x)).append(" ")
               .append(o.position).append(";");
        }
        
        for (ClientHandler ch : clients) ch.sendUpdate(sb.toString());
    }
    
    public static void main(String[] args) throws Exception {
        new GameServer().startServer();
    }
}