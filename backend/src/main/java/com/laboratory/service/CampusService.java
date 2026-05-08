package com.laboratory.service;

import com.laboratory.entity.Campus;
import com.laboratory.repository.CampusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CampusService {

    @Autowired
    private CampusRepository campusRepository;

    public Campus save(Campus campus) {
        return campusRepository.save(campus);
    }

    public Optional<Campus> findById(Long id) {
        return campusRepository.findById(id);
    }

    public List<Campus> findAll() {
        return campusRepository.findAll();
    }

    public void deleteById(Long id) {
        campusRepository.deleteById(id);
    }
}
