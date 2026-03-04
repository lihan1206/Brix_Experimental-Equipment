package com.example.lab.config;

import com.example.lab.entity.*;
import com.example.lab.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private ConsumablePlanRepository planRepository;

    @Autowired
    private ConsumableUsageRepository usageRepository;

    @Autowired
    private MaintenanceTaskRepository maintenanceRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin");
            admin.setRole("ADMIN");
            userRepository.save(admin);
        }
        if (equipmentRepository.count() > 0) return;

        // 1. Seed Equipment
        Equipment e1 = new Equipment();
        e1.setName("奥林巴斯显微镜");
        e1.setCategory("光学仪器");
        e1.setCode("EQ-001");
        e1.setModel("BX53");
        e1.setPrice(15000.0);
        e1.setQuantity(5);
        e1.setPurchaseDate(LocalDate.now().minusMonths(24));
        e1.setWarrantyPeriod(36); // 3年保质期
        e1.setManufacturer("奥林巴斯");
        e1.setLaboratory("生物显微室");
        e1.setStatus(Equipment.Status.IN_STOCK);
        
        Equipment e2 = new Equipment();
        e2.setName("赛默飞世尔离心机");
        e2.setCategory("生化设备");
        e2.setCode("EQ-002");
        e2.setModel("Sorvall ST 8");
        e2.setPrice(8500.0);
        e2.setQuantity(2);
        e2.setPurchaseDate(LocalDate.now().minusMonths(35)); // 即将过期
        e2.setWarrantyPeriod(36);
        e2.setManufacturer("赛默飞");
        e2.setLaboratory("生化分析实验室");
        e2.setStatus(Equipment.Status.IN_STOCK);

        Equipment e3 = new Equipment();
        e3.setName("万级超净工作台");
        e3.setCategory("净化设备");
        e3.setCode("EQ-003");
        e3.setModel("SW-CJ-1FD");
        e3.setPrice(4500.0);
        e3.setQuantity(3);
        e3.setPurchaseDate(LocalDate.now().minusMonths(10));
        e3.setWarrantyPeriod(24);
        e3.setManufacturer("苏净");
        e3.setLaboratory("微生物实验室");
        e3.setStatus(Equipment.Status.REPAIRING); // 设置为维修中以供验证

        equipmentRepository.saveAll(Arrays.asList(e1, e2, e3));

        // 2. Seed Consumable Plans
        ConsumablePlan p1 = new ConsumablePlan();
        p1.setSemester("2025春季");
        p1.setItemName("高硼硅烧杯 500ml");
        p1.setQuantity(100);
        p1.setLaboratory("基础化学实验室");
        p1.setApplicant("张老师");
        p1.setReason("学生实验教学消耗");
        p1.setStatus(ConsumablePlan.Status.APPROVED);

        ConsumablePlan p2 = new ConsumablePlan();
        p2.setSemester("2025春季");
        p2.setItemName("一次性乳胶手套 (盒)");
        p2.setQuantity(50);
        p2.setLaboratory("基础医学实验室");
        p2.setApplicant("李老师");
        p2.setReason("常规防护需求");
        p2.setStatus(ConsumablePlan.Status.PENDING);

        planRepository.saveAll(Arrays.asList(p1, p2));

        // 3. Seed Consumable Usage
        ConsumableUsage u1 = new ConsumableUsage();
        u1.setItemName("高硼硅烧杯 500ml");
        u1.setQuantity(20);
        u1.setLaboratory("基础化学实验室");
        u1.setUser("王同学");
        u1.setType(ConsumableUsage.Type.PLANNED);
        u1.setStatus(ConsumableUsage.Status.APPROVED);

        ConsumableUsage u2 = new ConsumableUsage();
        u2.setItemName("密封管 10ml");
        u2.setQuantity(10);
        u2.setLaboratory("生化分析实验室");
        u2.setUser("刘老师");
        u2.setType(ConsumableUsage.Type.UNPLANNED);
        u2.setReason("临时增加实验项目");
        u2.setStatus(ConsumableUsage.Status.PENDING);

        usageRepository.saveAll(Arrays.asList(u1, u2));

        // 4. Seed Maintenance Tasks
        MaintenanceTask t1 = new MaintenanceTask();
        t1.setTaskName("实验室通风橱安全检查");
        t1.setLaboratory("有机化学实验室");
        t1.setFrequency("Weekly");
        t1.setNextCheck(LocalDate.now().minusDays(1)); // 逾期
        t1.setStatus("PENDING");

        MaintenanceTask t2 = new MaintenanceTask();
        t2.setTaskName("灭火器压力效期核查");
        t2.setLaboratory("全校实验室");
        t2.setFrequency("Monthly");
        t2.setNextCheck(LocalDate.now().plusDays(5));
        t2.setStatus("PENDING");

        maintenanceRepository.saveAll(Arrays.asList(t1, t2));
    }
}
