package com.farmatrade.logistics.controller;

import com.farmatrade.logistics.dto.LogisticsAcceptResult;
import com.farmatrade.logistics.dto.LogisticsChoiceResponse;
import com.farmatrade.logistics.dto.OptInRequest;
import com.farmatrade.logistics.entity.LogisticsRequest;
import com.farmatrade.logistics.service.LogisticsRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class LogisticsRequestController {

    private final LogisticsRequestService logisticsRequestService;

    public LogisticsRequestController(LogisticsRequestService logisticsRequestService) {
        this.logisticsRequestService = logisticsRequestService;
    }

    /**
     * Called by bidding-service when a lot is won. Creates one LogisticsRequest row per lot
     * in PENDING_CHOICE, awaiting the buyer's accept/decline decision.
     */
    @PostMapping("/api/logistics/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public LogisticsChoiceResponse createFromLotWin(@Valid @RequestBody OptInRequest optInRequest) {
        return logisticsRequestService.createFromLotWin(optInRequest);
    }

    @GetMapping("/api/logistics/requests/{id}")
    public LogisticsRequest getById(@PathVariable Long id) {
        return logisticsRequestService.getById(id);
    }

    @GetMapping("/api/logistics/requests")
    public List<LogisticsRequest> findByBuyer(@RequestParam Long buyerId) {
        return logisticsRequestService.findByBuyer(buyerId);
    }

    @PostMapping("/api/logistics/requests/{id}/accept")
    public LogisticsAcceptResult accept(@PathVariable Long id) {
        return logisticsRequestService.accept(id);
    }

    @PostMapping("/api/logistics/requests/{id}/decline")
    public LogisticsRequest decline(@PathVariable Long id) {
        return logisticsRequestService.decline(id);
    }
}
