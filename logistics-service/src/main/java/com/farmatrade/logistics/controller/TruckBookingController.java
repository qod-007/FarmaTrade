package com.farmatrade.logistics.controller;

import com.farmatrade.logistics.dto.Truck;
import com.farmatrade.logistics.dto.TruckBooking;
import com.farmatrade.logistics.service.TruckMockService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TruckBookingController {

    private final TruckMockService truckMockService;

    public TruckBookingController(TruckMockService truckMockService) {
        this.truckMockService = truckMockService;
    }

    @GetMapping("/api/logistics/truck-bookings/fleet")
    public List<Truck> fleet() {
        return truckMockService.getFleet();
    }

    @GetMapping("/api/logistics/truck-bookings/{bookingId}")
    public TruckBooking getBooking(@PathVariable Long bookingId) {
        return truckMockService.getBooking(bookingId);
    }

    /**
     * Admin/mock-only endpoint: advances a booking BOOKED -> PICKED_UP -> DELIVERED.
     * There is no real carrier API behind this; it exists purely to simulate progress.
     */
    @PostMapping("/api/logistics/truck-bookings/{bookingId}/advance")
    public TruckBooking advance(@PathVariable Long bookingId) {
        return truckMockService.advanceStatus(bookingId);
    }
}
