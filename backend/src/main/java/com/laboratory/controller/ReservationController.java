package com.laboratory.controller;

import com.laboratory.dto.ReservationRequest;
import com.laboratory.entity.Reservation;
import com.laboratory.entity.Role;
import com.laboratory.entity.User;
import com.laboratory.service.ReservationService;
import com.laboratory.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<?> createReservation(
            @RequestBody ReservationRequest request,
            Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName()).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户未找到");
            }
            Reservation reservation = reservationService.createReservation(
                user,
                request.getDeviceId(),
                request.getStartTime(),
                request.getEndTime()
            );
            return ResponseEntity.ok(reservation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyReservations(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("用户未找到");
        }
        return ResponseEntity.ok(reservationService.findByUserId(user.getId()));
    }

    @GetMapping("/pending")
    public ResponseEntity<?> getPendingReservations(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("用户未找到");
        }
        if (user.getRole() != Role.TEACHER && user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权访问");
        }
        return ResponseEntity.ok(reservationService.findPendingApprovals());
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approveReservation(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName()).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户未找到");
            }
            if (user.getRole() != Role.TEACHER && user.getRole() != Role.ADMIN) {
                return ResponseEntity.status(403).body("无权操作");
            }
            Reservation reservation = reservationService.approveReservation(id, user);
            return ResponseEntity.ok(reservation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> rejectReservation(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName()).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户未找到");
            }
            if (user.getRole() != Role.TEACHER && user.getRole() != Role.ADMIN) {
                return ResponseEntity.status(403).body("无权操作");
            }
            String reason = body.getOrDefault("reason", "");
            Reservation reservation = reservationService.rejectReservation(id, user, reason);
            return ResponseEntity.ok(reservation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/checkin")
    public ResponseEntity<?> checkIn(@PathVariable Long id) {
        try {
            Reservation reservation = reservationService.checkIn(id);
            return ResponseEntity.ok(reservation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelReservation(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName()).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户未找到");
            }
            reservationService.cancelReservation(id, user);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/device/{deviceId}")
    public ResponseEntity<?> getDeviceReservations(@PathVariable Long deviceId) {
        return ResponseEntity.ok(reservationService.findByDeviceId(deviceId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getReservation(@PathVariable Long id) {
        return reservationService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
