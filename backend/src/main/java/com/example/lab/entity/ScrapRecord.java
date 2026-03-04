package com.example.lab.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "scrap_records")
public class ScrapRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    private LocalDate scrapDate; // 报废日期
    private String reason; // 报废原因
    private String responsiblePerson; // 责任人
}
