package com.project.matching_service.Models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideRequestEvent {
    private Long rideId;
    private String riderId;
    private double pickupLat;
    private double pickupLng;
}
