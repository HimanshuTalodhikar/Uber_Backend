package com.project.matching_service.client;

import com.project.matching_service.Models.Ride;
import org.springframework.web.reactive.function.client.WebClient;

import org.springframework.stereotype.Component;

@Component
public class RiderClient {

    private final WebClient webClient = WebClient.create("http://localhost:8081");

    public Ride getRide(Long rideId) {
        return webClient.get()
                .uri("/rides/{id}", rideId)
                .retrieve()
                .bodyToMono(Ride.class)
                .block();
    }

    public void assignDriver(Long rideId, Long driverId) {
        webClient.put()
                .uri(uriBuilder -> uriBuilder
                        .path("/rides/{id}/assign")
                        .queryParam("driverId", driverId)
                        .build(rideId))
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}

