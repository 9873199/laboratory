package com.laboratory.service;

import com.laboratory.entity.*;
import com.laboratory.repository.ReservationRepository;
import com.laboratory.repository.DeviceRepository;
import com.laboratory.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationService notificationService;

    @Value("${reservation.max-days-ahead}")
    private int maxDaysAhead;

    @Value("${reservation.time-slot-minutes}")
    private int timeSlotMinutes;

    @Value("${reservation.student-max-hours}")
    private int studentMaxHours;

    @Value("${reservation.student-max-daily-reservations}")
    private int studentMaxDailyReservations;

    @Value("${reservation.checkin-window-minutes}")
    private int checkinWindowMinutes;

    @Value("${reservation.no-show-minutes}")
    private int noShowMinutes;

    @Value("${reservation.no-show-limit}")
    private int noShowLimit;

    @Value("${reservation.ban-days}")
    private int banDays;

    @Transactional
    public Reservation createReservation(User user, Long deviceId, LocalDateTime startTime, LocalDateTime endTime) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("设备未找到"));

        if (device.getStatus() != DeviceStatus.NORMAL) {
            throw new RuntimeException("设备不可预约");
        }

        validateReservation(user, device, startTime, endTime);

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setDevice(device);
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);

        if (device.getRequiresApproval()) {
            reservation.setStatus(ReservationStatus.PENDING_APPROVAL);
        } else {
            reservation.setStatus(ReservationStatus.APPROVED);
        }

        Reservation savedReservation = reservationRepository.save(reservation);

        if (!device.getRequiresApproval()) {
            notificationService.createNotification(user, "预约成功", 
                "您的设备预约已成功：" + device.getName());
        } else {
            notificationService.createNotification(user, "预约待审批", 
                "您的设备预约已提交，等待审批：" + device.getName());
        }

        return savedReservation;
    }

    private void validateReservation(User user, Device device, LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime now = LocalDateTime.now();

        if (startTime.isBefore(now)) {
            throw new RuntimeException("预约时间不能早于当前时间");
        }

        if (startTime.isAfter(now.plusDays(maxDaysAhead))) {
            throw new RuntimeException("只能预约未来" + maxDaysAhead + "天内的时间");
        }

        if (startTime.isAfter(endTime) || startTime.isEqual(endTime)) {
            throw new RuntimeException("结束时间必须晚于开始时间");
        }

        long minutes = Duration.between(startTime, endTime).toMinutes();
        if (minutes % timeSlotMinutes != 0) {
            throw new RuntimeException("预约时长必须是" + timeSlotMinutes + "分钟的整数倍");
        }

        if (user.getRole() == Role.STUDENT) {
            if (minutes > studentMaxHours * 60) {
                throw new RuntimeException("学生单次预约时长不能超过" + studentMaxHours + "小时");
            }

            long todayCount = countTodayReservations(user.getId());
            if (todayCount >= studentMaxDailyReservations) {
                throw new RuntimeException("学生每日预约次数不能超过" + studentMaxDailyReservations + "次");
            }

            if (user.getCampus() != null && !user.getCampus().getId().equals(device.getLab().getCampus().getId())) {
                throw new RuntimeException("学生只能预约本校区的设备");
            }
        }

        List<ReservationStatus> activeStatuses = Arrays.asList(
            ReservationStatus.PENDING_APPROVAL, 
            ReservationStatus.APPROVED,
            ReservationStatus.CHECKED_IN
        );
        List<Reservation> overlapping = reservationRepository.findOverlappingReservations(
            device.getId(), startTime, endTime, activeStatuses);
        
        int usedCount = overlapping.size();
        if (usedCount >= device.getTotalQuantity()) {
            throw new RuntimeException("该时间段设备已被预约满");
        }
    }

    private long countTodayReservations(Long userId) {
        LocalDate today = LocalDate.now();
        List<Reservation> reservations = reservationRepository.findUserNonCancelledReservations(userId);
        return reservations.stream()
                .filter(r -> r.getStartTime().toLocalDate().equals(today))
                .count();
    }

    @Transactional
    public Reservation approveReservation(Long reservationId, User approver) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约未找到"));

        if (reservation.getStatus() != ReservationStatus.PENDING_APPROVAL) {
            throw new RuntimeException("预约不是待审批状态");
        }

        reservation.setStatus(ReservationStatus.APPROVED);
        reservation.setApprovedBy(approver);
        reservation.setApprovedAt(LocalDateTime.now());

        Reservation savedReservation = reservationRepository.save(reservation);

        notificationService.createNotification(reservation.getUser(), "预约已批准", 
            "您的设备预约已获批准：" + reservation.getDevice().getName());

        return savedReservation;
    }

    @Transactional
    public Reservation rejectReservation(Long reservationId, User approver, String reason) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约未找到"));

        if (reservation.getStatus() != ReservationStatus.PENDING_APPROVAL) {
            throw new RuntimeException("预约不是待审批状态");
        }

        reservation.setStatus(ReservationStatus.REJECTED);
        reservation.setRejectReason(reason);
        reservation.setApprovedBy(approver);
        reservation.setApprovedAt(LocalDateTime.now());

        Reservation savedReservation = reservationRepository.save(reservation);

        notificationService.createNotification(reservation.getUser(), "预约被拒绝", 
            "您的设备预约已被拒绝：" + reason);

        return savedReservation;
    }

    @Transactional
    public Reservation checkIn(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约未找到"));

        if (reservation.getStatus() != ReservationStatus.APPROVED) {
            throw new RuntimeException("无法签到");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime checkinWindowStart = reservation.getStartTime().minusMinutes(checkinWindowMinutes);

        if (now.isBefore(checkinWindowStart)) {
            throw new RuntimeException("签到时间未到");
        }

        if (now.isAfter(reservation.getStartTime().plusMinutes(noShowMinutes))) {
            throw new RuntimeException("已过签到时间");
        }

        reservation.setStatus(ReservationStatus.CHECKED_IN);
        reservation.setCheckedInAt(now);

        return reservationRepository.save(reservation);
    }

    @Transactional
    public void cancelReservation(Long reservationId, User user) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("预约未找到"));

        if (!reservation.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new RuntimeException("只能取消自己的预约");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED || 
            reservation.getStatus() == ReservationStatus.COMPLETED ||
            reservation.getStatus() == ReservationStatus.NO_SHOW) {
            throw new RuntimeException("此预约无法取消");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        notificationService.createNotification(reservation.getUser(), "预约已取消", 
            "您的设备预约已取消：" + reservation.getDevice().getName());
    }

    public Optional<Reservation> findById(Long id) {
        return reservationRepository.findById(id);
    }

    public List<Reservation> findByUserId(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    public List<Reservation> findPendingApprovals() {
        return reservationRepository.findByStatus(ReservationStatus.PENDING_APPROVAL);
    }

    public List<Reservation> findByDeviceId(Long deviceId) {
        return reservationRepository.findByDeviceId(deviceId);
    }
}
