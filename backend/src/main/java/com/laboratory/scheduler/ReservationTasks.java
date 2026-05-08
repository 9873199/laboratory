package com.laboratory.scheduler;

import com.laboratory.entity.Reservation;
import com.laboratory.entity.ReservationStatus;
import com.laboratory.repository.ReservationRepository;
import com.laboratory.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReservationTasks {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private NotificationService notificationService;

    @Value("${reservation.approval-timeout-hours:24}")
    private int approvalTimeoutHours;

    @Value("${reservation.no-show-minutes:15}")
    private int noShowMinutes;

    @Scheduled(fixedRate = 60000) // 每分钟执行一次
    @Transactional
    public void processExpiredPendingReservations() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(approvalTimeoutHours);
        List<Reservation> expiredReservations = reservationRepository.findExpiredPendingReservations(cutoffTime);

        for (Reservation reservation : expiredReservations) {
            reservation.setStatus(ReservationStatus.REJECTED);
            reservation.setRejectReason("审批超时，自动拒绝");
            reservationRepository.save(reservation);

            notificationService.createNotification(
                reservation.getUser(),
                "预约审批超时",
                "您的预约（" + reservation.getDevice().getName() + "）因超时未审批已被自动拒绝"
            );
        }
    }

    @Scheduled(fixedRate = 60000) // 每分钟执行一次
    @Transactional
    public void processNoShowReservations() {
        LocalDateTime checkTime = LocalDateTime.now().minusMinutes(noShowMinutes);
        List<Reservation> noShowReservations = reservationRepository.findNoShowReservations(checkTime);

        for (Reservation reservation : noShowReservations) {
            reservation.setStatus(ReservationStatus.NO_SHOW);
            reservationRepository.save(reservation);

            // 更新用户爽约次数
            var user = reservation.getUser();
            user.setNoShowCount(user.getNoShowCount() + 1);

            // 如果爽约达到3次，禁止预约30天
            if (user.getNoShowCount() >= 3) {
                user.setBanUntil(LocalDateTime.now().plusDays(30));
                user.setNoShowCount(0);

                notificationService.createNotification(
                    user,
                    "预约限制",
                    "由于爽约次数过多，您已被限制预约30天"
                );
            } else {
                notificationService.createNotification(
                    user,
                    "爽约提醒",
                    "您有一个预约（" + reservation.getDevice().getName() + "）未签到，已记为爽约。当前爽约次数：" + user.getNoShowCount()
                );
            }
        }
    }
}
