package com.project.driver_service.Service;

import com.project.driver_service.Entity.DriverLocationDTO;
import com.project.driver_service.Model.Driver;
import com.project.driver_service.Repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final DriverLocationService driverLocationService;

    // create driver
    public Driver createDriver(String name) {
        Driver driver = new Driver();
        driver.setName(name);
        driver.setAvailable(true);
        return driverRepository.save(driver);
    }

    // update location
    public Driver updateLocation(DriverLocationDTO dto) {

        Optional<Driver> optional = driverRepository.findById(dto.driverId);

        if (optional.isEmpty()) {
            throw new RuntimeException("Driver not found");
        }

        driverLocationService.updateLocation(dto.driverId, dto.lat, dto.lng);

        return optional.get();
    }

    // set availability
    public Driver setAvailability(Long driverId, boolean available) {

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        driver.setAvailable(available);
        return driverRepository.save(driver);
    }

    @org.springframework.transaction.annotation.Transactional
    public void assignDriverInternal(Long driverId) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));
        if (!driver.isAvailable()) {
            throw new RuntimeException("Driver is not available");
        }
        driver.setAvailable(false);
        driverRepository.save(driver);
    }

    public java.util.List<Driver> getDrivers() {
        return driverRepository.findAll();
    }
}