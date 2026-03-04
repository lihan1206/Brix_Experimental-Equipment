package com.example.lab.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "consumable_plans")
public class ConsumablePlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String semester; // 学期
    private String applicant; // 申报人
    private String laboratory; // 实验室
    private String itemName; // 物品名称
    private Integer quantity; // 申报数量
    private String reason; // 申报原因
    private LocalDateTime applyTime = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING; // 审批状态

    public enum Status {
        PENDING, APPROVED, REJECTED
    }
}
