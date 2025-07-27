package net.pm.userservice.paymentservice.controller;

import net.pm.userservice.paymentservice.entity.Purchase;
import net.pm.userservice.paymentservice.repository.PurchaseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseRepository purchaseRepository;

    public PurchaseController(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @GetMapping("/user/{userId}")
    public List<Purchase> getPaidPurchases(@PathVariable String userId) {
        return purchaseRepository.findByUserIdAndPaidTrue(userId);
    }
}

