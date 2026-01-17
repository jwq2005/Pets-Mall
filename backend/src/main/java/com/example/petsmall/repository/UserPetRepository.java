package com.example.petsmall.repository;

import com.example.petsmall.entity.User;
import com.example.petsmall.entity.UserPet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserPetRepository extends JpaRepository<UserPet, Integer> {
    List<UserPet> findByUser(User user);

    List<UserPet> findByUserUserId(Integer userId);

    Optional<UserPet> findByUserPetId(Integer userPetId);
}

