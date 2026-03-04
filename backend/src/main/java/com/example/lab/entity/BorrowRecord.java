package com.example.lab.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "borrow_records")
public class BorrowRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @Column(nullable = false)
    private String borrower; // 借用人

    private LocalDateTime borrowTime; // 借用时间
    private LocalDateTime expectedReturnTime; // 预计归还时间
    private LocalDateTime actualReturnTime; // 实际归还时间

    @Enumerated(EnumType.STRING)
    private Status status = Status.BORROWED;

    public enum Status {
        BORROWED, RETURNED
    }
}
