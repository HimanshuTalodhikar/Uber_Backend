package com.project.matching_service.kafka;

import com.project.matching_service.Models.RideRequestEvent;
import com.project.matching_service.MatchingService.MatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RideRequestConsumer {

    private final MatchingService matchingService;

    @KafkaListener(topics = "ride-requests", groupId = "matching-service-group")
    public void consume(RideRequestEvent event) {
        matchingService.matchRide(event.getRideId(), event.getPickupLat(), event.getPickupLng());
    }
}
