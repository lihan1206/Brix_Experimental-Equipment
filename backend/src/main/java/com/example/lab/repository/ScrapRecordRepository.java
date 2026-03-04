package com.example.lab.repository;

import com.example.lab.entity.ScrapRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface ScrapRecordRepository extends JpaRepository<ScrapRecord, Long> {
    List<ScrapRecord> findByEquipmentId(Long equipmentId);

    @Query("SELECT COUNT(s) FROM ScrapRecord s " +
           "WHERE (:categoryId IS NULL OR :categoryId = '' OR s.equipment.category = :categoryId) " +
           "AND s.scrapDate >= :startDate AND s.scrapDate <= :endDate")
    long countScrapsByFilters(@Param("categoryId") String categoryId,
                              @Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate);
}
