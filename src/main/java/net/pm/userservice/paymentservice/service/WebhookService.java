package net.pm.userservice.paymentservice.service;
import net.pm.userservice.paymentservice.dto.EmailRequest;
import net.pm.userservice.paymentservice.kafka.EmailProducer;
import jakarta.transaction.Transactional;
import net.pm.userservice.paymentservice.repository.PurchaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WebhookService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);

    private final PurchaseRepository purchaseRepository;
    private final EmailProducer emailProducer;

    public WebhookService(PurchaseRepository purchaseRepository, EmailProducer emailProducer) {
        this.purchaseRepository = purchaseRepository;
        this.emailProducer = emailProducer;
    }

    @Transactional
    public void markPurchasePaid(String sessionId, String customerEmail) {
        int updated = purchaseRepository.markPaid(sessionId, customerEmail);
        logger.info("Updated purchases count: {}", updated);
        if (updated > 0 && customerEmail != null && !customerEmail.isEmpty()) {
            EmailRequest emailRequest = new EmailRequest();
            emailRequest.setTo(customerEmail);  // Use setter here
            emailProducer.sendEmailRequest(emailRequest);
            logger.info("Sent email request to Kafka for {}", customerEmail);
        }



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