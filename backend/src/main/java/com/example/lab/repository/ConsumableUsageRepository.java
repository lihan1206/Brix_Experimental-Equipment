package com.example.lab.repository;

import com.example.lab.entity.ConsumableUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ConsumableUsageRepository extends JpaRepository<ConsumableUsage, Long> {
    List<ConsumableUsage> findByItemNameContaining(String itemName);

    @Query("SELECT COALESCE(SUM(u.quantity), 0L) FROM ConsumableUsage u " +
           "WHERE u.itemName = :itemName AND u.laboratory = :laboratory " +
           "AND u.status = 'APPROVED'")
    Long sumUsageByItemAndLab(@Param("itemName") String itemName, @Param("laboratory") String laboratory);

    @Query("SELECT COALESCE(SUM(u.quantity), 0L) FROM ConsumableUsage u " +
           "WHERE u.itemName = :itemName AND u.status = 'APPROVED'")
    Long sumTotalUsageByItem(@Param("itemName") String itemName);
}
