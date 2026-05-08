package com.laboratory.service;

import com.laboratory.entity.Lab;
import com.laboratory.repository.LabRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LabService {

    @Autowired
    private LabRepository labRepository;

    public Lab save(Lab lab) {
        return labRepository.save(lab);
    }

    public Optional<Lab> findById(Long id) {
        return labRepository.findById(id);
    }

    public List<Lab> findAll() {
        return labRepository.findAll();
    }

    public List<Lab> findByCampusId(Long campusId) {
        return labRepository.findByCampusId(campusId);
    }

    public void deleteById(Long id) {
        labRepository.deleteById(id);
    }
}
