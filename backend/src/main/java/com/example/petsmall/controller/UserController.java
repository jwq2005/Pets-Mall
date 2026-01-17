package com.example.petsmall.controller;

import com.example.petsmall.entity.Pet;
import com.example.petsmall.entity.User;
import com.example.petsmall.entity.UserPet;
import com.example.petsmall.repository.PetRepository;
import com.example.petsmall.repository.UserRepository;
import com.example.petsmall.repository.UserPetRepository;
import com.example.petsmall.payload.UserPetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.petsmall.payload.LoginResponse;
import com.example.petsmall.payload.LoginRequest;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserPetRepository userPetRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private UserPetService userPetService;

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable("id") int id) {
        return userRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@PathVariable("id") int id, @RequestBody User updatedUser) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setName(updatedUser.getName());
                    user.setEmail(updatedUser.getEmail());
                    user.setContact(updatedUser.getContact());
                    user.setGender(updatedUser.getGender());
                    user.setSignature(updatedUser.getSignature());
                    user.setAvatar(updatedUser.getAvatar());
                    user.setPassword(updatedUser.getPassword());
                    userRepository.save(user);
                    return ResponseEntity.ok("更新成功");
                }).orElse(ResponseEntity.status(404).body("用户不存在"));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerUser(@RequestBody User newUser) {
        if (userRepository.existsByName(newUser.getName())) {
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse(false, "用户名已存在，请更换"));
        }
        userRepository.save(newUser);
        return ResponseEntity.ok(new ApiResponse(true, "注册成功"));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@RequestBody LoginRequest loginRequest) {
        User user = userRepository.findByName(loginRequest.getName());

        if (user == null) {
            return ResponseEntity.ok(new LoginResponse(false, "用户不存在，请先注册", null));
        }

        if (!user.getPassword().equals(loginRequest.getPassword())) {
            return ResponseEntity.ok(new LoginResponse(false, "用户名与密码不一致", null));
        }

        user.setLogged(true);
        userRepository.save(user);

        return ResponseEntity.ok(new LoginResponse(true, "登录成功", user));
    }

    @PostMapping("/logout/{userId}")
    public ResponseEntity<?> logoutUser(@PathVariable Integer userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "用户不存在"));
        }
        user.setLogged(false);
        userRepository.save(user);
        return ResponseEntity.ok(new ApiResponse(true, "退出登录成功"));
    }

    @GetMapping("/current")
    public ResponseEntity<?> getCurrentLoggedInUser() {
        List<User> loggedInUsers = userRepository.findByLogged(true);
        if (loggedInUsers.isEmpty()) {
            return ResponseEntity.status(401).body(new ApiResponse(false, "未登录，请先登录"));
        }
        return ResponseEntity.ok(loggedInUsers.get(0));
    }

    @PostMapping("/logoutAll")
    public ResponseEntity<String> logoutAllUsers() {
        List<User> users = userRepository.findByLogged(true);
        for (User user : users) {
            user.setLogged(false);
        }
        userRepository.saveAll(users);
        return ResponseEntity.ok("所有用户已标记为未登录");
    }

    @GetMapping("logged-in")
    public Map<String, Object> isAnyUserLoggedIn() {
        Map<String, Object> result = new HashMap<>();

        List<User> loggedUsers = userRepository.findByLogged(true);

        if (!loggedUsers.isEmpty()) {
            User user = loggedUsers.get(0);
            result.put("loggedIn", true);
            result.put("userId", user.getUserId());
        } else {
            result.put("loggedIn", false);
        }

        return result;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getUserPets() {
        List<User> users = userRepository.findByLogged(true);
        if (users.isEmpty()) return ResponseEntity.status(401).build();

        User user = users.get(0);
        List<UserPet> pets = userPetRepository.findByUser(user);

        List<Map<String, Object>> result = pets.stream().map(up -> {
            Map<String, Object> petMap = new HashMap<>();
            petMap.put("userPetId", up.getUserPetId());
            petMap.put("name", up.getName());
            petMap.put("breed", up.getBreed());
            petMap.put("gender", up.getGender());
            petMap.put("source", up.getSource());

            String photoUrl;
            if ("shop".equalsIgnoreCase(up.getSource()) && up.getShopPet() != null) {
                photoUrl = up.getShopPet().getPhotoUrl();
            } else {
                photoUrl = up.getUserPhotoUrl();
            }
            petMap.put("photoUrl", photoUrl);

            return petMap;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }


    @PostMapping("/buy/{petId}")
    public ResponseEntity<String> buyPet(@PathVariable Integer petId) {
        List<User> users = userRepository.findByLogged(true);
        if (users.isEmpty()) return ResponseEntity.status(401).body("未登录");

        Pet pet = petRepository.findById(Math.toIntExact(Long.valueOf(petId))).orElse(null);
        if (pet == null || Boolean.TRUE.equals(pet.getIsSold())) {
            return ResponseEntity.status(409).body("该宠物不存在或已售出");
        }

        pet.setIsSold(true);
        petRepository.save(pet);

        UserPet up = new UserPet();
        up.setName(pet.getName());
        up.setBreed(pet.getType());
        up.setGender(pet.getGender());

        up.setSource("shop");
        up.setUser(users.get(0));
        up.setShopPet(pet);
        up.setUserPhotoUrl(pet.getPhotoUrl());

        UserPet newPet = new UserPet();
        newPet.setSource("user");
        newPet.setUserPhotoUrl(null);

        userPetRepository.save(up);
        return ResponseEntity.ok("购买成功");
    }

    @PostMapping("/add")
    public ResponseEntity<String> addManualPet(@RequestBody UserPet userPet) {
        List<User> users = userRepository.findByLogged(true);
        if (users.isEmpty()) {
            return ResponseEntity.status(401).body("未登录");
        }

        User currentUser = users.get(0);

        userPet.setSource("manual");
        userPet.setUser(currentUser);
        userPet.setShopPet(null);

        userPetRepository.save(userPet);
        return ResponseEntity.ok("添加成功");
    }


    @DeleteMapping("/pet/{petUserId}")
    public ResponseEntity<?> deleteUserPet(@PathVariable Integer petUserId) {
        userPetService.deleteById(petUserId);

        return ResponseEntity.ok("删除成功");
    }


    @RequestMapping(value = "/pet/{userPetId}/photo", method = RequestMethod.PUT)
    public ResponseEntity<?> updatePetPhoto(@PathVariable Integer userPetId, @RequestBody Map<String, String> body) {
        String photoUrl = body.get("userPetPhotoUrl");

        Optional<UserPet> optionalPet = userPetService.findByUserPetId(userPetId);
        if (!optionalPet.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        UserPet pet = optionalPet.get();
        pet.setUserPhotoUrl(photoUrl);

        userPetService.save(pet);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/{userId}/pets")
    public ResponseEntity<List<UserPet>> getPetsByUserId(@PathVariable Integer userId) {
        System.out.println("收到请求的 userId：" + userId);
        List<UserPet> pets = userPetRepository.findByUserUserId(userId);
        System.out.println("查询 userId=" + userId + " 返回宠物数：" + pets.size());
        return ResponseEntity.ok(pets);
    }

    @GetMapping("/all")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }


    static class ApiResponse {
        private boolean success;
        private String message;

        public ApiResponse() {}

        public ApiResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
