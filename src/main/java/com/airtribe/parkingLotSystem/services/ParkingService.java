package main.java.com.airtribe.parkingLotSystem.services;

import main.java.com.airtribe.parkingLotSystem.entities.*;
import main.java.com.airtribe.parkingLotSystem.enums.*;
import main.java.com.airtribe.parkingLotSystem.fee.*;
import main.java.com.airtribe.parkingLotSystem.strategy.*;

import java.util.Collection;
import java.util.UUID;

public class ParkingService {

    private final ParkingLot lot;
    private final SpotAllocationStrategy allocationStrategy;
    private final FeeCalculator feeCalculator;

    public ParkingService() {
        this.lot                = ParkingLot.getInstance();
        this.allocationStrategy = new NearestSpotStrategy();
        this.feeCalculator      = new HourlyFeeCalculator();
    }

    // ── Check In ──────────────────────────────────────────────────────────────

    /**
     * Attempts to park a vehicle.
     *
     * Steps:
     *   1. Map vehicle type → spot type
     *   2. Ask strategy to find + occupy a spot
     *   3. Generate a unique ticket ID
     *   4. Create and store the ticket
     *   5. Return the ticket (caller prints the receipt)
     *
     * Returns null if the lot is full for that vehicle type.
     */
    public ParkingTicket checkIn(String licensePlate, VehicleType vehicleType) {
        // Step 1: map vehicle → spot type
        SpotType requiredSpotType = SpotTypeMapper.getSpotType(vehicleType);

        // Step 2: find and occupy a spot
        ParkingSpot assignedSpot = allocationStrategy.allocate(
                lot.getFloors(), requiredSpotType);

        if (assignedSpot == null) {
            return null; // Lot is full for this vehicle type
        }

        // Step 3 & 4: create ticket and store it
        String ticketId = generateTicketId();
        Vehicle vehicle = new Vehicle(licensePlate, vehicleType);
        ParkingTicket ticket = new ParkingTicket(ticketId, vehicle, assignedSpot);
        lot.addTicket(ticket);

        return ticket;
    }

    // ── Check Out ─────────────────────────────────────────────────────────────

    /**
     * Processes a vehicle's exit.
     *
     * Steps:
     *   1. Look up the ticket by ID
     *   2. Calculate the fee
     *   3. Close the ticket (sets exit time + fee)
     *   4. Release the spot back to AVAILABLE
     *   5. Remove ticket from active tickets
     *   6. Return the closed ticket (caller prints the receipt)
     *
     * Returns null if ticket ID is not found.
     */
    public ParkingTicket checkOut(String ticketId) {
        // Step 1: find ticket
        ParkingTicket ticket = lot.getTicket(ticketId);
        if (ticket == null) {
            return null; // Ticket not found
        }

        // Step 2: calculate fee
        double fee = feeCalculator.calculate(ticket);

        // Step 3: close ticket
        ticket.closeTicket(fee);

        // Step 4: release spot
        int floorIndex = ticket.getSpot().getFloor() - 1;
        lot.getFloors().get(floorIndex).releaseSpot(ticket.getSpot().getSpotId());

        // Step 5: remove from active tickets
        lot.removeTicket(ticketId);

        return ticket;
    }

    // ── Availability ──────────────────────────────────────────────────────────

    /**
     * Builds a formatted availability report across all floors.
     */
    public String getAvailability() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n┌─────────────────────────────────────────────┐");
        sb.append("\n│           REAL-TIME AVAILABILITY            │");
        sb.append("\n├────────┬────────────┬────────────┬──────────┤");
        sb.append("\n│ Floor  │   SMALL    │   MEDIUM   │  LARGE   │");
        sb.append("\n├────────┼────────────┼────────────┼──────────┤");

        for (ParkingFloor floor : lot.getFloors()) {
            int small  = floor.getAvailableCount(SpotType.SMALL);
            int medium = floor.getAvailableCount(SpotType.MEDIUM);
            int large  = floor.getAvailableCount(SpotType.LARGE);

            sb.append(String.format(
                "\n│ %-6s │ %-10s │ %-10s │ %-8s │",
                "F" + floor.getFloorNumber(),
                small  + " available",
                medium + " available",
                large  + " available"
            ));
        }

        sb.append("\n└────────┴────────────┴────────────┴──────────┘");
        return sb.toString();
    }

    // ── Active Tickets ────────────────────────────────────────────────────────

    /**
     * Builds a formatted list of all currently parked vehicles.
     */
    public String getActiveTickets() {
        Collection<ParkingTicket> tickets = lot.getActiveTickets().values();

        if (tickets.isEmpty()) {
            return "\n  No vehicles currently parked.\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n┌─────────────────────────────────────────────────────────────────────────┐");
        sb.append("\n│                        ACTIVE PARKING TICKETS                          │");
        sb.append("\n├──────────────┬──────────────────────┬────────────┬─────────┬───────────┤");
        sb.append("\n│  Ticket ID   │       Vehicle        │  Spot ID   │  Floor  │   Since   │");
        sb.append("\n├──────────────┼──────────────────────┼────────────┼─────────┼───────────┤");

        for (ParkingTicket ticket : tickets) {
            sb.append("\n│ ").append(ticket.activeSummary());
        }

        sb.append("\n└──────────────┴──────────────────────┴────────────┴─────────┴───────────┘");
        return sb.toString();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Generates a short unique ticket ID.
     * Format: TKT-XXXX (first 8 chars of a UUID, uppercase)
     * Example: TKT-3F2A1B4C
     */
    private String generateTicketId() {
        return "TKT-" + UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 8)
                            .toUpperCase();
    }
}
