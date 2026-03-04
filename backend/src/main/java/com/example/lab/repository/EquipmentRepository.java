package com.example.lab.repository;

import com.example.lab.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    Optional<Equipment> findByCode(String code);
    List<Equipment> findByNameContaining(String name);
    List<Equipment> findByCategory(String category);
    List<Equipment> findByCodeContainingOrNameContaining(String code, String name);

    @Query("SELECT COUNT(e) FROM Equipment e " +
           "WHERE e.status = :status " +
           "AND (:categoryId IS NULL OR :categoryId = '' OR e.category = :categoryId)")
    long countByStatusAndCategory(@Param("status") Equipment.Status status,
                                  @Param("categoryId") String categoryId);
}
