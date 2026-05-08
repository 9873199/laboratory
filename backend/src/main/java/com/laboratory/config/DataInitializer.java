package com.laboratory.config;

import com.laboratory.entity.*;
import com.laboratory.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CampusRepository campusRepository;

    @Autowired
    private LabRepository labRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 创建校区
        Campus campus1 = new Campus();
        campus1.setName("东校区");
        campus1.setAddress("东区路1号");
        campus1 = campusRepository.save(campus1);

        Campus campus2 = new Campus();
        campus2.setName("西校区");
        campus2.setAddress("西区路2号");
        campus2 = campusRepository.save(campus2);

        // 创建实验室
        Lab lab1 = new Lab();
        lab1.setName("计算机实验室1");
        lab1.setCampus(campus1);
        lab1.setLocation("教学楼A101");
        lab1 = labRepository.save(lab1);

        Lab lab2 = new Lab();
        lab2.setName("电子实验室1");
        lab2.setCampus(campus1);
        lab2.setLocation("教学楼A201");
        lab2 = labRepository.save(lab2);

        Lab lab3 = new Lab();
        lab3.setName("计算机实验室2");
        lab3.setCampus(campus2);
        lab3.setLocation("科学楼B101");
        lab3 = labRepository.save(lab3);

        // 创建设备
        Device device1 = new Device();
        device1.setName("投影仪");
        device1.setModel("EPSON-X100");
        device1.setTotalQuantity(5);
        device1.setRequiresApproval(false);
        device1.setStatus(DeviceStatus.NORMAL);
        device1.setLab(lab1);
        device1.setDescription("高清投影仪");
        deviceRepository.save(device1);

        Device device2 = new Device();
        device2.setName("3D打印机");
        device2.setModel("Creality-K1");
        device2.setTotalQuantity(3);
        device2.setRequiresApproval(true);
        device2.setStatus(DeviceStatus.NORMAL);
        device2.setLab(lab1);
        device2.setDescription("高精度3D打印机");
        deviceRepository.save(device2);

        Device device3 = new Device();
        device3.setName("示波器");
        device3.setModel("Tektronix-MDO3000");
        device3.setTotalQuantity(4);
        device3.setRequiresApproval(false);
        device3.setStatus(DeviceStatus.NORMAL);
        device3.setLab(lab2);
        device3.setDescription("数字示波器");
        deviceRepository.save(device3);

        Device device4 = new Device();
        device4.setName("高性能服务器");
        device4.setModel("Dell-PowerEdge");
        device4.setTotalQuantity(2);
        device4.setRequiresApproval(true);
        device4.setStatus(DeviceStatus.NORMAL);
        device4.setLab(lab3);
        device4.setDescription("高性能计算服务器");
        deviceRepository.save(device4);

        // 创建用户
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setName("管理员");
        admin.setRole(Role.ADMIN);
        admin.setEmail("admin@example.com");
        userRepository.save(admin);

        User teacher = new User();
        teacher.setUsername("teacher");
        teacher.setPassword(passwordEncoder.encode("teacher123"));
        teacher.setName("张老师");
        teacher.setRole(Role.TEACHER);
        teacher.setEmail("teacher@example.com");
        teacher.setDepartment("计算机学院");
        userRepository.save(teacher);

        User student1 = new User();
        student1.setUsername("student1");
        student1.setPassword(passwordEncoder.encode("student123"));
        student1.setName("李同学");
        student1.setRole(Role.STUDENT);
        student1.setEmail("student1@example.com");
        student1.setCampus(campus1);
        userRepository.save(student1);

        User student2 = new User();
        student2.setUsername("student2");
        student2.setPassword(passwordEncoder.encode("student123"));
        student2.setName("王同学");
        student2.setRole(Role.STUDENT);
        student2.setEmail("student2@example.com");
        student2.setCampus(campus1);
        userRepository.save(student2);
    }
}
