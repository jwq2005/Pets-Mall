package com.example.petsmall.payload;

import com.example.petsmall.entity.Appointment;
import com.example.petsmall.repository.AppointmentRepository;
import com.example.petsmall.repository.PetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    private final PetRepository petRepository;
    private final AppointmentRepository repository;

    @Autowired
    public AppointmentService(AppointmentRepository repository, PetRepository petRepository) {
        this.repository = repository;
        this.petRepository = petRepository;
    }

    public Appointment createAppointment(Appointment appointment) {
        appointment.setCreatedTime(LocalDateTime.now());
        appointment.setStatus("已预约");

        return repository.save(appointment);
    }

    public List<Appointment> getAppointmentsByUserId(Integer userId) {
        return repository.findByUserIdOrderByAppointmentTimeDesc(userId);
    }

}
