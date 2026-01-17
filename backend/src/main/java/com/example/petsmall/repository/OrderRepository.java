package com.example.petsmall.repository;

import com.example.petsmall.entity.Order;
import com.example.petsmall.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    List<Order> findByUser(User user);

    List<Order> findByUserUserId(Integer userId);

}

