package com.example.petsmall.repository;

import com.example.petsmall.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ShopRepository extends JpaRepository<Shop, Integer> {
    List<Shop> findByCategory(String category);

    @Query("SELECT s.name AS productName, SUM(o.quantity) AS totalSold " +
            "FROM Order o JOIN o.shop s " +
            "GROUP BY s.name " +
            "ORDER BY totalSold DESC")
    List<Object[]> findHotProducts();
}