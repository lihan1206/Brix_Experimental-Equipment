package com.example.lab.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "repair_records")
public class RepairRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    private LocalDate repairDate; // 维修日期
    private String manufacturer; // 维修厂家
    private Double cost; // 维修费用
    private String responsiblePerson; // 责任人
    private String description; // 维修内容
}
