package com.laboratory.controller;

import com.laboratory.entity.Campus;
import com.laboratory.entity.Role;
import com.laboratory.entity.User;
import com.laboratory.service.CampusService;
import com.laboratory.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campuses")
@CrossOrigin(origins = "*")
public class CampusController {

    @Autowired
    private CampusService campusService;

    @Autowired
    private UserService userService;

    @Autowired
    private com.laboratory.service.LabService labService;

    @GetMapping
    public ResponseEntity<List<Campus>> getAllCampuses() {
        return ResponseEntity.ok(campusService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Campus> getCampusById(@PathVariable Long id) {
        return campusService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/labs")
    public ResponseEntity<List<com.laboratory.entity.Lab>> getLabsByCampus(@PathVariable Long id) {
        return ResponseEntity.ok(labService.findByCampusId(id));
    }

    @PostMapping
    public ResponseEntity<?> createCampus(@RequestBody Campus campus, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }
        return ResponseEntity.ok(campusService.save(campus));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCampus(@PathVariable Long id, @RequestBody Campus campus, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }
        campus.setId(id);
        return ResponseEntity.ok(campusService.save(campus));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCampus(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }
        campusService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
