package com.project.rider_service.Entity;

import jakarta.persistence.*;
import lombok.*;

@Entity

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Ride {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String riderId;
    private double PickupLat;
    private  double PickupLng;
    private String status;
    private Long assignedDriverId;
}
