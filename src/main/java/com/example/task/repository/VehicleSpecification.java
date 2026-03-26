package com.example.task.repository;

import com.example.task.entity.Vehicle;
import com.example.task.enums.SubscriptionType;
import com.example.task.enums.VehicleStatus;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * JPA Specifications for dynamic Vehicle filtering.
 */
public class VehicleSpecification {

    public static Specification<Vehicle> hasTenantId(UUID tenantId) {
        return (root, query, cb) -> cb.equal(root.get("tenantId"), tenantId);
    }

    public static Specification<Vehicle> hasModel(String model) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("model")), "%" + model.toLowerCase() + "%");
    }

    public static Specification<Vehicle> hasStatus(VehicleStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Vehicle> hasPriceMin(BigDecimal priceMin) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), priceMin);
    }

    public static Specification<Vehicle> hasPriceMax(BigDecimal priceMax) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), priceMax);
    }

    public static Specification<Vehicle> hasDealerSubscription(SubscriptionType subscriptionType) {
        return (root, query, cb) -> {
            root.fetch("dealer", JoinType.LEFT);
            return cb.equal(root.get("dealer").get("subscriptionType"), subscriptionType);
        };
    }
}
