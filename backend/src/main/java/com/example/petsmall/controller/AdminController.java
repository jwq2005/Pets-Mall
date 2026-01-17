package com.example.petsmall.controller;

import com.example.petsmall.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private AdminRepository adminRepository;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> data) {
        String adminname = data.get("adminname");
        String password = data.get("password");

        Map<String, Object> result = new HashMap<>();
        adminRepository.findByAdminNameAndPassword(adminname, password).ifPresentOrElse(admin -> {
            result.put("code", 0);
            result.put("msg", "登录成功");
            result.put("data", admin);
        }, () -> {
            result.put("code", 1);
            result.put("msg", "用户名或密码错误");
        });

        return result;
    }
}
