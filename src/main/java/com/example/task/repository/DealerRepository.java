package com.example.task.repository;

import com.example.task.entity.Dealer;
import com.example.task.enums.SubscriptionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DealerRepository extends JpaRepository<Dealer, UUID> {

    Optional<Dealer> findByIdAndTenantId(UUID id, UUID tenantId);

    Page<Dealer> findAllByTenantId(UUID tenantId, Pageable pageable);

    List<Dealer> findAllByTenantIdAndSubscriptionType(UUID tenantId, SubscriptionType subscriptionType);

    @Query("SELECT d.subscriptionType, COUNT(d) FROM Dealer d GROUP BY d.subscriptionType")
    List<Object[]> countBySubscriptionType();
}
