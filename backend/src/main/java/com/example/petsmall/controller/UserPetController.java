package com.example.petsmall.controller;

import com.example.petsmall.entity.Pet;
import com.example.petsmall.entity.User;
import com.example.petsmall.entity.UserPet;
import com.example.petsmall.repository.PetRepository;
import com.example.petsmall.repository.UserPetRepository;
import com.example.petsmall.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/user_pets")
@CrossOrigin(origins = "*")
public class UserPetController {

    @Autowired
    private UserPetRepository userPetRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PetRepository petRepository;

    @GetMapping("/{userId}")
    public List<UserPet> getPetsByUserId(@PathVariable Integer userId) {
        List<UserPet> pets = userPetRepository.findByUserUserId(userId);
        System.out.println("查询userId=" + userId + "的宠物数量：" + pets.size());
        return pets;
    }


    @PostMapping("/buy")
    public ResponseEntity<?> buyPet(@RequestParam Integer userId, @RequestParam Integer petId) {
        Optional<User> userOpt = userRepository.findById(userId);
        Optional<Pet> petOpt = petRepository.findById(petId);

        if (userOpt.isEmpty() || petOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("用户或宠物不存在");
        }

        Pet pet = petOpt.get();
        if (pet.getIsSold() != null && pet.getIsSold()) {
            return ResponseEntity.badRequest().body("宠物已售出");
        }

        User user = userOpt.get();

        pet.setIsSold(true);
        petRepository.save(pet);

        UserPet userPet = new UserPet();
        userPet.setUser(user);
        userPet.setShopPet(pet);
        userPet.setName(pet.getName());
        userPet.setBreed(pet.getBreed());
        userPet.setGender(pet.getGender());
        userPet.setUserPhotoUrl(pet.getPhotoUrl());
        userPet.setSource("shop");

        UserPet saved = userPetRepository.save(userPet);
        return ResponseEntity.ok(saved);
    }



}
