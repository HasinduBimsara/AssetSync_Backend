package com.innov8.AssetSync.service;

import com.innov8.AssetSync.model.Resource;
import com.innov8.AssetSync.repository.AllocationRepository;
import com.innov8.AssetSync.repository.ResourceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ConflictResolutionService {

    private final ResourceRepository resourceRepository;
    private final AllocationRepository allocationRepository;

    public ConflictResolutionService(ResourceRepository resourceRepository, AllocationRepository allocationRepository) {
        this.resourceRepository = resourceRepository;
        this.allocationRepository = allocationRepository;
    }

    public List<Resource> findAlternativeLocations(String requestedCategory, Integer studentCount, LocalDateTime startTime, LocalDateTime endTime) {
        List<Resource> candidates = resourceRepository.findByResourceTypeAndCategoryAndCapacityGreaterThanEqual(
                Resource.ResourceType.LOCATION, requestedCategory, studentCount);

        List<Resource> alternatives = new ArrayList<>();
        for (Resource room : candidates) {
            long overlaps = allocationRepository.countOverlaps(room.getId(), startTime, endTime);
            if (overlaps == 0) {
                alternatives.add(room);
                if (alternatives.size() >= 3) {
                    break;
                }
            }
        }
        return alternatives;
    }

    public List<Resource> findAlternativeEquipment(String requestedCategory, Integer requestedQuantity) {
        List<Resource> candidates = resourceRepository.findByResourceTypeAndCategoryAndQuantityGreaterThanEqual(
                Resource.ResourceType.EQUIPMENT, requestedCategory, requestedQuantity);

        List<Resource> alternatives = new ArrayList<>();
        for (Resource equip : candidates) {
            alternatives.add(equip);
            if (alternatives.size() >= 3) {
                break;
            }
        }
        return alternatives;
    }
}
