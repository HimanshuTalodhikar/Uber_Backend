package com.project.matching_service.kafka;

import com.project.matching_service.Models.RideEvent;
import com.project.matching_service.MatchingService.MatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RideEventConsumer {

    private final MatchingService matchingService;

    @KafkaListener(topics = "ride-events", groupId = "matching-service-group")
    public void consume(RideEvent event) {
        if ("FAILURE".equals(event.getStatus())) {
            matchingService.handleRetry(event.getRideId());
        }
    }
}
