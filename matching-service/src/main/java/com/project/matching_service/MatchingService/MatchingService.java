package com.project.matching_service.MatchingService;

import com.project.matching_service.Models.DriverAssignmentEvent;
import com.project.matching_service.Models.RideEvent;
import com.project.matching_service.client.DriverClient;
import com.project.matching_service.kafka.DriverAssignmentProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchingService {

    private final DriverClient driverClient;
    private final DriverAssignmentProducer driverAssignmentProducer;
    private final StringRedisTemplate redisTemplate;
    private final KafkaTemplate<Object, Object> kafkaTemplate;

    public void matchRide(Long rideId, double lat, double lng) {
        // Cache coordinates natively for seamless async retries!
        redisTemplate.opsForValue().set("ride:coords:" + rideId, lat + "," + lng, Duration.ofMinutes(10));
        redisTemplate.opsForValue().set("ride:retries:" + rideId, "0", Duration.ofMinutes(10));

        executeMatch(rideId, lat, lng);
    }

    public void handleRetry(Long rideId) {
        String coords = redisTemplate.opsForValue().get("ride:coords:" + rideId);
        if (coords == null) return; 

        String[] parts = coords.split(",");
        double lat = Double.parseDouble(parts[0]);
        double lng = Double.parseDouble(parts[1]);

        Long retries = redisTemplate.opsForValue().increment("ride:retries:" + rideId);
        if (retries != null && retries > 3) {
            // EXHAUSTED fully
            RideEvent failedEvent = new RideEvent(rideId, null, "EXHAUSTED");
            kafkaTemplate.send("ride-events", failedEvent);
            return;
        }

        executeMatch(rideId, lat, lng);
    }

    private void executeMatch(Long rideId, double lat, double lng) {
        List<Long> nearbyDriverIds = driverClient.getNearbyDrivers(lat, lng, 5.0);
        
        Long selectedDriver = null;

        if (nearbyDriverIds != null && !nearbyDriverIds.isEmpty()) {
            for (Long driverId : nearbyDriverIds) {
                // Core Saga idempodency constraint: drop anyone we already tried!
                Boolean isAttempted = redisTemplate.opsForSet().isMember("ride:attempted:" + rideId, String.valueOf(driverId));
                if (Boolean.FALSE.equals(isAttempted)) {
                    selectedDriver = driverId;
                    break;
                }
            }
        }

        if (selectedDriver == null) {
            // Fails outright
            RideEvent failedEvent = new RideEvent(rideId, null, "EXHAUSTED");
            kafkaTemplate.send("ride-events", failedEvent);
            return;
        }

        // Freeze attempt for future retry
        redisTemplate.opsForSet().add("ride:attempted:" + rideId, String.valueOf(selectedDriver));
        redisTemplate.expire("ride:attempted:" + rideId, Duration.ofMinutes(10));

        // Fire choreography forward
        driverAssignmentProducer.assignDriver(new DriverAssignmentEvent(rideId, selectedDriver));
    }
}
