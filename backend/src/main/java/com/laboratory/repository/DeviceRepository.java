package com.laboratory.repository;

import com.laboratory.entity.Device;
import com.laboratory.entity.DeviceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {
    @Query("SELECT d FROM Device d WHERE d.lab.id = :labId")
    List<Device> findByLabId(@Param("labId") Long labId);
    List<Device> findByStatus(DeviceStatus status);
    @Query("SELECT d FROM Device d WHERE d.lab.campus.id = :campusId")
    List<Device> findByCampusId(@Param("campusId") Long campusId);
    List<Device> findByRequiresApprovalTrue();
}
