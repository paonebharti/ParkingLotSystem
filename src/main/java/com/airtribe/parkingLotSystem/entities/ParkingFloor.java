package main.java.com.airtribe.parkingLotSystem.entities;

import main.java.com.airtribe.parkingLotSystem.enums.SpotType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class ParkingFloor {

    private final int floorNumber;
    private final Map<String, ParkingSpot> spots;
    private final ReentrantLock lock;

    public ParkingFloor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.spots = new LinkedHashMap<>();
        this.lock = new ReentrantLock();
    }

    public void addSpot(ParkingSpot spot) {
        spots.put(spot.getSpotId(), spot);
    }

    /**
     * Thread-safe: finds and occupies the first available spot of given type.
     * Returns the spot, or null if none available.
     */
    public ParkingSpot assignSpot(SpotType spotType) {
        lock.lock();
        try {
            for (ParkingSpot spot : spots.values()) {
                if (spot.getSpotType() == spotType && spot.isAvailable()) {
                    spot.occupy();
                    return spot;
                }
            }
            return null;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Thread-safe: releases a spot back to available.
     */
    public void releaseSpot(String spotId) {
        lock.lock();
        try {
            ParkingSpot spot = spots.get(spotId);
            if (spot != null) {
                spot.vacate();
            }
        } finally {
            lock.unlock();
        }
    }

    public int getAvailableCount(SpotType spotType) {
        int count = 0;
        for (ParkingSpot spot : spots.values()) {
            if (spot.getSpotType() == spotType && spot.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public List<ParkingSpot> getAllSpots() {
        return new ArrayList<>(spots.values());
    }

    public int getFloorNumber() {
        return floorNumber;
    }
}
