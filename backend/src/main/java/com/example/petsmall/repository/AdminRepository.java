package com.example.petsmall.repository;

import com.example.petsmall.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Integer> {
    Optional<Admin> findByAdminNameAndPassword(String username, String password);
}
