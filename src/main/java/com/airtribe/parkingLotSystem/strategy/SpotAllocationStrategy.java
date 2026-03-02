package main.java.com.airtribe.parkingLotSystem.strategy;

import main.java.com.airtribe.parkingLotSystem.enums.SpotType;
import main.java.com.airtribe.parkingLotSystem.entities.ParkingFloor;
import main.java.com.airtribe.parkingLotSystem.entities.ParkingSpot;

import java.util.List;

public interface SpotAllocationStrategy {

    /**
     * Given all floors and the required spot type,
     * find and return the best available ParkingSpot.
     *
     * Returns null if no spot is available.
     */
    ParkingSpot allocate(List<ParkingFloor> floors, SpotType spotType);
}
