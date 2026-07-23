package com.farmatrade.logistics.dto;

import com.farmatrade.logistics.entity.TruckBookingStatus;

import java.time.Instant;

public record TruckBooking(
        Long bookingId,
        Long logisticsRequestId,
        Truck truck,
        TruckBookingStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
