package com.project.rider_service.kafka;

import com.project.rider_service.DTO.RideEvent;
import com.project.rider_service.Service.RiderService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RideEventConsumer {

    private final RiderService riderService;

    @KafkaListener(topics = "ride-events", groupId = "rider-service-group")
    public void consume(RideEvent event) {
        if ("SUCCESS".equals(event.getStatus())) {
            riderService.assignDriver(event.getRideId(), event.getDriverId());
        } else if ("EXHAUSTED".equals(event.getStatus())) {
            riderService.markFailed(event.getRideId());
        }
    }
}
