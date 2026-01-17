package com.example.petsmall.repository;

import com.example.petsmall.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    List<Appointment> findByUserIdOrderByAppointmentTimeDesc(Integer userId);

    List<Appointment> findByUserId(Integer userId);

    @Query("SELECT CAST(a.appointmentTime AS date), COUNT(a) " +
            "FROM Appointment a GROUP BY CAST(a.appointmentTime AS date) ORDER BY CAST(a.appointmentTime AS date)")
    List<Object[]> countAppointmentsGroupByDate();




}
