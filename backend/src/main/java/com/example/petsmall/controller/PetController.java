package com.example.petsmall.controller;

import com.example.petsmall.entity.Pet;
import com.example.petsmall.entity.User;
import com.example.petsmall.repository.PetRepository;
import com.example.petsmall.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pets")
@CrossOrigin(origins = "*")
public class PetController {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<Pet>> getAllPets() {
        List<Pet> pets = petRepository.findAll();
        return ResponseEntity.ok(pets);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pet> getPetById(@PathVariable Integer id) {
        return petRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<Pet> addPet(@RequestBody Pet pet) {
        pet.setCreatedTime(LocalDateTime.now());
        Pet savedPet = petRepository.save(pet);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedPet);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePet(@PathVariable Integer id, @RequestBody Pet petDetails) {
        Optional<Pet> petOpt = petRepository.findById(id);
        if (petOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("宠物不存在");
        }
        Pet pet = petOpt.get();
        pet.setName(petDetails.getName());
        pet.setType(petDetails.getType());
        pet.setPrice(petDetails.getPrice());
        pet.setIsSold(petDetails.getIsSold());
        pet.setPhotoUrl(petDetails.getPhotoUrl());
        pet.setGender(petDetails.getGender());
        pet.setBreed(petDetails.getBreed());
        Pet updatedPet = petRepository.save(pet);
        return ResponseEntity.ok(updatedPet);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePet(@PathVariable Integer id) {
        if (!petRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("宠物不存在");
        }
        petRepository.deleteById(id);
        return ResponseEntity.ok("删除成功");
    }

    @PostMapping("/buy")
    public ResponseEntity<?> buyPet(@RequestParam Integer petId, @RequestParam Integer userId) {
        Optional<Pet> petOpt = petRepository.findById(petId);
        Optional<User> userOpt = userRepository.findById(userId);

        if (petOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("宠物不存在");
        }

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
        }

        Pet pet = petOpt.get();
        if (Boolean.TRUE.equals(pet.getIsSold())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("该宠物已售出");
        }

        pet.setIsSold(true);
        pet.setUser(userOpt.get());
        petRepository.save(pet);

        return ResponseEntity.ok("购买成功");
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Pet>> getUserPets(@PathVariable Integer userId) {
        List<Pet> pets = petRepository.findByUserUserId(userId);
        return ResponseEntity.ok(pets);
    }

    @GetMapping("/stats/breed")
    public ResponseEntity<Map<String, Map<String, Object>>> getPetBreedStats() {
        List<Pet> allPets = petRepository.findAll();

        Map<String, Map<String, Object>> result = allPets.stream()
                .collect(Collectors.groupingBy(
                        Pet::getBreed,
                        Collectors.collectingAndThen(Collectors.toList(), list -> {
                            long count = list.size();
                            List<String> types = list.stream()
                                    .map(Pet::getType)
                                    .distinct()
                                    .collect(Collectors.toList());
                            return Map.of(
                                    "count", count,
                                    "types", types
                            );
                        })
                ));

        return ResponseEntity.ok(result);
    }
}


