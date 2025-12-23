package bai04;

import java.io.Serializable;

public class Flight implements Serializable {
    private String id;
    private String destination;
    private int availableSeats;

    public Flight(String id, String destination, int availableSeats) {
        this.id = id;
        this.destination = destination;
        this.availableSeats = availableSeats;
    }

    public String getId() { return id; }
    public String getDestination() { return destination; }
    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int seats) { this.availableSeats = seats; }

    @Override
    public String toString() {
        return id + " - " + destination + " (" + availableSeats + " chỗ)";
    }
}