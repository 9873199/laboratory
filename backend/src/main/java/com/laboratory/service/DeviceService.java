package com.laboratory.service;

import com.laboratory.entity.Device;
import com.laboratory.entity.DeviceStatus;
import com.laboratory.entity.Reservation;
import com.laboratory.entity.ReservationStatus;
import com.laboratory.repository.DeviceRepository;
import com.laboratory.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DeviceService {

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private NotificationService notificationService;

    public Device save(Device device) {
        return deviceRepository.save(device);
    }

    public Optional<Device> findById(Long id) {
        return deviceRepository.findById(id);
    }

    public List<Device> findAll() {
        return deviceRepository.findAll();
    }

    public List<Device> findByCampusId(Long campusId) {
        return deviceRepository.findByCampusId(campusId);
    }

    public List<Device> findByLabId(Long labId) {
        return deviceRepository.findByLabId(labId);
    }

    @Transactional
    public Device updateStatus(Long deviceId, DeviceStatus status) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("Device not found"));
        
        DeviceStatus oldStatus = device.getStatus();
        device.setStatus(status);
        Device savedDevice = deviceRepository.save(device);

        if (status == DeviceStatus.REPAIRING && oldStatus != DeviceStatus.REPAIRING) {
            cancelFutureReservations(device);
        }

        return savedDevice;
    }

    private void cancelFutureReservations(Device device) {
        List<Reservation> futureReservations = reservationRepository.findByDeviceIdAndStatusAndStartTimeAfter(
                device.getId(), ReservationStatus.APPROVED, LocalDateTime.now());
        
        for (Reservation reservation : futureReservations) {
            reservation.setStatus(ReservationStatus.CANCELLED);
            reservationRepository.save(reservation);
            
            notificationService.createNotification(reservation.getUser(), "预约已取消",
                "由于设备维修，您的预约已被取消：" + device.getName());
        }
    }

    public void deleteById(Long id) {
        deviceRepository.deleteById(id);
    }
}
