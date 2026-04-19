package com.project.matching_service.kafka;

import com.project.matching_service.Models.DriverAssignmentEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DriverAssignmentProducer {

    private final KafkaTemplate<Object, Object> kafkaTemplate;

    public void assignDriver(DriverAssignmentEvent event) {
        kafkaTemplate.send("driver-assignment", event);
    }
}
