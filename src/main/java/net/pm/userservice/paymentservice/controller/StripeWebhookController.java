package net.pm.userservice.paymentservice.controller;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import net.pm.userservice.paymentservice.service.WebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stripe/webhook")
public class StripeWebhookController {

    private static final Logger logger = LoggerFactory.getLogger(StripeWebhookController.class);

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    private final WebhookService webhookService;

    public StripeWebhookController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping
    public ResponseEntity<String> handleWebhook(@RequestBody String payload,
                                                @RequestHeader("Stripe-Signature") String sigHeader) {
        try {
            logger.info("Received Stripe webhook payload");

            // Verify the webhook signature and construct the event
            Event event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            logger.info("Event type: {}", event.getType());

            if ("checkout.session.completed".equals(event.getType())) {
                // Manually parse the data.object JSON to a Session object
                JsonObject eventJson = JsonParser.parseString(payload).getAsJsonObject();
                JsonObject dataObject = eventJson.getAsJsonObject("data").getAsJsonObject("object");

                Session session = Session.GSON.fromJson(dataObject, Session.class);

                String customerEmail = null;
                if (session.getCustomerDetails() != null) {
                    customerEmail = session.getCustomerDetails().getEmail();
                } else if (session.getCustomerEmail() != null) {
                    customerEmail = session.getCustomerEmail();
                }

                logger.info("Checkout session completed for sessionId: {}, customerEmail: {}", session.getId(), customerEmail);

                // Mark the purchase as paid
                webhookService.markPurchasePaid(session.getId(), customerEmail);

                logger.info("Marked purchase as paid for sessionId: {}", session.getId());
            } else {
                logger.info("Unhandled event type: {}", event.getType());
            }

            return ResponseEntity.ok("Webhook handled");
        } catch (SignatureVerificationException e) {
            logger.error("Invalid Stripe webhook signature", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        } catch (Exception e) {
            logger.error("Error processing Stripe webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Webhook error");
        }
    }
}
