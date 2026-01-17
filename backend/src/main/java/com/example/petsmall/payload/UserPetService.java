package com.example.petsmall.payload;

import com.example.petsmall.entity.UserPet;
import com.example.petsmall.repository.UserPetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserPetService {

    @Autowired
    private UserPetRepository userPetRepository;

    public boolean deleteById(Integer userPetId) {
        if (userPetRepository.existsById(userPetId)) {
            userPetRepository.deleteById(userPetId);
            return true;
        } else {
            return false;
        }
    }

    public Optional<UserPet> findByUserPetId(Integer userPetId) {
        return userPetRepository.findById(userPetId);
    }

    public void save(UserPet pet) {
        userPetRepository.save(pet);
    }
}

