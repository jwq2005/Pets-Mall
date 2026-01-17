package com.example.petsmall.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "user_pet")
public class UserPet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_pet_id")
    private Integer userPetId;
    @Column(name = "name")
    private String name;
    @Column(name = "breed")
    private String breed;
    @Column(name = "gender")
    private String gender;
    @Column(name = "user_pet_photo_url",columnDefinition = "LONGTEXT")
    private String userPhotoUrl;
    @Column(name = "source")
    private String source;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "pet_id", nullable = true)
    private Pet shopPet;

    public UserPet() {
    }

    public Integer getUserPetId() {
        return userPetId;
    }

    public void setUserPetId(Integer userPetId) {
        this.userPetId = userPetId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getUserPhotoUrl() {
        return userPhotoUrl;
    }

    public void setUserPhotoUrl(String userPhotoUrl) {
        this.userPhotoUrl = userPhotoUrl;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Pet getShopPet() {
        return shopPet;
    }

    public void setShopPet(Pet shopPet) {
        this.shopPet = shopPet;
    }
}
