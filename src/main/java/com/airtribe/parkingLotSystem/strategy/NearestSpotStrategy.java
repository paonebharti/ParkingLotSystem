package main.java.com.airtribe.parkingLotSystem.strategy;

import main.java.com.airtribe.parkingLotSystem.enums.SpotType;
import main.java.com.airtribe.parkingLotSystem.entities.ParkingFloor;
import main.java.com.airtribe.parkingLotSystem.entities.ParkingSpot;

import java.util.List;

/**
 * Nearest Spot Strategy
 *
 * Algorithm:
 *   1. Iterate floors from bottom (Floor 1) to top.
 *   2. On each floor, ask the floor to assign the first
 *      available spot of the required type.
 *   3. Return the spot as soon as one is found.
 *   4. If no floor has a matching spot → return null.
 *
 * Why floor-by-floor (bottom to top)?
 *   - Lower floors are closer to the entrance/exit.
 *   - Drivers prefer shorter walks and easier exit routes.
 *   - This mirrors real-world parking lot behaviour.
 *
 * Thread Safety:
 *   - The actual spot.occupy() call happens inside ParkingFloor
 *     under a ReentrantLock, so two threads can't grab the same spot.
 */
public class NearestSpotStrategy implements SpotAllocationStrategy {

    @Override
    public ParkingSpot allocate(List<ParkingFloor> floors, SpotType spotType) {
        for (ParkingFloor floor : floors) {
            ParkingSpot spot = floor.assignSpot(spotType);
            if (spot != null) {
                return spot;
            }
        }
        return null; // No spot available anywhere
    }
}
