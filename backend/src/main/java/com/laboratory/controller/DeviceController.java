package com.laboratory.controller;

import com.laboratory.dto.CreateDeviceRequest;
import com.laboratory.entity.Device;
import com.laboratory.entity.DeviceStatus;
import com.laboratory.entity.Lab;
import com.laboratory.entity.Role;
import com.laboratory.entity.User;
import com.laboratory.service.DeviceService;
import com.laboratory.service.LabService;
import com.laboratory.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/devices")
@CrossOrigin(origins = "*")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserService userService;

    @Autowired
    private LabService labService;

    @GetMapping
    public ResponseEntity<List<Device>> getAllDevices() {
        return ResponseEntity.ok(deviceService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Device> getDeviceById(@PathVariable Long id) {
        return deviceService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/campus/{campusId}")
    public ResponseEntity<List<Device>> getDevicesByCampus(@PathVariable Long campusId) {
        return ResponseEntity.ok(deviceService.findByCampusId(campusId));
    }

    @GetMapping("/lab/{labId}")
    public ResponseEntity<List<Device>> getDevicesByLab(@PathVariable Long labId) {
        return ResponseEntity.ok(deviceService.findByLabId(labId));
    }

    @PostMapping
    public ResponseEntity<?> createDevice(@RequestBody CreateDeviceRequest request, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }
        
        Lab lab = labService.findById(request.getLabId())
                .orElseThrow(() -> new RuntimeException("实验室不存在"));
        
        Device device = new Device();
        device.setName(request.getName());
        device.setModel(request.getModel());
        device.setTotalQuantity(request.getTotalQuantity());
        device.setRequiresApproval(request.getRequiresApproval() != null ? request.getRequiresApproval() : false);
        device.setDescription(request.getDescription());
        device.setLab(lab);
        
        if (request.getStatus() != null) {
            try {
                device.setStatus(DeviceStatus.valueOf(request.getStatus()));
            } catch (Exception e) {
                device.setStatus(DeviceStatus.NORMAL);
            }
        } else {
            device.setStatus(DeviceStatus.NORMAL);
        }

        return ResponseEntity.ok(deviceService.save(device));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDevice(@PathVariable Long id, @RequestBody Device device, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }

        device.setId(id);
        return ResponseEntity.ok(deviceService.save(device));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateDeviceStatus(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }

        try {
            DeviceStatus status = DeviceStatus.valueOf(body.get("status"));
            return ResponseEntity.ok(deviceService.updateStatus(id, status));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("无效的状态");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDevice(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }

        deviceService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
