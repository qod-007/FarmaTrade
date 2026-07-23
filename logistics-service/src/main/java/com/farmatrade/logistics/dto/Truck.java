package com.farmatrade.logistics.dto;

public record Truck(
        Long truckId,
        String plateNumber,
        String driverName,
        int capacityTons,
        boolean available
) {
}
