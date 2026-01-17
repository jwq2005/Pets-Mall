package com.example.petsmall.controller;

import com.example.petsmall.entity.Order;
import com.example.petsmall.entity.Shipment;
import com.example.petsmall.entity.Shop;
import com.example.petsmall.entity.User;
import com.example.petsmall.payload.OrderShipmentDTO;
import com.example.petsmall.repository.OrderRepository;
import com.example.petsmall.repository.ShipmentRepository;
import com.example.petsmall.repository.ShopRepository;
import com.example.petsmall.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.example.petsmall.payload.OrderRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private ShipmentRepository shipmentRepository;

    @PostMapping
    @Transactional
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        if (request.getUserId() == null || request.getShopId() == null) {
            return ResponseEntity.badRequest().body("用户ID和商品ID不能为空");
        }
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            return ResponseEntity.badRequest().body("数量必须大于0");
        }
        if (request.getAddress() == null || request.getAddress().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("地址不能为空");
        }

        User user = userRepository.findById(request.getUserId()).orElse(null);
        Shop shop = shopRepository.findById(request.getShopId()).orElse(null);

        if (user == null || shop == null) {
            return ResponseEntity.badRequest().body("用户或商品不存在");
        }

        if (shop.getStock() < request.getQuantity()) {
            return ResponseEntity.badRequest().body("库存不足，无法下单");
        }

        shop.setStock(shop.getStock() - request.getQuantity());
        shopRepository.save(shop);

        Order order = new Order();
        order.setUser(user);
        order.setShop(shop);
        order.setQuantity(request.getQuantity());
        order.setOrderTime(LocalDateTime.now());
        order.setStatus("待支付");
        order.setAddress(request.getAddress());
        BigDecimal totalPrice = shop.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
        order.setTotalPrice(totalPrice);

        orderRepository.save(order);

        return ResponseEntity.ok(order);
    }

    @GetMapping("/user/{userId}")
    public List<Order> getUserOrders(@PathVariable Integer userId) {
        return orderRepository.findByUserUserId(userId);
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @PutMapping("/{orderId}/status")
    public Order updateOrderStatus(@PathVariable Integer orderId, @RequestParam String status) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(status);
        Order savedOrder = orderRepository.save(order);

        if ("已发货".equals(status)) {
            Optional<Shipment> optionalShipment = shipmentRepository.findByOrderId(orderId);
            if (optionalShipment.isEmpty()) {
                createShipment(orderId);
            }
        }
        return savedOrder;
    }

    private void createShipment(Integer orderId) {
        Shipment shipment = new Shipment();
        shipment.setOrderId(orderId);
        shipment.setStatus("揽件中");
        shipment.setCarrier("");
        shipment.setTrackingNumber("");
        shipment.setDetails("");
        shipmentRepository.save(shipment);
    }

    @DeleteMapping("/{orderId}")
    public void deleteOrder(@PathVariable Integer orderId) {
        orderRepository.deleteById(orderId);
    }

    @PostMapping("/{orderId}/pay")
    public ResponseEntity<String> payOrder(@PathVariable Integer orderId) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (optionalOrder.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("订单不存在");
        }
        Order order = optionalOrder.get();

        if (!"待支付".equals(order.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("订单状态错误，无法支付");
        }

        order.setStatus("待发货");
        orderRepository.save(order);

        return ResponseEntity.ok("支付成功，订单状态更新为待发货");
    }

    @GetMapping("/with-shipments")
    public List<OrderShipmentDTO> getOrdersWithShipments() {
        List<Order> orders = orderRepository.findAll();
        List<OrderShipmentDTO> result = new ArrayList<>();

        for (Order order : orders) {
            OrderShipmentDTO dto = new OrderShipmentDTO();
            dto.setOrderId(order.getOrderId());
            dto.setUserName(order.getUser().getName());
            dto.setShopName(order.getShop().getName());
            dto.setOrderTime(order.getOrderTime().toString());
            dto.setOrderStatus(order.getStatus());
            dto.setQuantity(order.getQuantity());
            dto.setAddress(order.getAddress());
            dto.setTotalPrice(order.getTotalPrice().toString());

            shipmentRepository.findByOrderId(order.getOrderId()).ifPresent(s -> {
                dto.setShipmentId(s.getShipmentId());
                dto.setShipmentStatus(s.getStatus());
                dto.setCarrier(s.getCarrier());
                dto.setTrackingNumber(s.getTrackingNumber());
                dto.setDetails(s.getDetails());
            });

            result.add(dto);
        }
        return result;
    }

    @PutMapping("/{orderId}/complete")
    public ResponseEntity<String> confirmReceipt(@PathVariable Integer orderId) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (optionalOrder.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("订单不存在");
        }

        Order order = optionalOrder.get();
        Optional<Shipment> optionalShipment = shipmentRepository.findByOrderId(orderId);
        if (optionalShipment.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("未找到对应的物流信息");
        }

        Shipment shipment = optionalShipment.get();
        if (!"待取件".equals(shipment.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("当前物流状态无法确认收货");
        }

        order.setStatus("已完成");
        orderRepository.save(order);

        shipment.setStatus("已完成");
        shipmentRepository.save(shipment);

        return ResponseEntity.ok("订单已完成");
    }

    @GetMapping("/hot")
    public List<Map<String, Object>> getHotProducts() {
        List<Object[]> results = shopRepository.findHotProducts();
        List<Map<String, Object>> response = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("productName", row[0]);
            map.put("totalSold", ((Number) row[1]).intValue());
            response.add(map);
        }
        return response;
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable Integer orderId) {
        Optional<Order> order = orderRepository.findById(orderId);
        return order.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}
