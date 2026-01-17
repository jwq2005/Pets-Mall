package com.example.petsmall.controller;

import com.example.petsmall.entity.Shop;
import com.example.petsmall.repository.ShopRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/shop")
@CrossOrigin
public class ShopController {

    @Autowired
    private ShopRepository shopRepository;

    @GetMapping("/items")
    public List<Shop> getAllItems() {
        return shopRepository.findAll();
    }

    @GetMapping("/category/{category}")
    public List<Shop> getByCategory(@PathVariable String category) {
        return shopRepository.findByCategory(category);
    }

    @PostMapping("/add")
    public Shop addItem(@RequestBody Shop item) {
        return shopRepository.save(item);
    }

    @DeleteMapping("/{id}")
    public void deleteItem(@PathVariable("id") Integer shopId) {
        shopRepository.deleteById(shopId);
    }

    @PutMapping("/{id}")
    public Shop updateItem(@PathVariable("id") Integer id, @RequestBody Shop updatedItem) {
        updatedItem.setShopId(id);
        return shopRepository.save(updatedItem);
    }

    @GetMapping("/stats/category")
    public ResponseEntity<Map<String, Long>> getCategoryStats() {
        List<Shop> allShops = shopRepository.findAll();

        Map<String, Long> stats = allShops.stream()
                .collect(Collectors.groupingBy(
                        shop -> shop.getCategory() != null ? shop.getCategory() : "未分类",
                        Collectors.counting()
                ));

        return ResponseEntity.ok(stats);
    }

}
