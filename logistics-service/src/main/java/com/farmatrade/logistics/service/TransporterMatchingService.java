package com.farmatrade.logistics.service;

import com.farmatrade.logistics.dto.GeoPoint;
import com.farmatrade.logistics.dto.TransporterMatch;
import com.farmatrade.logistics.entity.Transporter;
import com.farmatrade.logistics.exception.NoNearbyFacilityException;
import com.farmatrade.logistics.repository.TransporterRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Same haversine-matching pattern as ColdStorageMatchingService, kept as a parallel,
 * not-yet-connected feature -- not wired into TruckMockService or exposed via a controller.
 */
@Service
public class TransporterMatchingService {

    private final TransporterRepository transporterRepository;
    private final HaversineCalculator haversineCalculator;
    private final double maxDistanceKm;
    private final int maxResults;

    public TransporterMatchingService(
            TransporterRepository transporterRepository,
            HaversineCalculator haversineCalculator,
            @Value("${logistics.matching.max-distance-km}") double maxDistanceKm,
            @Value("${logistics.matching.max-results}") int maxResults) {
        this.transporterRepository = transporterRepository;
        this.haversineCalculator = haversineCalculator;
        this.maxDistanceKm = maxDistanceKm;
        this.maxResults = maxResults;
    }

    public List<TransporterMatch> findNearby(GeoPoint origin) {
        List<TransporterMatch> withinRange = transporterRepository.findAll().stream()
                .map(transporter -> toMatch(transporter, origin))
                .filter(match -> match.distanceKm() <= maxDistanceKm)
                .sorted(Comparator.comparingDouble(TransporterMatch::distanceKm))
                .limit(maxResults)
                .toList();

        if (withinRange.isEmpty()) {
            throw new NoNearbyFacilityException(
                    "No transporter found within " + (int) maxDistanceKm + "km of the provided location.");
        }
        return withinRange;
    }

    private TransporterMatch toMatch(Transporter transporter, GeoPoint origin) {
        double distance = haversineCalculator.distanceKm(
                origin.latitude(), origin.longitude(), transporter.getLatitude(), transporter.getLongitude());
        return new TransporterMatch(
                transporter.getId(), transporter.getName(), transporter.getState(), transporter.getDistrict(),
                Math.round(distance * 100.0) / 100.0, transporter.getTruckCount());
    }
}
