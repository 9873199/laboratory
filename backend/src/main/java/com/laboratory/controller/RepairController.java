package com.laboratory.controller;

import com.laboratory.entity.Repair;
import com.laboratory.entity.Role;
import com.laboratory.entity.User;
import com.laboratory.service.RepairService;
import com.laboratory.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repairs")
@CrossOrigin(origins = "*")
public class RepairController {

    @Autowired
    private RepairService repairService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<?> getAllRepairs(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("用户未找到");
        }
        if (user.getRole() == Role.ADMIN) {
            return ResponseEntity.ok(repairService.findAll());
        } else {
            return ResponseEntity.ok(repairService.findByReporterId(user.getId()));
        }
    }

    @GetMapping("/unresolved")
    public ResponseEntity<?> getUnresolvedRepairs(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权访问");
        }
        return ResponseEntity.ok(repairService.findUnresolved());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Repair> getRepairById(@PathVariable Long id) {
        return repairService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createRepair(@RequestBody Map<String, String> body, Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName()).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户未找到");
            }
            Long deviceId = Long.parseLong(body.get("deviceId"));
            String problemDescription = body.get("problemDescription");
            String photoUrl = body.get("photoUrl");
            Repair repair = repairService.createRepair(user, deviceId, problemDescription, photoUrl);
            return ResponseEntity.ok(repair);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<?> resolveRepair(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName()).orElse(null);
            if (user == null || user.getRole() != Role.ADMIN) {
                return ResponseEntity.status(403).body("无权操作");
            }
            String resolution = body.get("resolution");
            Repair repair = repairService.resolveRepair(id, user, resolution);
            return ResponseEntity.ok(repair);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRepair(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }
        repairService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
