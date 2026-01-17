package com.example.petsmall.repository;

import com.example.petsmall.entity.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory,Integer> {
}
