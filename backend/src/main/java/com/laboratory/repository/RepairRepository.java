package com.laboratory.repository;

import com.laboratory.entity.Repair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairRepository extends JpaRepository<Repair, Long> {
    List<Repair> findByDeviceId(Long deviceId);
    List<Repair> findByReporterId(Long reporterId);
    List<Repair> findByResolvedFalse();
    List<Repair> findAll();
}
