package com.example.lab.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConsumableStatsDTO {
    private String itemName;
    private String laboratory;
    private Long plannedQuantity;
    private Long actualQuantity;
    private Long remainingQuantity;
    private String semester;
}
