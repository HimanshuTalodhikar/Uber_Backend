package com.project.driver_service.kafka;

import com.project.driver_service.Entity.RideEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RideEventProducer {

    private final KafkaTemplate<Object, Object> kafkaTemplate;

    public void emitResolutionEvent(RideEvent event) {
        kafkaTemplate.send("ride-events", event);
    }
}
