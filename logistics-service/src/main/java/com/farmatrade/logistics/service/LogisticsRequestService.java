package com.farmatrade.logistics.service;

import com.farmatrade.logistics.dto.ColdStorageMatch;
import com.farmatrade.logistics.dto.GeoPoint;
import com.farmatrade.logistics.dto.LogisticsAcceptResult;
import com.farmatrade.logistics.dto.OptInRequest;
import com.farmatrade.logistics.dto.TruckBooking;
import com.farmatrade.logistics.dto.WeatherRisk;
import com.farmatrade.logistics.entity.LogisticsRequest;
import com.farmatrade.logistics.entity.LogisticsRequestStatus;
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

    @Transactional
    public LogisticsRequest createFromLotWin(OptInRequest optInRequest) {
        LogisticsRequest request = new LogisticsRequest();
        request.setLotId(optInRequest.lotId());
        request.setFarmerId(optInRequest.farmerId());
        request.setBuyerId(optInRequest.buyerId());
        request.setFarmerAddress(optInRequest.farmerAddress());
        request.setStatus(LogisticsRequestStatus.PENDING_CHOICE);
        return logisticsRequestRepository.save(request);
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

        GeoPoint origin = geocodingClient.geocode(request.getFarmerAddress());
        List<ColdStorageMatch> matches = coldStorageMatchingService.findNearby(origin);
        WeatherRisk weatherRisk = weatherClient.checkSpoilageRisk(origin);
        TruckBooking truckBooking = truckMockService.bookTruck(request.getId());

        request.setLatitude(origin.latitude());
        request.setLongitude(origin.longitude());
        request.setStatus(LogisticsRequestStatus.REQUESTED);
        request.setTruckBookingId(truckBooking.bookingId());
        logisticsRequestRepository.save(request);

        return new LogisticsAcceptResult(request.getId(), request.getStatus(), matches, weatherRisk, truckBooking);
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
