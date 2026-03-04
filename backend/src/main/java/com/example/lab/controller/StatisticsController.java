package com.example.lab.controller;

import com.example.lab.dto.StatisticsDTO;
import com.example.lab.entity.Equipment;
import com.example.lab.repository.BorrowRecordRepository;
import com.example.lab.repository.EquipmentRepository;
import com.example.lab.repository.RepairRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {

    @Autowired
    private BorrowRecordRepository borrowRepository;

    @Autowired
    private RepairRecordRepository repairRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private com.example.lab.repository.ScrapRecordRepository scrapRepository;

    @GetMapping
    public ResponseEntity<StatisticsDTO> getStatistics(
            @RequestParam(required = false) String categoryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay().minusNanos(1);

        long borrowCount = borrowRepository.countBorrowingsByFilters(categoryId, startDateTime, endDateTime);
        long repairCount = repairRepository.countRepairsByFilters(categoryId, startDate, endDate);
        double totalCost = repairRepository.sumRepairCostsByFilters(categoryId, startDate, endDate);
        
        long scrappedCount = scrapRepository.countScrapsByFilters(categoryId, startDate, endDate);

        StatisticsDTO dto = new StatisticsDTO(borrowCount, repairCount, totalCost, scrappedCount);
        return ResponseEntity.ok(dto);
    }
}
