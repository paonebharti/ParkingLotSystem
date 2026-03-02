package main.java.com.airtribe.parkingLotSystem.entities;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ParkingTicket {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSpot spot;
    private final LocalDateTime entryTime;

    private LocalDateTime exitTime;
    private double totalFee;
    private boolean isActive;

    public ParkingTicket(String ticketId, Vehicle vehicle, ParkingSpot spot) {
        this.ticketId    = ticketId;
        this.vehicle     = vehicle;
        this.spot        = spot;
        this.entryTime   = LocalDateTime.now();
        this.totalFee    = 0.0;
        this.isActive    = true;
    }

    // ── Called at check-out ───────────────────────────────────────────────────
    public void closeTicket(double fee) {
        this.exitTime = LocalDateTime.now();
        this.totalFee = fee;
        this.isActive = false;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String getTicketId()         { return ticketId; }
    public Vehicle getVehicle()         { return vehicle; }
    public ParkingSpot getSpot()        { return spot; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public LocalDateTime getExitTime()  { return exitTime; }
    public double getTotalFee()         { return totalFee; }
    public boolean isActive()           { return isActive; }

    // ── Display helpers ───────────────────────────────────────────────────────

    /**
     * Summary shown when a vehicle checks in.
     */
    public String checkInSummary() {
        return  "\n┌─────────────────────────────────────┐" +
                "\n│          PARKING TICKET             │" +
                "\n├─────────────────────────────────────┤" +
                "\n│ Ticket ID  : " + pad(ticketId)       +
                "\n│ Vehicle    : " + pad(vehicle.toString()) +
                "\n│ Spot       : " + pad(spot.getSpotId()) +
                "\n│ Floor      : " + pad("Floor " + spot.getFloor()) +
                "\n│ Entry Time : " + pad(entryTime.format(FORMATTER)) +
                "\n└─────────────────────────────────────┘";
    }

    /**
     * Summary shown when a vehicle checks out.
     */
    public String checkOutSummary() {
        return  "\n┌─────────────────────────────────────┐" +
                "\n│           PAYMENT RECEIPT           │" +
                "\n├─────────────────────────────────────┤" +
                "\n│ Ticket ID  : " + pad(ticketId)       +
                "\n│ Vehicle    : " + pad(vehicle.toString()) +
                "\n│ Spot       : " + pad(spot.getSpotId()) +
                "\n│ Entry Time : " + pad(entryTime.format(FORMATTER)) +
                "\n│ Exit Time  : " + pad(exitTime.format(FORMATTER)) +
                "\n│ Total Fee  : " + pad("Rs. " + String.format("%.2f", totalFee)) +
                "\n└─────────────────────────────────────┘";
    }

    /**
     * One-line summary for the active tickets list view.
     */
    public String activeSummary() {
        return String.format("%-14s | %-20s | %-10s | Floor %-2d | Since %s",
                ticketId,
                vehicle.toString(),
                spot.getSpotId(),
                spot.getFloor(),
                entryTime.format(FORMATTER));
    }

    // pads a string to fill the receipt column width
    private String pad(String value) {
        return String.format("%-24s│", value);
    }
}
