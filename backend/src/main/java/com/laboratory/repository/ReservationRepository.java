package com.laboratory.repository;

import com.laboratory.entity.Reservation;
import com.laboratory.entity.ReservationStatus;
import com.laboratory.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByDeviceId(Long deviceId);
    List<Reservation> findByStatus(ReservationStatus status);
    List<Reservation> findByUserIdAndStatus(Long userId, ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.device.id = :deviceId AND r.status IN (:statuses) AND " +
           "((r.startTime < :endTime) AND (r.endTime > :startTime))")
    List<Reservation> findOverlappingReservations(
            @Param("deviceId") Long deviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("statuses") List<ReservationStatus> statuses);

    @Query("SELECT r FROM Reservation r WHERE r.user.id = :userId AND r.status NOT IN ('CANCELLED', 'REJECTED')")
    List<Reservation> findUserNonCancelledReservations(@Param("userId") Long userId);

    @Query("SELECT r FROM Reservation r WHERE r.status = 'PENDING_APPROVAL' AND " +
           "r.createdAt < :beforeTime")
    List<Reservation> findExpiredPendingReservations(@Param("beforeTime") LocalDateTime beforeTime);

    @Query("SELECT r FROM Reservation r WHERE r.status = 'APPROVED' AND " +
           "r.startTime < :checkTime AND r.checkedInAt IS NULL")
    List<Reservation> findNoShowReservations(@Param("checkTime") LocalDateTime checkTime);

    List<Reservation> findByDeviceIdAndStatusAndStartTimeAfter(Long deviceId, ReservationStatus status, LocalDateTime afterTime);
}
