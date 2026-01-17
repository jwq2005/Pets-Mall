package com.example.petsmall.controller;

import com.example.petsmall.entity.Appointment;
import com.example.petsmall.entity.Review;
import com.example.petsmall.entity.ServiceItem;
import com.example.petsmall.entity.User;
import com.example.petsmall.payload.ReviewInfoDTO;
import com.example.petsmall.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private ServiceItemRepository serviceItemRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<String> createReview(@RequestBody Review review) {
        if (review.getAppointmentId() == null || review.getUserId() == null || review.getRating() == null) {
            return ResponseEntity.badRequest().body("缺少必要信息");
        }

        reviewRepository.save(review);

        appointmentRepository.findById(review.getAppointmentId()).ifPresent(appointment -> {
            appointment.setHasReviewed(true);
            appointmentRepository.save(appointment);
        });

        return ResponseEntity.ok("评价成功");
    }

    @GetMapping("/admin")
    public List<ReviewInfoDTO> getAllReviewsForAdmin() {
        List<Review> reviews = reviewRepository.findAll();

        return reviews.stream().map(review -> {
            Appointment appointment = appointmentRepository.findById(review.getAppointmentId()).orElse(null);
            String serviceName = "未知服务";
            if (appointment != null) {
                ServiceItem service = serviceItemRepository.findById(appointment.getServiceId()).orElse(null);
                if (service != null) {
                    serviceName = service.getName();
                }
            }

            User user = userRepository.findById(review.getUserId()).orElse(null);
            String userName = (user != null) ? user.getName() : "未知用户";

            return new ReviewInfoDTO(serviceName, review.getUserId(), userName, review.getRating(), review.getComment());
        }).collect(Collectors.toList());
    }

    @GetMapping("/{appointmentId}/{userId}")
    public ResponseEntity<Review> getReviewByAppointmentAndUser(
            @PathVariable Integer appointmentId,
            @PathVariable Integer userId) {

        Review review = reviewRepository.findByAppointmentIdAndUserId(appointmentId, userId);
        if (review == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(review);
    }
}

