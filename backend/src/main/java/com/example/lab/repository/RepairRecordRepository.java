package com.example.lab.repository;

import com.example.lab.entity.RepairRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface RepairRecordRepository extends JpaRepository<RepairRecord, Long> {
    List<RepairRecord> findByEquipmentId(Long equipmentId);

    @Query("SELECT COUNT(r) FROM RepairRecord r " +
           "WHERE (:categoryId IS NULL OR :categoryId = '' OR r.equipment.category = :categoryId) " +
           "AND r.repairDate >= :startDate AND r.repairDate <= :endDate")
    long countRepairsByFilters(@Param("categoryId") String categoryId,
                               @Param("startDate") LocalDate startDate,
                               @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(r.cost), 0.0) FROM RepairRecord r " +
           "WHERE (:categoryId IS NULL OR :categoryId = '' OR r.equipment.category = :categoryId) " +
           "AND r.repairDate >= :startDate AND r.repairDate <= :endDate")
    double sumRepairCostsByFilters(@Param("categoryId") String categoryId,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate);
}
