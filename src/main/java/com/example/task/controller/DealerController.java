package com.example.task.controller;

import com.example.task.entity.Dealer;
import com.example.task.service.DealerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/dealers")
public class DealerController {

    private final DealerService dealerService;

    public DealerController(DealerService dealerService) {
        this.dealerService = dealerService;
    }

    @PostMapping
    public ResponseEntity<Dealer> createDealer(@Valid @RequestBody Dealer dealer) {
        Dealer created = dealerService.createDealer(dealer);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dealer> getDealerById(@PathVariable UUID id) {
        Dealer dealer = dealerService.getDealerById(id);
        return ResponseEntity.ok(dealer);
    }

    @GetMapping
    public ResponseEntity<Page<Dealer>> getAllDealers(@PageableDefault(size = 10) Pageable pageable) {
        Page<Dealer> dealers = dealerService.getAllDealers(pageable);
        return ResponseEntity.ok(dealers);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Dealer> updateDealer(@PathVariable UUID id, @RequestBody Dealer dealer) {
        Dealer updated = dealerService.updateDealer(id, dealer);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDealer(@PathVariable UUID id) {
        dealerService.deleteDealer(id);
        return ResponseEntity.noContent().build();
    }
}
