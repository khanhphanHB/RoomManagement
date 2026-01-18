/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package sample.dto;

/**
 *
 * @author ASUS
 */
public class Room {

    private String roomID;
    private String roomName;
    private String type;
    private double dailyRate;
    private int capacity;
    private String furniture;

    public Room() {
    }

    public Room(String roomID, String roomName, String type, double dailyRate, int capacity, String furniture) {
        this.roomID = roomID;
        this.roomName = roomName;
        this.type = type;
        this.dailyRate = dailyRate;
        this.capacity = capacity;
        this.furniture = furniture;
    }

    public String getRoomID() {
        return roomID;
    }

    public void setRoomID(String roomID) {
        this.roomID = roomID;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getFurniture() {
        return furniture;
    }

    public void setFurniture(String furniture) {
        this.furniture = furniture;
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-18s | %-10s | %-7.1f | %-8d | %-40s",
                roomID, roomName, type, dailyRate, capacity, furniture);
    }

}
