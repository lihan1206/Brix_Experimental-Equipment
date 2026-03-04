package com.example.lab.repository;

import com.example.lab.entity.ConsumablePlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ConsumablePlanRepository extends JpaRepository<ConsumablePlan, Long> {
    List<ConsumablePlan> findBySemester(String semester);
    List<ConsumablePlan> findByStatus(ConsumablePlan.Status status);

    @Query("SELECT p FROM ConsumablePlan p WHERE p.status = 'APPROVED' " +
           "AND (:semester IS NULL OR p.semester = :semester)")
    List<ConsumablePlan> findApprovedPlans(@Param("semester") String semester);
}
