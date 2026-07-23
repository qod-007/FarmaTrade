package com.farmatrade.logistics.dto;

public record TransporterMatch(
        Long transporterId,
        String name,
        String state,
        String district,
        double distanceKm,
        int truckCount
) {
}
