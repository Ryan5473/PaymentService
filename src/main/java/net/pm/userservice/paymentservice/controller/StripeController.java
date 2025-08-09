package net.pm.userservice.paymentservice.controller;

import net.pm.userservice.paymentservice.dto.CheckoutSessionResponse;
import net.pm.userservice.paymentservice.dto.CreateCheckoutSessionRequest;
import net.pm.userservice.paymentservice.service.StripeService;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/stripe")
public class StripeController {

    @Autowired
    private StripeService stripeService;

    @PostMapping("/create-checkout-session")
    public ResponseEntity<CheckoutSessionResponse> createCheckoutSession(@RequestBody CreateCheckoutSessionRequest request) throws StripeException {
        String url = stripeService.createCheckoutSession(request);
        return ResponseEntity.ok(new CheckoutSessionResponse(url));
    }
}
