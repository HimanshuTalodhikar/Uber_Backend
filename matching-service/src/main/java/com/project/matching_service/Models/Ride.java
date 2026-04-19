package com.project.matching_service.Models;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Ride {
    private Long id;
    private String riderId;
    @com.fasterxml.jackson.annotation.JsonProperty("PickupLat")
    private double pickupLat;
    @com.fasterxml.jackson.annotation.JsonProperty("PickupLng")
    private double pickupLng;
    private String status;
    private Long driverId;
}