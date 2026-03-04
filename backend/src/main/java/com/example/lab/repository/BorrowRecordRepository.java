package com.example.lab.repository;

import com.example.lab.entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByEquipmentId(Long equipmentId);
    List<BorrowRecord> findByStatus(BorrowRecord.Status status);

    @Query("SELECT COUNT(b) FROM BorrowRecord b " +
           "WHERE (:categoryId IS NULL OR :categoryId = '' OR b.equipment.category = :categoryId) " +
           "AND b.borrowTime >= :startDate AND b.borrowTime <= :endDate")
    long countBorrowingsByFilters(@Param("categoryId") String categoryId,
                                  @Param("startDate") LocalDateTime startDate,
                                  @Param("endDate") LocalDateTime endDate);
}
