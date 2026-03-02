package main.java.com.airtribe.parkingLotSystem.entities;

import main.java.com.airtribe.parkingLotSystem.enums.SpotStatus;
import main.java.com.airtribe.parkingLotSystem.enums.SpotType;

public class ParkingSpot {

    private final String spotId;
    private final int floor;
    private final SpotType spotType;
    private SpotStatus status;

    public ParkingSpot(String spotId, int floor, SpotType spotType) {
        this.spotId = spotId;
        this.floor = floor;
        this.spotType = spotType;
        this.status = SpotStatus.AVAILABLE;
    }

    public String getSpotId() {
        return spotId;
    }

    public int getFloor() {
        return floor;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public SpotStatus getStatus() {
        return status;
    }

    public boolean isAvailable() {
        return status == SpotStatus.AVAILABLE;
    }

    public void occupy() {
        this.status = SpotStatus.OCCUPIED;
    }

    public void vacate() {
        this.status = SpotStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return "Spot[" + spotId + " | Floor " + floor + " | " + spotType + " | " + status + "]";
    }
}
