package net.pm.userservice.paymentservice.service;

import jakarta.transaction.Transactional;
import net.pm.userservice.paymentservice.repository.PurchaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WebhookService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);

    private final PurchaseRepository purchaseRepository;

    public WebhookService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @Transactional
    public void markPurchasePaid(String sessionId, String customerEmail) {
        int updated = purchaseRepository.markPaid(sessionId, customerEmail);
        logger.info("Updated purchases count: {}", updated);
    }
}


/*
        public void markPurchasePaid(String sessionId, String customerEmail) {
            purchaseRepository.findByStripeSessionId(sessionId).ifPresent(purchase -> {
                purchase.setPaid(true);
                    purchase.setCustomerEmail(customerEmail);

                purchaseRepository.save(purchase);
            });
        }
        */




    /*
    @Service
    public class WebhookService {

        private final PurchaseRepository purchaseRepository;

        public WebhookService(PurchaseRepository purchaseRepository) {
            this.purchaseRepository = purchaseRepository;
        }

        public void markPurchasePaid(String sessionId, String customerEmail) {
            purchaseRepository.findByStripeSessionId(sessionId).ifPresent(purchase -> {
                purchase.setPaid(true);
                purchase.setCustomerEmail(customerEmail);
                purchaseRepository.save(purchase);
            });



        }
    }*/