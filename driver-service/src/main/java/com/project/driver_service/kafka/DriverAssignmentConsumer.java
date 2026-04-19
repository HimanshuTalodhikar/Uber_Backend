package com.project.driver_service.kafka;

import com.project.driver_service.Entity.DriverAssignmentEvent;
import com.project.driver_service.Entity.RideEvent;
import com.project.driver_service.Service.DriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class DriverAssignmentConsumer {

    private final DriverService driverService;
    private final StringRedisTemplate redisTemplate;
    private final RideEventProducer rideEventProducer;

    @KafkaListener(topics = "driver-assignment", groupId = "driver-service-group")
    public void consume(DriverAssignmentEvent event) {
        
        // Anti-Duplicate processing (Saga Idempotency)
        String lockKey = "processed:ride:" + event.getRideId() + ":driver:" + event.getDriverId();
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", Duration.ofMinutes(10));
        
        if (Boolean.FALSE.equals(locked)) {
            return; // Already processed!
        }
        
        try {
            driverService.assignDriverInternal(event.getDriverId());
            // Success
            rideEventProducer.emitResolutionEvent(new RideEvent(event.getRideId(), event.getDriverId(), "SUCCESS"));
        } catch (Exception e) {
            // Driver offline, unavailable, or missing
            rideEventProducer.emitResolutionEvent(new RideEvent(event.getRideId(), event.getDriverId(), "FAILURE"));
        }
    }
}
