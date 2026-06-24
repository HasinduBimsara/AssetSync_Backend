package com.innov8.AssetSync.controller;

import com.innov8.AssetSync.model.BookingRequest;
import com.innov8.AssetSync.model.ConflictResponse;
import com.innov8.AssetSync.model.Resource;
import com.innov8.AssetSync.repository.AllocationRepository;
import com.innov8.AssetSync.repository.ResourceRepository;
import com.innov8.AssetSync.service.ConflictResolutionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/locations")
@CrossOrigin(origins = "*")
public class LocationController {

    private final ResourceRepository resourceRepository;
    private final AllocationRepository allocationRepository;
    private final ConflictResolutionService conflictResolutionService;

    public LocationController(ResourceRepository resourceRepository,
                              AllocationRepository allocationRepository,
                              ConflictResolutionService conflictResolutionService) {
        this.resourceRepository = resourceRepository;
        this.allocationRepository = allocationRepository;
        this.conflictResolutionService = conflictResolutionService;
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookLocation(@RequestBody BookingRequest request) {
        Optional<Resource> resourceOpt = resourceRepository.findById(request.getResourceId());
        if (resourceOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Resource not found");
        }

        Resource resource = resourceOpt.get();
        if (resource.getResourceType() != Resource.ResourceType.LOCATION) {
            return ResponseEntity.badRequest().body("Resource is not a location");
        }

        long overlaps = allocationRepository.countOverlaps(
                request.getResourceId(), request.getStartTime(), request.getEndTime());

        if (overlaps > 0) {
            request.setStatus("CONFLICT");
            allocationRepository.save(request);

            List<Resource> alternatives = conflictResolutionService.findAlternativeLocations(
                    resource.getCategory(),
                    resource.getCapacity() != null ? resource.getCapacity() : 0,
                    request.getStartTime(),
                    request.getEndTime()
            );

            ConflictResponse conflictResponse = new ConflictResponse(
                    "Requested location is unavailable during this time slot.",
                    alternatives,
                    Collections.singletonList("10:00 AM - 12:00 PM") // Default/Mock alternate time example
            );

            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflictResponse);
        }

        request.setStatus("ALLOCATED");
        BookingRequest savedRequest = allocationRepository.save(request);
        return ResponseEntity.ok(savedRequest);
    }
}
