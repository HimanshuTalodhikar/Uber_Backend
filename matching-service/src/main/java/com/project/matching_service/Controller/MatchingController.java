package com.project.matching_service.Controller;

import com.project.matching_service.MatchingService.MatchingService;
import com.project.matching_service.Models.Driver;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/match")
@RequiredArgsConstructor
public class MatchingController {

    private final MatchingService matchingService;

    @PostMapping("/{rideId}")
    public String matchRide(@PathVariable Long rideId) {
        return "Legacy Endpoint Deprecated. Match assignments are natively orchestrated via Kafka ride-requests event streams now!";
    }

    @ExceptionHandler(Exception.class)
    public org.springframework.http.ResponseEntity<String> handleException(Exception e) {
        java.io.StringWriter sw = new java.io.StringWriter();
        e.printStackTrace(new java.io.PrintWriter(sw));
        return org.springframework.http.ResponseEntity.status(500).body(sw.toString());
    }
}
