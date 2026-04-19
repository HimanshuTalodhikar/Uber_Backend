package com.project.matching_service.Models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverAssignmentEvent {
    private Long rideId;
    private Long driverId;
}
