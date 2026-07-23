package com.farmatrade.logistics.service;

import com.farmatrade.logistics.dto.GeoPoint;
import com.farmatrade.logistics.dto.WeatherRisk;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class WeatherClient {

    private final RestClient openMeteoRestClient;

    public WeatherClient(RestClient openMeteoRestClient) {
        this.openMeteoRestClient = openMeteoRestClient;
    }

    @SuppressWarnings("unchecked")
    public WeatherRisk checkSpoilageRisk(GeoPoint location) {
        Map<String, Object> response = openMeteoRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1/forecast")
                        .queryParam("latitude", location.latitude())
                        .queryParam("longitude", location.longitude())
                        .queryParam("current", "temperature_2m,precipitation")
                        .queryParam("forecast_days", 1)
                        .build())
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>() {
                });

        Map<String, Object> current = response != null ? (Map<String, Object>) response.get("current") : null;
        Double temperatureC = current != null ? toDouble(current.get("temperature_2m")) : null;
        Double precipitationMm = current != null ? toDouble(current.get("precipitation")) : null;

        return classify(temperatureC, precipitationMm);
    }

    private WeatherRisk classify(Double temperatureC, Double precipitationMm) {
        double precipitation = precipitationMm != null ? precipitationMm : 0.0;
        double temperature = temperatureC != null ? temperatureC : 0.0;

        if (precipitation > 5.0) {
            return new WeatherRisk("HIGH", temperatureC, precipitationMm,
                    "Heavy precipitation forecast may delay transport and increase spoilage risk.");
        }
        if (temperature > 38.0) {
            return new WeatherRisk("HIGH", temperatureC, precipitationMm,
                    "Extreme heat increases spoilage risk for unrefrigerated transit.");
        }
        if (precipitation > 0.0 || temperature > 32.0) {
            return new WeatherRisk("MEDIUM", temperatureC, precipitationMm,
                    "Mild precipitation or heat may pose some spoilage/delay risk.");
        }
        return new WeatherRisk("LOW", temperatureC, precipitationMm,
                "Weather conditions are favorable for transport.");
    }

    private Double toDouble(Object value) {
        return value == null ? null : Double.parseDouble(value.toString());
    }
}
