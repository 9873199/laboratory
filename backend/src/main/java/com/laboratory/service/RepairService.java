package com.laboratory.service;

import com.laboratory.entity.*;
import com.laboratory.repository.RepairRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RepairService {

    @Autowired
    private RepairRepository repairRepository;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private NotificationService notificationService;

    @Transactional
    public Repair createRepair(User reporter, Long deviceId, String problemDescription, String photoUrl) {
        Device device = deviceService.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("设备未找到"));

        Repair repair = new Repair();
        repair.setDevice(device);
        repair.setReporter(reporter);
        repair.setProblemDescription(problemDescription);
        repair.setPhotoUrl(photoUrl);
        repair.setResolved(false);

        Repair savedRepair = repairRepository.save(repair);

        // 将设备状态设置为维修中
        deviceService.updateStatus(deviceId, DeviceStatus.REPAIRING);

        return savedRepair;
    }

    @Transactional
    public Repair resolveRepair(Long repairId, User resolver, String resolution) {
        Repair repair = repairRepository.findById(repairId)
                .orElseThrow(() -> new RuntimeException("报修未找到"));

        repair.setResolved(true);
        repair.setResolution(resolution);
        repair.setResolvedBy(resolver);
        repair.setResolvedAt(LocalDateTime.now());

        Repair savedRepair = repairRepository.save(repair);

        // 将设备状态设置为正常
        deviceService.updateStatus(repair.getDevice().getId(), DeviceStatus.NORMAL);

        notificationService.createNotification(repair.getReporter(), "报修已处理",
                "您的报修请求已处理：" + repair.getDevice().getName());

        return savedRepair;
    }

    public Optional<Repair> findById(Long id) {
        return repairRepository.findById(id);
    }

    public List<Repair> findAll() {
        return repairRepository.findAll();
    }

    public List<Repair> findUnresolved() {
        return repairRepository.findByResolvedFalse();
    }

    public List<Repair> findByReporterId(Long reporterId) {
        return repairRepository.findByReporterId(reporterId);
    }

    public void deleteById(Long id) {
        repairRepository.deleteById(id);
    }
}
