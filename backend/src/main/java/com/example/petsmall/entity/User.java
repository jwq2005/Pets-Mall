package com.example.petsmall.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;
    @Column(name = "name",unique = true)
    private String name;
    @Column(name = "email")
    private String email;
    @Column(name = "contact")
    private String contact;
    @Column(name = "gender")
    private String gender;
    @Column(name = "signature")
    private String signature;
    @Column(name = "avatar",columnDefinition = "LONGTEXT")
    private String avatar;
    @Column(name = "created_time")
    private LocalDateTime createdAt;
    @Column(name = "password")
    private String password;
    @Column(name = "logged_in")
    private boolean logged;


    public User() {
    }

    public User(Integer userId, String name, String email, String contact, String gender, String signature, String avatar, LocalDateTime createdAt,String password,boolean logged) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.contact = contact;
        this.gender = gender;
        this.signature = signature;
        this.avatar = avatar;
        this.createdAt = createdAt;
        this.password = password;
        this.logged = logged;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean setLogged() {
        return logged;
    }

    public void setLogged(boolean logged) {
        this.logged = logged;
    }
}
