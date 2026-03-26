package com.example.task.service;

import com.example.task.entity.Dealer;
import com.example.task.enums.SubscriptionType;
import com.example.task.exception.CrossTenantAccessException;
import com.example.task.exception.ResourceNotFoundException;
import com.example.task.repository.DealerRepository;
import com.example.task.security.TenantContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class DealerService {

    private final DealerRepository dealerRepository;

    public DealerService(DealerRepository dealerRepository) {
        this.dealerRepository = dealerRepository;
    }

    public Dealer createDealer(Dealer dealer) {
        UUID tenantId = TenantContext.getCurrentTenantId();
        dealer.setTenantId(tenantId);
        return dealerRepository.save(dealer);
    }

    @Transactional(readOnly = true)
    public Dealer getDealerById(UUID id) {
        UUID tenantId = TenantContext.getCurrentTenantId();
        Dealer dealer = dealerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + id));

        if (!dealer.getTenantId().equals(tenantId)) {
            throw new CrossTenantAccessException("Access denied: cross-tenant access is not allowed");
        }

        return dealer;
    }

    @Transactional(readOnly = true)
    public Page<Dealer> getAllDealers(Pageable pageable) {
        UUID tenantId = TenantContext.getCurrentTenantId();
        return dealerRepository.findAllByTenantId(tenantId, pageable);
    }

    public Dealer updateDealer(UUID id, Dealer updates) {
        Dealer existing = getDealerById(id);

        if (updates.getName() != null) {
            existing.setName(updates.getName());
        }
        if (updates.getEmail() != null) {
            existing.setEmail(updates.getEmail());
        }
        if (updates.getSubscriptionType() != null) {
            existing.setSubscriptionType(updates.getSubscriptionType());
        }

        return dealerRepository.save(existing);
    }

    public void deleteDealer(UUID id) {
        Dealer dealer = getDealerById(id);
        dealerRepository.delete(dealer);
    }

    /**
     * Admin-only: Returns overall (system-wide, across all tenants) count of dealers grouped by subscription type.
     */
    @Transactional(readOnly = true)
    public Map<SubscriptionType, Long> countBySubscriptionType() {
        List<Object[]> results = dealerRepository.countBySubscriptionType();
        Map<SubscriptionType, Long> counts = new EnumMap<>(SubscriptionType.class);

        // Initialize with zero counts
        for (SubscriptionType type : SubscriptionType.values()) {
            counts.put(type, 0L);
        }

        for (Object[] row : results) {
            SubscriptionType type = (SubscriptionType) row[0];
            Long count = (Long) row[1];
            counts.put(type, count);
        }

        return counts;
    }
}
