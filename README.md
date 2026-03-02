# Smart Parking Lot System

A console-based Smart Parking Lot System built with **Core Java** — no frameworks, no databases, no external dependencies. Designed as a Low-Level Design (LLD) project demonstrating clean architecture, design patterns, and concurrency handling.

---

## Architecture & LLD

### Class Diagram

```
ParkingLot  (Singleton)
  ├── List<ParkingFloor>
  │     └── Map<spotId, ParkingSpot>
  │           └── SpotType, SpotStatus
  └── ConcurrentHashMap<ticketId, ParkingTicket>
        ├── Vehicle  (licensePlate, VehicleType)
        └── ParkingSpot

ParkingService
  ├── uses → ParkingLot
  ├── uses → SpotAllocationStrategy (NearestSpotStrategy)
  │             uses → SpotTypeMapper
  └── uses → FeeCalculator (HourlyFeeCalculator)

Main
  └── uses → ParkingService
```

---

### Spot Allocation Algorithm

**Strategy:** Nearest Spot (Floor-by-Floor, Bottom to Top)

```
Input : VehicleType, List<ParkingFloor>

Step 1 → Map VehicleType to SpotType
         MOTORCYCLE → SMALL
         CAR        → MEDIUM
         BUS        → LARGE

Step 2 → For each floor (Floor 1 → Floor N):
             Lock the floor
             Find first AVAILABLE spot matching SpotType
             If found → mark OCCUPIED, return spot
             Unlock the floor

Step 3 → If no spot found across all floors → return null (lot full)
```

---

### Fee Calculation Logic

**Strategy:** Hourly billing with ceiling rounding

```
Formula:
  billableHours = ceil( max(durationInMinutes, 1) / 60 )
  totalFee      = billableHours × ratePerHour
```

---

### Concurrency Handling

Three layers of thread safety:

| Layer | Mechanism | Protects |
|-------|-----------|----------|
| `ParkingLot` | Double-checked locking Singleton | Single instance across threads |
| `ParkingFloor` | `ReentrantLock` per floor | Two threads cannot grab the same spot |
| `ParkingLot.activeTickets` | `ConcurrentHashMap` | Safe concurrent ticket reads/writes |

---

## Design Patterns Used

| Pattern | Where | Why |
|---------|-------|-----|
| **Singleton** | `ParkingLot` | Only one lot exists system-wide |
| **Strategy** | `SpotAllocationStrategy`, `FeeCalculator` | Swap algorithms without changing callers |
| **Factory / Mapper** | `SpotTypeMapper` | Centralise vehicle-to-spot type mapping |

---
