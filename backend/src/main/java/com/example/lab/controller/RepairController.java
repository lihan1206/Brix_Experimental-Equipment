package com.example.lab.controller;

import com.example.lab.entity.RepairRecord;
import com.example.lab.entity.Equipment;
import com.example.lab.repository.RepairRecordRepository;
import com.example.lab.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/repair")
@CrossOrigin(origins = "*")
public class RepairController {

    @Autowired
    private RepairRecordRepository repairRecordRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private com.example.lab.repository.ScrapRecordRepository scrapRecordRepository;

    @GetMapping
    public List<RepairRecord> getAll() {
        return repairRecordRepository.findAll();
    }

    @GetMapping("/scrap")
    public List<com.example.lab.entity.ScrapRecord> getAllScraps() {
        return scrapRecordRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<RepairRecord> reportRepair(@RequestBody RepairRecord record) {
        return equipmentRepository.findById(record.getEquipment().getId())
                .map(equipment -> {
                    equipment.setStatus(Equipment.Status.REPAIRING);
                    equipmentRepository.save(equipment);
                    
                    if (record.getRepairDate() == null) {
                        record.setRepairDate(LocalDate.now());
                    }
                    return ResponseEntity.ok(repairRecordRepository.save(record));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<RepairRecord> completeRepair(@PathVariable Long id) {
        return repairRecordRepository.findById(id)
                .map(record -> {
                    Equipment equipment = record.getEquipment();
                    equipment.setStatus(Equipment.Status.IN_STOCK);
                    equipmentRepository.save(equipment);
                    return ResponseEntity.ok(record);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/scrap/{equipmentId}")
    public ResponseEntity<Equipment> scrap(@PathVariable Long equipmentId, @RequestBody(required = false) com.example.lab.entity.ScrapRecord scrapInfo) {
        return equipmentRepository.findById(equipmentId)
                .map(equipment -> {
                    equipment.setStatus(Equipment.Status.SCRAPPED);
                    equipmentRepository.save(equipment);

                    com.example.lab.entity.ScrapRecord record = new com.example.lab.entity.ScrapRecord();
                    record.setEquipment(equipment);
                    record.setScrapDate(LocalDate.now());
                    if (scrapInfo != null) {
                        record.setReason(scrapInfo.getReason());
                        record.setResponsiblePerson(scrapInfo.getResponsiblePerson());
                    }
                    scrapRecordRepository.save(record);

                    return ResponseEntity.ok(equipment);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
