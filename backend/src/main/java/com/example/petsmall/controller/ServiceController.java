package com.example.petsmall.controller;

import com.example.petsmall.entity.ServiceCategory;
import com.example.petsmall.entity.ServiceItem;
import com.example.petsmall.repository.ServiceCategoryRepository;
import com.example.petsmall.repository.ServiceItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@CrossOrigin(origins = "*")
public class ServiceController {

    @Autowired
    private ServiceCategoryRepository categoryRepository;

    @Autowired
    private ServiceItemRepository itemRepository;

    @GetMapping("/categories")
    public List<ServiceCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    @GetMapping("/category/{categoryId}/items")
    public List<ServiceItem> getItemsByCategory(@PathVariable Integer categoryId) {
        ServiceCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "分类不存在"));
        return itemRepository.findByCategory(category);
    }

    @GetMapping("/items")
    public List<ServiceItem> getAllItems() {
        return itemRepository.findAll();
    }

    @GetMapping("/item/{id}")
    public ServiceItem getItemById(@PathVariable Integer id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "服务项不存在"));
    }

    @PostMapping("/category/add")
    public ServiceCategory addCategory(@RequestBody ServiceCategory category) {
        return categoryRepository.save(category);
    }

    @PutMapping("/category/{id}")
    public ServiceCategory updateCategory(@PathVariable Integer id, @RequestBody ServiceCategory updated) {
        ServiceCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "分类不存在"));

        category.setName(updated.getName());
        category.setDescription(updated.getDescription());
        category.setPhotoUrl(updated.getPhotoUrl());

        return categoryRepository.save(category);
    }

    @DeleteMapping("/category/{id}")
    public void deleteCategory(@PathVariable Integer id) {
        ServiceCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "分类不存在"));

        List<ServiceItem> items = itemRepository.findByCategory(category);
        itemRepository.deleteAll(items);
        categoryRepository.delete(category);
    }

    @PostMapping("/item/add")
    public ServiceItem addItem(@RequestBody ServiceItem item) {
        Integer categoryId = item.getCategory() != null ? item.getCategory().getCategoryId() : null;
        if (categoryId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "必须指定分类ID");
        }

        Integer serviceId = item.getServiceId();
        if (serviceId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "必须指定服务项ID(serviceId)");
        }

        boolean exists = itemRepository.existsById(serviceId);
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "服务项ID已存在，无法新增");
        }

        ServiceCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "分类不存在"));
        item.setCategory(category);

        return itemRepository.save(item);
    }

    @PutMapping("/item/{id}")
    public ServiceItem updateItem(@PathVariable Integer id, @RequestBody ServiceItem updated) {
        ServiceItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "服务项不存在"));

        item.setName(updated.getName());
        item.setDescription(updated.getDescription());
        item.setPhotoUrl(updated.getPhotoUrl());
        item.setPrice(updated.getPrice());
        item.setDuration(updated.getDuration());

        return itemRepository.save(item);
    }

    @DeleteMapping("/item/{id}")
    public void deleteItem(@PathVariable Integer id) {
        ServiceItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "服务项不存在"));
        itemRepository.delete(item);
    }
}

