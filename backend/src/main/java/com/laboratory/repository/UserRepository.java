package com.laboratory.repository;

import com.laboratory.entity.User;
import com.laboratory.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    List<User> findByRole(Role role);
    List<User> findByCampusId(Long campusId);
    List<User> findByDepartment(String department);
    boolean existsByUsername(String username);
}
