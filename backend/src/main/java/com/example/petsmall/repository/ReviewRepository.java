package com.example.petsmall.repository;

import com.example.petsmall.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    Review findByAppointmentIdAndUserId(Integer appointmentId, Integer userId);
}
