package com.example.lab.controller;

import com.example.lab.entity.Equipment;
import com.example.lab.entity.MaintenanceTask;
import com.example.lab.repository.EquipmentRepository;
import com.example.lab.repository.MaintenanceTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/governance")
@CrossOrigin(origins = "*")
public class GovernanceController {

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private MaintenanceTaskRepository maintenanceTaskRepository;

    @GetMapping("/alerts/warranty")
    public List<Equipment> getWarrantyAlerts() {
        LocalDate thirtyDaysFromNow = LocalDate.now().plusDays(30);
        return equipmentRepository.findAll().stream()
            .filter(e -> e.getPurchaseDate() != null && e.getWarrantyPeriod() != null)
            .filter(e -> {
                LocalDate expirationDate = e.getPurchaseDate().plusMonths(e.getWarrantyPeriod());
                return expirationDate.isBefore(thirtyDaysFromNow) && expirationDate.isAfter(LocalDate.now().minusDays(1));
            })
            .collect(Collectors.toList());
    }

    @GetMapping("/maintenance")
    public List<MaintenanceTask> getMaintenanceTasks() {
        return maintenanceTaskRepository.findAll();
    }

    @PostMapping("/maintenance")
    public MaintenanceTask createMaintenanceTask(@RequestBody MaintenanceTask task) {
        if (task.getNextCheck() == null) {
            task.setNextCheck(LocalDate.now());
        }
        return maintenanceTaskRepository.save(task);
    }

    @PostMapping("/maintenance/{id}/complete")
    public MaintenanceTask completeTask(@PathVariable Long id) {
        return maintenanceTaskRepository.findById(id).map(task -> {
            task.setLastChecked(LocalDate.now());
            // Basic logic for next check calculation if frequency is set
            if ("Weekly".equalsIgnoreCase(task.getFrequency())) {
                task.setNextCheck(LocalDate.now().plusWeeks(1));
            } else if ("Monthly".equalsIgnoreCase(task.getFrequency())) {
                task.setNextCheck(LocalDate.now().plusMonths(1));
            } else if ("Yearly".equalsIgnoreCase(task.getFrequency())) {
                task.setNextCheck(LocalDate.now().plusYears(1));
            }
            return maintenanceTaskRepository.save(task);
        }).orElse(null);
    }

    @DeleteMapping("/maintenance/{id}")
    public void deleteMaintenanceTask(@PathVariable Long id) {
        maintenanceTaskRepository.deleteById(id);
    }
}
