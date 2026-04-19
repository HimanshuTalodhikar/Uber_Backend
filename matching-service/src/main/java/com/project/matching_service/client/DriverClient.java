package com.project.matching_service.client;

import com.project.matching_service.Models.Driver;
import com.project.matching_service.Models.LocationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DriverClient {

    private final WebClient webClient = WebClient.create("http://localhost:8082");

    public List<Driver> getDrivers() {
        return webClient.get()
                .uri("/drivers")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Driver>>() {})
                .block();
    }

    public LocationResponse getDriverLocation(Long driverId) {
        try {
            return webClient.get()
                    .uri("/drivers/{id}/location", driverId)
                    .retrieve()
                    .bodyToMono(LocationResponse.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            return null; 
        }
    }

    public List<Long> getNearbyDrivers(double lat, double lng, double radius) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/drivers/nearby")
                        .queryParam("lat", lat)
                        .queryParam("lng", lng)
                        .queryParam("radius", radius)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Long>>() {})
                .block();
    }

    public void markDriverBusy(Long driverId) {
        webClient.put()
                .uri("/drivers/{id}/assign", driverId)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}