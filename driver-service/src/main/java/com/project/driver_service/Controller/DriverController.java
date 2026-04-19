package com.project.driver_service.Controller;

import com.project.driver_service.Entity.DriverLocationDTO;
import com.project.driver_service.Model.Driver;
import com.project.driver_service.Service.DriverLocationService;
import com.project.driver_service.Service.DriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/drivers")
public class DriverController {

    private final DriverService driverService;
    private final DriverLocationService driverLocationService;

    // create driver
    @PostMapping("/create")
    public Driver createDriver(@RequestParam String name) {
        return driverService.createDriver(name);
    }

    // update location
    @PostMapping("/location")
    public Driver updateLocation(@RequestBody DriverLocationDTO dto) {
        return driverService.updateLocation(dto);
    }

    // get location from redis
    @GetMapping("/{id}/location")
    public ResponseEntity<DriverLocationDTO> getLocation(@PathVariable Long id) {
        DriverLocationDTO dto = driverLocationService.getLocation(id);
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    // get nearby drivers
    @GetMapping("/nearby")
    public java.util.List<Long> getNearbyDrivers(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam double radius) {
        return driverLocationService.findNearbyDrivers(lat, lng, radius);
    }

    // online/offline
    @PostMapping("/{id}/availability")
    public Driver setAvailability(
            @PathVariable Long id,
            @RequestParam boolean available) {

        return driverService.setAvailability(id, available);
    }

    // get all drivers
    @GetMapping
    public java.util.List<Driver> getDrivers() {
        return driverService.getDrivers();
    }

    // assign driver
    @PutMapping("/{id}/assign")
    public Driver assignDriver(@PathVariable Long id) {
        return driverService.setAvailability(id, false);
    }
}