package com.farmatrade.logistics.service;

import com.farmatrade.logistics.dto.ColdStorageMatch;
import com.farmatrade.logistics.dto.GeoPoint;
import com.farmatrade.logistics.dto.LogisticsAcceptResult;
import com.farmatrade.logistics.dto.LogisticsChoiceResponse;
import com.farmatrade.logistics.dto.OptInRequest;
import com.farmatrade.logistics.dto.TruckBookingResult;
import com.farmatrade.logistics.dto.WeatherSnapshot;
import com.farmatrade.logistics.entity.LogisticsRequest;
import com.farmatrade.logistics.entity.LogisticsRequestStatus;
import com.farmatrade.logistics.entity.TruckBookingStatus;
import com.farmatrade.logistics.repository.LogisticsRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class LogisticsRequestService {

    private final LogisticsRequestRepository logisticsRequestRepository;
    private final GeocodingClient geocodingClient;
    private final WeatherClient weatherClient;
    private final ColdStorageMatchingService coldStorageMatchingService;
    private final TruckMockService truckMockService;

    public LogisticsRequestService(
            LogisticsRequestRepository logisticsRequestRepository,
            GeocodingClient geocodingClient,
            WeatherClient weatherClient,
            ColdStorageMatchingService coldStorageMatchingService,
            TruckMockService truckMockService) {
        this.logisticsRequestRepository = logisticsRequestRepository;
        this.geocodingClient = geocodingClient;
        this.weatherClient = weatherClient;
        this.coldStorageMatchingService = coldStorageMatchingService;
        this.truckMockService = truckMockService;
    }

    /**
     * Geocodes the pickup address once here (and stores the result) so accept() never has to
     * geocode again -- and so the weather snapshot shown at decision time uses the real pickup
     * coordinates rather than a placeholder.
     */
    @Transactional
    public LogisticsChoiceResponse createFromLotWin(OptInRequest optInRequest) {
        LogisticsRequest request = new LogisticsRequest();
        request.setLotId(optInRequest.lotId());
        request.setFarmerId(optInRequest.farmerId());
        request.setBuyerId(optInRequest.buyerId());
        request.setFarmerAddress(optInRequest.farmerAddress());
        request.setStatus(LogisticsRequestStatus.PENDING_CHOICE);

        GeoPoint origin = geocodingClient.geocode(optInRequest.farmerAddress());
        request.setLatitude(origin.latitude());
        request.setLongitude(origin.longitude());
        logisticsRequestRepository.save(request);

        WeatherSnapshot weatherSnapshot = weatherClient.getSnapshot(origin, optInRequest.farmerAddress());

        return new LogisticsChoiceResponse(request.getId(), request.getLotId(), request.getStatus(), weatherSnapshot);
    }

    public LogisticsRequest getById(Long id) {
        return logisticsRequestRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No logistics request found with id " + id));
    }

    public List<LogisticsRequest> findByBuyer(Long buyerId) {
        return logisticsRequestRepository.findByBuyerId(buyerId);
    }

    @Transactional
    public LogisticsAcceptResult accept(Long id) {
        LogisticsRequest request = getById(id);
        if (request.getStatus() != LogisticsRequestStatus.PENDING_CHOICE) {
            throw new IllegalStateException(
                    "Logistics request " + id + " is " + request.getStatus() + ", expected PENDING_CHOICE.");
        }

        GeoPoint origin = new GeoPoint(request.getLatitude(), request.getLongitude());
        List<ColdStorageMatch> matches = coldStorageMatchingService.findNearby(origin);
        WeatherSnapshot weatherSnapshot = weatherClient.getSnapshot(origin, request.getFarmerAddress());
        TruckBookingResult truckBooking = truckMockService.bookNearestAvailable(origin, request.getId());

        request.setStatus(LogisticsRequestStatus.REQUESTED);
        request.setTruckId(truckBooking.truckId());
        request.setTruckBookingStatus(TruckBookingStatus.BOOKED);
        logisticsRequestRepository.save(request);

        return new LogisticsAcceptResult(request.getId(), request.getStatus(), matches, weatherSnapshot, truckBooking);
    }

    @Transactional
    public LogisticsRequest decline(Long id) {
        LogisticsRequest request = getById(id);
        if (request.getStatus() != LogisticsRequestStatus.PENDING_CHOICE) {
            throw new IllegalStateException(
                    "Logistics request " + id + " is " + request.getStatus() + ", expected PENDING_CHOICE.");
        }
        request.setStatus(LogisticsRequestStatus.DECLINED);
        return logisticsRequestRepository.save(request);
    }
}
