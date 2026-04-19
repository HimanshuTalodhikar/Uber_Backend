package com.project.driver_service.Service;

import com.project.driver_service.Entity.DriverLocationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverLocationService {

    private final StringRedisTemplate redisTemplate;
    
    private static final String GEO_KEY = "driver";
    private static final String ACTIVE_KEY_PREFIX = "driver:active:";
    private static final long TTL_SECONDS = 60;

    public void updateLocation(Long driverId, double lat, double lng) {
        String driverStr = String.valueOf(driverId);
        // GeoAdd uses Longitude first, then Latitude
        redisTemplate.opsForGeo().add(GEO_KEY, new Point(lng, lat), driverStr);
        // Add a secondary TTL key to track active heartbeats
        redisTemplate.opsForValue().set(ACTIVE_KEY_PREFIX + driverStr, "1", Duration.ofSeconds(TTL_SECONDS));
    }

    public DriverLocationDTO getLocation(Long driverId) {
        String driverStr = String.valueOf(driverId);
        
        // Ensure TTL hasn't expired
        if (Boolean.FALSE.equals(redisTemplate.hasKey(ACTIVE_KEY_PREFIX + driverStr))) {
            redisTemplate.opsForZSet().remove(GEO_KEY, driverStr);
            return null;
        }

        List<Point> points = redisTemplate.opsForGeo().position(GEO_KEY, driverStr);
        if (points == null || points.isEmpty() || points.get(0) == null) {
            return null;
        }

        Point p = points.get(0);
        DriverLocationDTO dto = new DriverLocationDTO();
        dto.driverId = driverId;
        dto.lat = p.getY();
        dto.lng = p.getX();
        return dto;
    }

    public List<Long> findNearbyDrivers(double lat, double lng, double radiusInKm) {
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = redisTemplate.opsForGeo().search(
                GEO_KEY,
                GeoReference.fromCoordinate(new Point(lng, lat)),
                new Distance(radiusInKm, Metrics.KILOMETERS),
                RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs().sortAscending()
        );

        List<Long> activeNearbyDriverIds = new ArrayList<>();

        if (results != null) {
            for (GeoResult<RedisGeoCommands.GeoLocation<String>> result : results) {
                String driverIdStr = result.getContent().getName();

                // Validation filter: Check standard TTL heartbeat key
                if (Boolean.TRUE.equals(redisTemplate.hasKey(ACTIVE_KEY_PREFIX + driverIdStr))) {
                    activeNearbyDriverIds.add(Long.valueOf(driverIdStr));
                } else {
                    // Lazy cleanup the dead driver from the permanent Geo Index
                    redisTemplate.opsForZSet().remove(GEO_KEY, driverIdStr);
                }
            }
        }

        return activeNearbyDriverIds;
    }
}
