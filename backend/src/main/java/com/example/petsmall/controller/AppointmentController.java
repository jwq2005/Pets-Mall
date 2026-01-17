package com.example.petsmall.controller;

import com.example.petsmall.entity.Appointment;
import com.example.petsmall.payload.AppointmentDTO;
import com.example.petsmall.payload.AppointmentService;
import com.example.petsmall.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService service;

    @Autowired
    private AppointmentRepository appointmentRepository;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @PostMapping
    public Appointment createAppointment(@RequestBody Appointment appointment) {
        return service.createAppointment(appointment);
    }

    @GetMapping("/user/{userId}")
    public List<AppointmentDTO> getAppointmentsByUser(@PathVariable Integer userId) {
        List<Appointment> appointments = service.getAppointmentsByUserId(userId);
        List<AppointmentDTO> dtos = new ArrayList<>();
        for (Appointment a : appointments) {
            AppointmentDTO dto = new AppointmentDTO();
            dto.setAppointmentId(a.getAppointmentId());
            dto.setUserName(a.getUser().getName());
            dto.setPetName(a.getPet().getName());
            dto.setServiceName(a.getService().getName());
            dto.setAppointmentTime(a.getAppointmentTime());
            dto.setStatus(a.getStatus());
            dto.setCreatedTime(a.getCreatedTime());
            dto.setHasReviewed(a.getHasReviewed());
            dtos.add(dto);
        }
        return dtos;
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable Integer id) {
        Optional<Appointment> optional = appointmentRepository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Appointment appointment = optional.get();
        appointment.setStatus("已取消");
        appointmentRepository.save(appointment);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/admin/all")
    public List<AppointmentDTO> getAllAppointmentsForAdmin() {
        List<Appointment> appointments = appointmentRepository.findAll();
        List<AppointmentDTO> result = new ArrayList<>();

        for (Appointment a : appointments) {
            AppointmentDTO dto = new AppointmentDTO();
            dto.setAppointmentId(a.getAppointmentId());
            dto.setUserName(a.getUser().getName());
            dto.setPetName(a.getPet().getName());
            dto.setServiceName(a.getService().getName());
            dto.setAppointmentTime(a.getAppointmentTime());
            dto.setStatus(a.getStatus());
            dto.setCreatedTime(a.getCreatedTime());
            dto.setHasReviewed(a.getHasReviewed());
            result.add(dto);
        }

        return result;
    }

    @PutMapping("/admin/update-status/{id}")
    public ResponseEntity<String> updateStatus(@PathVariable Integer id, @RequestParam String status) {
        Optional<Appointment> optional = appointmentRepository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Appointment a = optional.get();
        if ("已取消".equals(a.getStatus())) {
            return ResponseEntity.badRequest().body("已取消的预约无法修改");
        }

        a.setStatus(status);
        appointmentRepository.save(a);
        return ResponseEntity.ok("状态更新成功");
    }

    @GetMapping("/admin/count-by-date")
    public Map<String, Long> getAppointmentCountByDate() {
        List<Object[]> results = appointmentRepository.countAppointmentsGroupByDate();

        Map<String, Long> counts = new LinkedHashMap<>();
        for (Object[] row : results) {
            String dateStr = row[0].toString();
            Long count = (Long) row[1];
            counts.put(dateStr, count);
        }
        return counts;
    }

}
