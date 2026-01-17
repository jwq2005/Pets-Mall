package com.example.petsmall.payload;

import com.example.petsmall.entity.Appointment;

import java.time.LocalDateTime;

public class AppointmentDTO {
    private Integer appointmentId;
    private String userName;
    private String petName;
    private String serviceName;
    private LocalDateTime appointmentTime;
    private String status;
    private LocalDateTime createdTime;
    private Boolean hasReviewed;


    public AppointmentDTO() {
    }

    public AppointmentDTO(Appointment appointment) {
        this.appointmentId = appointment.getAppointmentId();
        this.userName = appointment.getUser() != null ? appointment.getUser().getName() : null;
        this.petName = appointment.getPet() != null ? appointment.getPet().getName() : null;
        this.serviceName = appointment.getService() != null ? appointment.getService().getName() : null;
        this.appointmentTime = appointment.getAppointmentTime();
        this.status = appointment.getStatus();
        this.createdTime = appointment.getCreatedTime();
        this.hasReviewed = appointment.getHasReviewed();
    }



    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalDateTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public Boolean getHasReviewed() {
        return hasReviewed;
    }

    public void setHasReviewed(Boolean hasReviewed) {
        this.hasReviewed = hasReviewed;
    }
}
