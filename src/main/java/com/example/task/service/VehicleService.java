package com.example.task.service;

import com.example.task.entity.Dealer;
import com.example.task.entity.Vehicle;
import com.example.task.enums.SubscriptionType;
import com.example.task.enums.VehicleStatus;
import com.example.task.exception.CrossTenantAccessException;
import com.example.task.exception.ResourceNotFoundException;
import com.example.task.repository.VehicleRepository;
import com.example.task.repository.VehicleSpecification;
import com.example.task.security.TenantContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final DealerService dealerService;

    public VehicleService(VehicleRepository vehicleRepository, DealerService dealerService) {
        this.vehicleRepository = vehicleRepository;
        this.dealerService = dealerService;
    }

    public Vehicle createVehicle(UUID dealerId, Vehicle vehicle) {
        UUID tenantId = TenantContext.getCurrentTenantId();

        // Verify dealer exists and belongs to tenant
        Dealer dealer = dealerService.getDealerById(dealerId);

        vehicle.setTenantId(tenantId);
        vehicle.setDealer(dealer);
        return vehicleRepository.save(vehicle);
    }

    @Transactional(readOnly = true)
    public Vehicle getVehicleById(UUID id) {
        UUID tenantId = TenantContext.getCurrentTenantId();
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        if (!vehicle.getTenantId().equals(tenantId)) {
            throw new CrossTenantAccessException("Access denied: cross-tenant access is not allowed");
        }

        return vehicle;
    }

    @Transactional(readOnly = true)
    public Page<Vehicle> getAllVehicles(String model, VehicleStatus status,
                                        BigDecimal priceMin, BigDecimal priceMax,
                                        SubscriptionType subscription, Pageable pageable) {
        UUID tenantId = TenantContext.getCurrentTenantId();

        Specification<Vehicle> spec = Specification.where(VehicleSpecification.hasTenantId(tenantId));

        if (model != null && !model.isBlank()) {
            spec = spec.and(VehicleSpecification.hasModel(model));
        }
        if (status != null) {
            spec = spec.and(VehicleSpecification.hasStatus(status));
        }
        if (priceMin != null) {
            spec = spec.and(VehicleSpecification.hasPriceMin(priceMin));
        }
        if (priceMax != null) {
            spec = spec.and(VehicleSpecification.hasPriceMax(priceMax));
        }
        if (subscription != null) {
            spec = spec.and(VehicleSpecification.hasDealerSubscription(subscription));
        }

        return vehicleRepository.findAll(spec, pageable);
    }

    public Vehicle updateVehicle(UUID id, Vehicle updates) {
        Vehicle existing = getVehicleById(id);

        if (updates.getModel() != null) {
            existing.setModel(updates.getModel());
        }
        if (updates.getPrice() != null) {
            existing.setPrice(updates.getPrice());
        }
        if (updates.getStatus() != null) {
            existing.setStatus(updates.getStatus());
        }

        return vehicleRepository.save(existing);
    }

    public void deleteVehicle(UUID id) {
        Vehicle vehicle = getVehicleById(id);
        vehicleRepository.delete(vehicle);
    }
}
