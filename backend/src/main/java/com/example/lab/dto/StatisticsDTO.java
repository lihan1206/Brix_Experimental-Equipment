package com.example.lab.dto;

import lombok.Data;

@Data
public class StatisticsDTO {
    private long borrowCount;
    private long repairCount;
    private double totalRepairCost;
    private long scrappedCount;

    public StatisticsDTO(long borrowCount, long repairCount, double totalRepairCost, long scrappedCount) {
        this.borrowCount = borrowCount;
        this.repairCount = repairCount;
        this.totalRepairCost = totalRepairCost;
        this.scrappedCount = scrappedCount;
    }
}
