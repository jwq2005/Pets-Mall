package com.example.petsmall.repository;

import com.example.petsmall.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Integer> {

    boolean existsByName(String name);

    User findByName(String name);

    List<User> findByLogged(boolean logged);

}
