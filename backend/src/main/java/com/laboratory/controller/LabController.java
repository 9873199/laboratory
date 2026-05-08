package com.laboratory.controller;

import com.laboratory.dto.CreateLabRequest;
import com.laboratory.entity.Campus;
import com.laboratory.entity.Lab;
import com.laboratory.entity.Role;
import com.laboratory.entity.User;
import com.laboratory.service.CampusService;
import com.laboratory.service.LabService;
import com.laboratory.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/labs")
@CrossOrigin(origins = "*")
public class LabController {

    @Autowired
    private LabService labService;

    @Autowired
    private UserService userService;

    @Autowired
    private CampusService campusService;

    @GetMapping
    public ResponseEntity<List<Lab>> getAllLabs() {
        return ResponseEntity.ok(labService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lab> getLabById(@PathVariable Long id) {
        return labService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/campus/{campusId}")
    public ResponseEntity<List<Lab>> getLabsByCampus(@PathVariable Long campusId) {
        return ResponseEntity.ok(labService.findByCampusId(campusId));
    }

    @PostMapping
    public ResponseEntity<?> createLab(@RequestBody CreateLabRequest request, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }
        
        Campus campus = campusService.findById(request.getCampusId())
                .orElseThrow(() -> new RuntimeException("校区不存在"));
        
        Lab lab = new Lab();
        lab.setName(request.getName());
        lab.setLocation(request.getLocation());
        lab.setDescription(request.getDescription());
        lab.setCampus(campus);
        
        return ResponseEntity.ok(labService.save(lab));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateLab(@PathVariable Long id, @RequestBody Lab lab, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }
        lab.setId(id);
        return ResponseEntity.ok(labService.save(lab));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLab(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName()).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }
        labService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
