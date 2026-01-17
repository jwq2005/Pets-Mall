package com.example.petsmall.repository;

import com.example.petsmall.entity.ServiceCategory;
import com.example.petsmall.entity.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceItemRepository extends JpaRepository<ServiceItem,Integer> {
    List<ServiceItem> findByCategory(ServiceCategory category);
}
