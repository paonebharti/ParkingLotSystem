package main.java.com.airtribe.parkingLotSystem;

import main.java.com.airtribe.parkingLotSystem.entities.*;
import main.java.com.airtribe.parkingLotSystem.enums.*;
import main.java.com.airtribe.parkingLotSystem.fee.HourlyFeeCalculator;
import main.java.com.airtribe.parkingLotSystem.services.ParkingService;

import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ParkingService service = new ParkingService();

    public static void main(String[] args) {
        printBanner();
        setupParkingLot();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1: handleCheckIn();       break;
                case 2: handleCheckOut();      break;
                case 3: handleAvailability();  break;
                case 4: handleActiveTickets(); break;
                case 5: handleRateCard();      break;
                case 6:
                    System.out.println("\n  Thank you for using Smart Parking. Goodbye!\n");
                    running = false;
                    break;
                default:
                    System.out.println("\n  Invalid choice. Please enter 1–6.\n");
            }
        }

        scanner.close();
    }

    // ── Lot Setup ─────────────────────────────────────────────────────────────

    private static void setupParkingLot() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         PARKING LOT SETUP            ║");
        System.out.println("╚══════════════════════════════════════╝");

        int numFloors = readInt("  Enter number of floors: ");

        ParkingLot lot = ParkingLot.getInstance();

        for (int f = 1; f <= numFloors; f++) {
            System.out.println("\n  --- Floor " + f + " Configuration ---");
            int small  = readInt("    SMALL  spots (Motorcycles): ");
            int medium = readInt("    MEDIUM spots (Cars)       : ");
            int large  = readInt("    LARGE  spots (Buses)      : ");

            ParkingFloor floor = new ParkingFloor(f);
            addSpots(floor, f, SpotType.SMALL,  small,  "S");
            addSpots(floor, f, SpotType.MEDIUM, medium, "M");
            addSpots(floor, f, SpotType.LARGE,  large,  "L");

            lot.addFloor(floor);
        }

        System.out.println("\n  ✔  Parking lot ready with " + numFloors + " floor(s)!\n");
    }

    /**
     * Creates spots and adds them to the floor.
     * Spot ID format: F{floor}-{prefix}{number}  e.g. F1-S1, F2-M3, F3-L1
     */
    private static void addSpots(ParkingFloor floor, int floorNum,
                                 SpotType type, int count, String prefix) {
        for (int i = 1; i <= count; i++) {
            String spotId = "F" + floorNum + "-" + prefix + i;
            floor.addSpot(new ParkingSpot(spotId, floorNum, type));
        }
    }

    // ── Menu Handlers ─────────────────────────────────────────────────────────

    private static void handleCheckIn() {
        System.out.println("\n── CHECK IN ──────────────────────────");
        String plate = readString("  License Plate : ");
        VehicleType type = readVehicleType();

        ParkingTicket ticket = service.checkIn(plate.toUpperCase(), type);

        if (ticket == null) {
            System.out.println("\n  ✘  Sorry! No available spot for " + type + ".\n");
        } else {
            System.out.println(ticket.checkInSummary());
            System.out.println("\n  ✔  Vehicle checked in successfully!\n");
        }
    }

    private static void handleCheckOut() {
        System.out.println("\n── CHECK OUT ─────────────────────────");
        String ticketId = readString("  Ticket ID : ").toUpperCase();

        ParkingTicket ticket = service.checkOut(ticketId);

        if (ticket == null) {
            System.out.println("\n  ✘  Ticket not found: " + ticketId + "\n");
        } else {
            System.out.println(ticket.checkOutSummary());
            System.out.println("\n  ✔  Vehicle checked out. Safe drive!\n");
        }
    }

    private static void handleAvailability() {
        System.out.println(service.getAvailability());
    }

    private static void handleActiveTickets() {
        System.out.println(service.getActiveTickets());
    }

    private static void handleRateCard() {
        System.out.println(HourlyFeeCalculator.getRateCard());
    }

    // ── Input Helpers ─────────────────────────────────────────────────────────

    private static VehicleType readVehicleType() {
        System.out.println("  Vehicle Type  : ");
        System.out.println("    1. Motorcycle");
        System.out.println("    2. Car");
        System.out.println("    3. Bus");

        while (true) {
            int choice = readInt("  Enter choice: ");
            switch (choice) {
                case 1: return VehicleType.MOTORCYCLE;
                case 2: return VehicleType.CAR;
                case 3: return VehicleType.BUS;
                default: System.out.println("  Invalid. Enter 1, 2, or 3.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // ── Display ───────────────────────────────────────────────────────────────

    private static void printBanner() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║      SMART PARKING LOT SYSTEM        ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    private static void printMenu() {
        System.out.println("┌──────────────────────────────────────┐");
        System.out.println("│               MAIN MENU              │");
        System.out.println("├──────────────────────────────────────┤");
        System.out.println("│  1.  Check In                        │");
        System.out.println("│  2.  Check Out                       │");
        System.out.println("│  3.  View Availability               │");
        System.out.println("│  4.  View Active Tickets             │");
        System.out.println("│  5.  View Rate Card                  │");
        System.out.println("│  6.  Exit                            │");
        System.out.println("└──────────────────────────────────────┘");
    }
}
