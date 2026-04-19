package com.project.rider_service.Service;

import com.project.rider_service.DTO.RideRequestDTO;
import com.project.rider_service.DTO.RideRequestEvent;
import com.project.rider_service.Entity.Ride;
import com.project.rider_service.Repository.RideRepository;
import com.project.rider_service.kafka.RideRequestProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RiderService {

    private final RideRepository rideRepository;
    private final RideRequestProducer rideRequestProducer;

    public Ride createRide(RideRequestDTO dto) {

        Ride ride = new Ride();
        ride.setRiderId(dto.riderId);
        ride.setPickupLat(dto.pickupLat);
        ride.setPickupLng(dto.pickupLng);
        ride.setStatus("REQUESTED");

        Ride savedRide = rideRepository.save(ride);
        
        rideRequestProducer.sendRideRequest(new RideRequestEvent(
                savedRide.getId(),
                savedRide.getRiderId(),
                savedRide.getPickupLat(),
                savedRide.getPickupLng()
        ));
        
        return savedRide;
    }

    public Ride getRideById(Long id) {
        return rideRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ride not found"));
    }

    public Ride assignDriver(Long rideId, Long driverId) {
        Ride ride = getRideById(rideId);
        ride.setAssignedDriverId(driverId);
        ride.setStatus("MATCHED");
        return rideRepository.save(ride);
    }
    
    public Ride markFailed(Long rideId) {
        Ride ride = getRideById(rideId);
        ride.setStatus("FAILED");
        return rideRepository.save(ride);
    }
}
