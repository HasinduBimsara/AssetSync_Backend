package com.innov8.AssetSync.repository;

import com.innov8.AssetSync.model.BookingRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AllocationRepository extends JpaRepository<BookingRequest, Long> {
    
    @Query("SELECT COUNT(b) FROM BookingRequest b WHERE b.resourceId = :resourceId AND b.status = 'ALLOCATED' AND b.startTime < :endTime AND b.endTime > :startTime")
    long countOverlaps(
        @Param("resourceId") Long resourceId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
