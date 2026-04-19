package com.project.rider_service.Controller;

import com.project.rider_service.DTO.RideRequestDTO;
import com.project.rider_service.Entity.Ride;
import com.project.rider_service.Service.RiderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
public class RideRequest {
    @Autowired
    private RiderService riderService;
    @PostMapping("/riders/request")
    public Ride requestRide(@RequestBody RideRequestDTO dto) {
        return riderService.createRide(dto);
    }

    @GetMapping("/rides/{id}")
    public Ride getRide(@PathVariable Long id) {
        return riderService.getRideById(id);
    }

    @org.springframework.web.bind.annotation.PutMapping("/rides/{id}/assign")
    public Ride assignDriver(@PathVariable Long id, @org.springframework.web.bind.annotation.RequestParam Long driverId) {
        return riderService.assignDriver(id, driverId);
    }

}
