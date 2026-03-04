package com.example.lab.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "maintenance_task")
public class MaintenanceTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String taskName; // 任务名称

    @Column(nullable = false)
    private String laboratory; // 实验室

    private String frequency; // 频率 (Weekly, Monthly, Yearly)
    
    private LocalDate lastChecked; // 上次检查时间
    
    private LocalDate nextCheck; // 下次检查时间

    private String status = "PENDING"; // 状态: PENDING, COMPLETED
}
