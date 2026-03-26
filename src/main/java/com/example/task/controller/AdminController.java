package com.example.task.controller;

import com.example.task.enums.SubscriptionType;
import com.example.task.service.DealerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Admin-only controller. All endpoints require GLOBAL_ADMIN role.
 *
 * <p>Note: The count returned by /admin/dealers/countBySubscription is
 * <strong>overall (system-wide, across all tenants)</strong>, not per-tenant.</p>
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final DealerService dealerService;

    public AdminController(DealerService dealerService) {
        this.dealerService = dealerService;
    }

    @GetMapping("/dealers/countBySubscription")
    public ResponseEntity<Map<SubscriptionType, Long>> countBySubscription() {
        Map<SubscriptionType, Long> counts = dealerService.countBySubscriptionType();
        return ResponseEntity.ok(counts);
    }
}
