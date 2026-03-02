package main.java.com.airtribe.parkingLotSystem.fee;

import main.java.com.airtribe.parkingLotSystem.entities.ParkingTicket;

public interface FeeCalculator {

    /**
     * Calculate the total parking fee for a given ticket.
     * Called at check-out, before closeTicket() is invoked.
     */
    double calculate(ParkingTicket ticket);
}
