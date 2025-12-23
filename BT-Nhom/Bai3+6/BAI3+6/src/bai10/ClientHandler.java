package bai10;

import java.io.*;
import java.net.*;

public class ClientHandler extends Thread {
    private Socket socket;
    private int carId;
    private GameServer server;
    private PrintWriter out;
    private BufferedReader in;

    public ClientHandler(Socket socket, int carId, GameServer server) {
        this.socket = socket;
        this.carId = carId;
        this.server = server;
    }

    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out.println("CONNECTED " + carId);

            String command;
            while ((command = in.readLine()) != null) {
                server.processCommand(carId, command);
            }
        } catch (IOException e) {
        }
    }
    public void sendUpdate(String update) {
        if(out != null) out.println(update);
    }
}