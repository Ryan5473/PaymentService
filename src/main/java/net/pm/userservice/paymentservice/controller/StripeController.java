package net.pm.userservice.paymentservice.controller;

import net.pm.userservice.paymentservice.dto.CreateCheckoutSessionRequest;
import net.pm.userservice.paymentservice.service.StripeService;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stripe")
@CrossOrigin(origins = "*") // Change origins in production for security
public class StripeController {

    @Autowired
    private StripeService stripeService;

    @PostMapping("/create-checkout-session")
    public ResponseEntity<?> createCheckoutSession(@RequestBody CreateCheckoutSessionRequest request) {
        try {
            Session session = stripeService.createCheckoutSession(request);
            return ResponseEntity.ok(new CheckoutSessionResponse(session.getUrl()));
        } catch (StripeException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Stripe API error: " + e.getMessage());
        }
    }

    public static class CheckoutSessionResponse {
        private String url;

        public CheckoutSessionResponse(String url) {
            this.url = url;
        }

        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
    }
}
