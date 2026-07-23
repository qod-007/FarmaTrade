package com.farmatrade.logistics.dto;

public record WeatherRisk(
        String riskLevel,
        Double temperatureC,
        Double precipitationMm,
        String reason
) {
}
