package com.project.matching_service.Models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideEvent {
    private Long rideId;
    private Long driverId;
    private String status;
}
