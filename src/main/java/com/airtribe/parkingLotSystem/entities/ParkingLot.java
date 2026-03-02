package main.java.com.airtribe.parkingLotSystem.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ParkingLot {

    // ── Singleton ────────────────────────────────────────────────────────────
    private static volatile ParkingLot instance;

    public static ParkingLot getInstance() {
        if (instance == null) {
            synchronized (ParkingLot.class) {
                if (instance == null) {
                    instance = new ParkingLot();
                }
            }
        }
        return instance;
    }

    // ── State ─────────────────────────────────────────────────────────────────
    private final List<ParkingFloor> floors;
    private final ConcurrentHashMap<String, ParkingTicket> activeTickets;

    private ParkingLot() {
        this.floors = new ArrayList<>();
        this.activeTickets = new ConcurrentHashMap<>();
    }

    // ── Floor management ──────────────────────────────────────────────────────
    public void addFloor(ParkingFloor floor) {
        floors.add(floor);
    }

    public List<ParkingFloor> getFloors() {
        return floors;
    }

    // ── Ticket management ─────────────────────────────────────────────────────
    public void addTicket(ParkingTicket ticket) {
        activeTickets.put(ticket.getTicketId(), ticket);
    }

    public ParkingTicket getTicket(String ticketId) {
        return activeTickets.get(ticketId);
    }

    public void removeTicket(String ticketId) {
        activeTickets.remove(ticketId);
    }

    public ConcurrentHashMap<String, ParkingTicket> getActiveTickets() {
        return activeTickets;
    }
}
