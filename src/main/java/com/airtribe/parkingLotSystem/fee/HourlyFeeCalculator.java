package main.java.com.airtribe.parkingLotSystem.fee;

import main.java.com.airtribe.parkingLotSystem.enums.VehicleType;
import main.java.com.airtribe.parkingLotSystem.entities.ParkingTicket;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Hourly Fee Calculator
 *
 * Rates (per hour):
 *   MOTORCYCLE  →  Rs. 10
 *   CAR         →  Rs. 20
 *   BUS         →  Rs. 50
 *
 * Rounding Strategy (Industry Standard):
 *   - Minimum charge: 1 hour
 *   - Partial hours are rounded UP to the next full hour
 *   - Examples:
 *       25 mins  → billed as 1 hour
 *       61 mins  → billed as 2 hours
 *       120 mins → billed as 2 hours (exact, no rounding needed)
 *       121 mins → billed as 3 hours
 */
public class HourlyFeeCalculator implements FeeCalculator {

    // ── Rates ─────────────────────────────────────────────────────────────────
    private static final double MOTORCYCLE_RATE = 10.0;
    private static final double CAR_RATE        = 20.0;
    private static final double BUS_RATE        = 50.0;

    @Override
    public double calculate(ParkingTicket ticket) {
        LocalDateTime entry = ticket.getEntryTime();
        LocalDateTime exit  = LocalDateTime.now();

        // Duration in minutes
        long minutes = Duration.between(entry, exit).toMinutes();

        // Round up to next hour, minimum 1 hour
        long billableHours = (long) Math.ceil(Math.max(minutes, 1) / 60.0);

        double rate = getRate(ticket.getVehicle().getVehicleType());

        return billableHours * rate;
    }

    private double getRate(VehicleType vehicleType) {
        switch (vehicleType) {
            case MOTORCYCLE: return MOTORCYCLE_RATE;
            case CAR:        return CAR_RATE;
            case BUS:        return BUS_RATE;
            default:
                throw new IllegalArgumentException(
                    "Unknown vehicle type: " + vehicleType);
        }
    }

    /**
     * Utility: returns the rate description for display purposes.
     */
    public static String getRateCard() {
        return  "\n┌─────────────────────────────────┐"  +
                "\n│          PARKING RATES          │"  +
                "\n├─────────────────────────────────┤"  +
                "\n│  Motorcycle  →  Rs. 10 / hour   │"  +
                "\n│  Car         →  Rs. 20 / hour   │"  +
                "\n│  Bus         →  Rs. 50 / hour   │"  +
                "\n│  Min charge  →  1 hour           │" +
                "\n│  Partial hr  →  rounded up       │" +
                "\n└─────────────────────────────────┘";
    }
}
