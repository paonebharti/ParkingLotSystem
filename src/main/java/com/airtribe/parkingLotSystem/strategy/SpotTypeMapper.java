package main.java.com.airtribe.parkingLotSystem.strategy;

import main.java.com.airtribe.parkingLotSystem.enums.SpotType;
import main.java.com.airtribe.parkingLotSystem.enums.VehicleType;

/**
 * Maps a VehicleType to the appropriate SpotType.
 *
 * Mapping rules:
 *   MOTORCYCLE  →  SMALL
 *   CAR         →  MEDIUM
 *   BUS         →  LARGE
 *
 * Kept as a separate utility so the mapping logic
 * lives in one place and is easy to extend later
 * (e.g. adding TRUCK → LARGE).
 */
public class SpotTypeMapper {

    private SpotTypeMapper() {
        // Utility class — no instantiation needed
    }

    public static SpotType getSpotType(VehicleType vehicleType) {
        switch (vehicleType) {
            case MOTORCYCLE: return SpotType.SMALL;
            case CAR:        return SpotType.MEDIUM;
            case BUS:        return SpotType.LARGE;
            default:
                throw new IllegalArgumentException(
                    "Unknown vehicle type: " + vehicleType);
        }
    }
}
