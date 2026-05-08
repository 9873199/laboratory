package com.laboratory.repository;

import com.laboratory.entity.Lab;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabRepository extends JpaRepository<Lab, Long> {
    @Query("SELECT l FROM Lab l WHERE l.campus.id = :campusId")
    List<Lab> findByCampusId(@Param("campusId") Long campusId);
}
