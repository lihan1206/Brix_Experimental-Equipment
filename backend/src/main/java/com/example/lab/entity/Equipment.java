package com.example.lab.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "equipment")
public class Equipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String category; // 设备类别

    @Column(nullable = false)
    private String name; // 设备名称

    @Column(nullable = false, unique = true)
    private String code; // 设备编号

    private String model; // 规格型号
    private Double price; // 单价
    private Integer quantity; // 数量
    private LocalDate purchaseDate; // 购置日期
    private String manufacturer; // 生产厂家
    private Integer warrantyPeriod; // 保质期 (月)
    private String operator; // 经办人
    private String laboratory; // 所在实验室

    @Enumerated(EnumType.STRING)
    private Status status = Status.IN_STOCK; // 状态

    public enum Status {
        IN_STOCK, BORROWED, REPAIRING, SCRAPPED
    }
}
