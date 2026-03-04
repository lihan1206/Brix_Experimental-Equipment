package com.example.lab.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "consumable_usage")
public class ConsumableUsage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String itemName; // 物品名称
    private Integer quantity; // 领用数量
    private String user; // 领用人
    private String laboratory; // 实验室
    private LocalDateTime usageTime = LocalDateTime.now();
    private String reason; // 领用原因

    @Enumerated(EnumType.STRING)
    private Type type = Type.PLANNED; // 领用类型

    @Enumerated(EnumType.STRING)
    private Status status = Status.APPROVED; // 审批状态

    public enum Type {
        PLANNED, UNPLANNED
    }

    public enum Status {
        PENDING, APPROVED, REJECTED
    }
}
