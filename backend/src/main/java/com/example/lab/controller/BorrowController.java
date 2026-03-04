package com.example.lab.controller;

import com.example.lab.entity.BorrowRecord;
import com.example.lab.entity.Equipment;
import com.example.lab.repository.BorrowRecordRepository;
import com.example.lab.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/borrow")
@CrossOrigin(origins = "*")
public class BorrowController {

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @GetMapping
    public List<BorrowRecord> getAll() {
        return borrowRecordRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<BorrowRecord> borrow(@RequestBody BorrowRecord record) {
        return equipmentRepository.findById(record.getEquipment().getId())
                .map(equipment -> {
                    if (equipment.getStatus() != Equipment.Status.IN_STOCK) {
                        return ResponseEntity.badRequest().<BorrowRecord>build();
                    }
                    equipment.setStatus(Equipment.Status.BORROWED);
                    equipmentRepository.save(equipment);
                    
                    record.setBorrowTime(LocalDateTime.now());
                    record.setStatus(BorrowRecord.Status.BORROWED);
                    return ResponseEntity.ok(borrowRecordRepository.save(record));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<BorrowRecord> returnEquipment(@PathVariable Long id) {
        return borrowRecordRepository.findById(id)
                .map(record -> {
                    if (record.getStatus() == BorrowRecord.Status.RETURNED) {
                        return ResponseEntity.badRequest().<BorrowRecord>build();
                    }
                    record.setActualReturnTime(LocalDateTime.now());
                    record.setStatus(BorrowRecord.Status.RETURNED);
                    
                    Equipment equipment = record.getEquipment();
                    equipment.setStatus(Equipment.Status.IN_STOCK);
                    equipmentRepository.save(equipment);
                    
                    return ResponseEntity.ok(borrowRecordRepository.save(record));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
