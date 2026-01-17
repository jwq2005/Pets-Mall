package com.example.petsmall.controller;

import com.example.petsmall.entity.Shipment;
import com.example.petsmall.repository.ShipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/shipments")
@CrossOrigin(origins = "*")
public class ShipmentController {

    @Autowired
    private ShipmentRepository shipmentRepository;

    @GetMapping("/{orderId}")
    public Shipment getShipmentByOrderId(@PathVariable Integer orderId) {
        Optional<Shipment> shipment = shipmentRepository.findByOrderId(orderId);
        return shipment.orElse(null);
    }

    @PutMapping("/{shipmentId}")
    public Shipment updateShipment(@PathVariable Integer shipmentId, @RequestBody Shipment updated) {
        Shipment shipment = shipmentRepository.findById(shipmentId).orElseThrow();
        shipment.setStatus(updated.getStatus());
        shipment.setCarrier(updated.getCarrier());
        shipment.setTrackingNumber(updated.getTrackingNumber());
        shipment.setDetails(updated.getDetails());
        return shipmentRepository.save(shipment);
    }

    @PutMapping("/order/{orderId}")
    public Shipment saveOrUpdateShipmentByOrderId(@PathVariable Integer orderId, @RequestBody Shipment updated) {
        Optional<Shipment> optionalShipment = shipmentRepository.findByOrderId(orderId);
        Shipment shipment;
        if (optionalShipment.isPresent()) {
            shipment = optionalShipment.get();
            shipment.setStatus(updated.getStatus());
            shipment.setCarrier(updated.getCarrier());
            shipment.setTrackingNumber(updated.getTrackingNumber());
            shipment.setDetails(updated.getDetails());
        } else {
            shipment = new Shipment();
            shipment.setOrderId(orderId);
            shipment.setStatus(updated.getStatus());
            shipment.setCarrier(updated.getCarrier());
            shipment.setTrackingNumber(updated.getTrackingNumber());
            shipment.setDetails(updated.getDetails());
        }
        return shipmentRepository.save(shipment);
    }

}

