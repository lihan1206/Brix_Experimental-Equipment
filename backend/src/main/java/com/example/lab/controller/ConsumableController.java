package com.example.lab.controller;

import com.example.lab.dto.ConsumableStatsDTO;
import com.example.lab.entity.ConsumablePlan;
import com.example.lab.entity.ConsumableUsage;
import com.example.lab.repository.ConsumablePlanRepository;
import com.example.lab.repository.ConsumableUsageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/consumables")
@CrossOrigin(origins = "*")
public class ConsumableController {

    @Autowired
    private ConsumablePlanRepository planRepository;

    @Autowired
    private ConsumableUsageRepository usageRepository;

    @GetMapping("/plans")
    public List<ConsumablePlan> getAllPlans() {
        return planRepository.findAll();
    }

    @PostMapping("/plans")
    public ConsumablePlan createPlan(@RequestBody ConsumablePlan plan) {
        return planRepository.save(plan);
    }

    @PostMapping("/plans/{id}/reject")
    public ConsumablePlan rejectPlan(@PathVariable Long id) {
        return planRepository.findById(id).map(plan -> {
            plan.setStatus(ConsumablePlan.Status.REJECTED);
            return planRepository.save(plan);
        }).orElse(null);
    }

    @PostMapping("/plans/{id}/approve")
    public ConsumablePlan approvePlan(@PathVariable Long id) {
        return planRepository.findById(id).map(plan -> {
            plan.setStatus(ConsumablePlan.Status.APPROVED);
            return planRepository.save(plan);
        }).orElse(null);
    }

    @GetMapping("/usage")
    public List<ConsumableUsage> getAllUsage() {
        return usageRepository.findAll();
    }

    @PostMapping("/usage")
    public ConsumableUsage registerUsage(@RequestBody ConsumableUsage usage) {
        if (usage.getType() == ConsumableUsage.Type.UNPLANNED) {
            usage.setStatus(ConsumableUsage.Status.PENDING);
        } else {
            usage.setStatus(ConsumableUsage.Status.APPROVED);
        }
        return usageRepository.save(usage);
    }

    @PostMapping("/usage/{id}/approve")
    public ConsumableUsage approveUsage(@PathVariable Long id) {
        return usageRepository.findById(id).map(usage -> {
            usage.setStatus(ConsumableUsage.Status.APPROVED);
            return usageRepository.save(usage);
        }).orElse(null);
    }

    @PostMapping("/usage/{id}/reject")
    public ConsumableUsage rejectUsage(@PathVariable Long id) {
        return usageRepository.findById(id).map(usage -> {
            usage.setStatus(ConsumableUsage.Status.REJECTED);
            return usageRepository.save(usage);
        }).orElse(null);
    }

    @GetMapping("/statistics/comparison")
    public List<ConsumableStatsDTO> getComparison(@RequestParam(required = false) String semester) {
        List<ConsumablePlan> plans = planRepository.findApprovedPlans(semester);
        return plans.stream().map(plan -> {
            Long actual = usageRepository.sumUsageByItemAndLab(plan.getItemName(), plan.getLaboratory());
            return new ConsumableStatsDTO(
                plan.getItemName(),
                plan.getLaboratory(),
                Long.valueOf(plan.getQuantity()),
                actual,
                Math.max(0, plan.getQuantity() - actual),
                plan.getSemester()
            );
        }).collect(Collectors.toList());
    }

    @GetMapping("/statistics/unpurchased")
    public List<ConsumableStatsDTO> getUnpurchased(@RequestParam(required = false) String semester) {
        return getComparison(semester).stream()
            .filter(stats -> stats.getRemainingQuantity() > 0)
            .collect(Collectors.toList());
    }
}
