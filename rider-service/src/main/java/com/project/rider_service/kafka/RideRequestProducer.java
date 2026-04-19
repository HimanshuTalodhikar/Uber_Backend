package com.project.rider_service.kafka;

import com.project.rider_service.DTO.RideRequestEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RideRequestProducer {

    private final KafkaTemplate<Object, Object> kafkaTemplate;
    
    public void sendRideRequest(RideRequestEvent event) {
        kafkaTemplate.send("ride-requests", event);
    }
}
