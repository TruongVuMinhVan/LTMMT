package bai04;

import java.io.*;
import java.net.*;
import java.util.*;

public class Server {
    private static final int PORT = 12345;
    private static List<Flight> flightList = new ArrayList<>();

    public static void main(String[] args) {
        flightList.add(new Flight("VN01", "Hà Nội - TP.HCM", 10)); 
        flightList.add(new Flight("VN02", "Đà Nẵng - Hà Nội", 2)); 
        flightList.add(new Flight("VJ03", "TP.HCM - Phú Quốc", 50));

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server đang chạy tại port " + PORT + "...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client mới đã kết nối: " + clientSocket);
                
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized boolean bookFlight(String flightId, int seatsToBook) {
        for (Flight f : flightList) {
            if (f.getId().equals(flightId)) {
                if (f.getAvailableSeats() >= seatsToBook) {
                    f.setAvailableSeats(f.getAvailableSeats() - seatsToBook);
                    System.out.println("Đã đặt thành công " + seatsToBook + " vé cho chuyến " + flightId);
                    return true; 
                } else {
                    return false; 
                }
            }
        }
        return false; // Không tìm thấy chuyến bay
    }

    public static String getFlightListString() {
        StringBuilder sb = new StringBuilder();
        for (Flight f : flightList) {
            sb.append(f.getId()).append(";")
              .append(f.getDestination()).append(";")
              .append(f.getAvailableSeats()).append("#");
        }
        return sb.toString();
    }

    private static class ClientHandler extends Thread {
        private Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            ) {
                String request;
                while ((request = in.readLine()) != null) {
                    if (request.equals("GET_FLIGHTS")) {
                        out.println(getFlightListString());
                    } else if (request.startsWith("BOOK")) {
                        String[] parts = request.split(";");
                        String flightId = parts[1];
                        int quantity = Integer.parseInt(parts[2]);

                        boolean success = bookFlight(flightId, quantity);
                        if (success) {
                            out.println("SUCCESS;Đặt vé thành công!");
                        } else {
                            out.println("FAIL;Đặt vé thất bại (Hết vé hoặc lỗi hệ thống).");
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Client ngắt kết nối.");
            }
        }
    }
}