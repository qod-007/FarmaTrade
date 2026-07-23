package com.farmatrade.logistics.service;

import com.farmatrade.logistics.dto.Truck;
import com.farmatrade.logistics.dto.TruckBooking;
import com.farmatrade.logistics.entity.TruckBookingStatus;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Fully mocked truck fleet and booking state machine -- no real fleet/telematics API.
 * State lives in memory only and resets on restart.
 */
@Service
public class TruckMockService {

    private final Map<Long, MockTruck> fleet = new ConcurrentHashMap<>();
    private final Map<Long, MockBooking> bookings = new ConcurrentHashMap<>();
    private final AtomicLong bookingIdSequence = new AtomicLong(1);

    @PostConstruct
    void seedFleet() {
        String[] drivers = {
                "Ramesh Kumar", "Suresh Yadav", "Amit Singh", "Vijay Sharma", "Deepak Verma",
                "Manoj Tiwari", "Anil Gupta", "Rajesh Patel", "Sanjay Rao", "Vikram Nair"
        };
        for (int i = 0; i < drivers.length; i++) {
            long id = i + 1L;
            fleet.put(id, new MockTruck(id, "TRK-" + String.format("%04d", id), drivers[i],
                    8 + (i % 4) * 2, true));
        }
    }

    public List<Truck> getFleet() {
        return fleet.values().stream()
                .map(t -> new Truck(t.id, t.plateNumber, t.driverName, t.capacityTons, t.available))
                .toList();
    }

    public synchronized TruckBooking bookTruck(Long logisticsRequestId) {
        MockTruck truck = fleet.values().stream()
                .filter(t -> t.available)
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No mock truck currently available in the fleet."));

        truck.available = false;

        long bookingId = bookingIdSequence.getAndIncrement();
        Instant now = Instant.now();
        MockBooking booking = new MockBooking(bookingId, logisticsRequestId, truck.id, TruckBookingStatus.BOOKED, now, now);
        bookings.put(bookingId, booking);
        return toDto(booking);
    }

    public TruckBooking getBooking(Long bookingId) {
        MockBooking booking = bookings.get(bookingId);
        if (booking == null) {
            throw new NoSuchElementException("No truck booking found with id " + bookingId);
        }
        return toDto(booking);
    }

    public synchronized TruckBooking advanceStatus(Long bookingId) {
        MockBooking booking = bookings.get(bookingId);
        if (booking == null) {
            throw new NoSuchElementException("No truck booking found with id " + bookingId);
        }

        TruckBookingStatus next = switch (booking.status) {
            case BOOKED -> TruckBookingStatus.PICKED_UP;
            case PICKED_UP -> TruckBookingStatus.DELIVERED;
            case DELIVERED -> throw new IllegalStateException(
                    "Truck booking " + bookingId + " is already DELIVERED and cannot advance further.");
        };

        booking.status = next;
        booking.updatedAt = Instant.now();

        if (next == TruckBookingStatus.DELIVERED) {
            MockTruck truck = fleet.get(booking.truckId);
            if (truck != null) {
                truck.available = true;
            }
        }
        return toDto(booking);
    }

    private TruckBooking toDto(MockBooking booking) {
        MockTruck truck = fleet.get(booking.truckId);
        Truck truckDto = truck != null
                ? new Truck(truck.id, truck.plateNumber, truck.driverName, truck.capacityTons, truck.available)
                : null;
        return new TruckBooking(booking.id, booking.logisticsRequestId, truckDto, booking.status,
                booking.createdAt, booking.updatedAt);
    }

    private static final class MockTruck {
        final long id;
        final String plateNumber;
        final String driverName;
        final int capacityTons;
        volatile boolean available;

        MockTruck(long id, String plateNumber, String driverName, int capacityTons, boolean available) {
            this.id = id;
            this.plateNumber = plateNumber;
            this.driverName = driverName;
            this.capacityTons = capacityTons;
            this.available = available;
        }
    }

    private static final class MockBooking {
        final long id;
        final Long logisticsRequestId;
        final long truckId;
        volatile TruckBookingStatus status;
        final Instant createdAt;
        volatile Instant updatedAt;

        MockBooking(long id, Long logisticsRequestId, long truckId, TruckBookingStatus status,
                    Instant createdAt, Instant updatedAt) {
            this.id = id;
            this.logisticsRequestId = logisticsRequestId;
            this.truckId = truckId;
            this.status = status;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }
    }
}
