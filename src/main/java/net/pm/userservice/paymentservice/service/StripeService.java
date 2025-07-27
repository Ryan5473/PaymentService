package net.pm.userservice.paymentservice.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import net.pm.userservice.paymentservice.dto.CreateCheckoutSessionRequest;
import net.pm.userservice.paymentservice.entity.Purchase;
import net.pm.userservice.paymentservice.repository.PurchaseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;



@Service
public class StripeService {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${stripe.success.url}")
    private String successUrl;

    @Value("${stripe.cancel.url}")
    private String cancelUrl;

    private final PurchaseRepository purchaseRepository;

    public StripeService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    public String createCheckoutSession(CreateCheckoutSessionRequest request) throws StripeException {
        List<SessionCreateParams.LineItem> lineItems = new ArrayList<>();
        List<Purchase> purchases = new ArrayList<>();

        for (CreateCheckoutSessionRequest.Item item : request.getItems()) {
            var productData = SessionCreateParams.LineItem.PriceData.ProductData.builder()
                    .setName(item.getName())
                    .build();

            var priceData = SessionCreateParams.LineItem.PriceData.builder()
                    .setCurrency(item.getCurrency())
                    .setUnitAmount(item.getAmount())
                    .setProductData(productData)
                    .build();

            var lineItem = SessionCreateParams.LineItem.builder()
                    .setPriceData(priceData)
                    .setQuantity((long) item.getQuantity())
                    .build();

            lineItems.add(lineItem);

            Purchase purchase = new Purchase();
            purchase.setProductName(item.getName());
            purchase.setQuantity(item.getQuantity());
            purchase.setAmount(item.getAmount());
            purchase.setCurrency(item.getCurrency());
            purchase.setPaid(false);
            purchase.setUserId(request.getUserId());
            purchase.setStripeSessionId(null);
            purchase.setCustomerEmail(request.getCustomerEmail()); // will be set after session created
            purchases.add(purchase);
        }

        // ✅ ✅ Pass the customer email to Stripe:
        var params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setCustomerEmail(request.getCustomerEmail()) // ✅ important line
                .setSuccessUrl(successUrl + "?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(cancelUrl)
                .addAllLineItem(lineItems)
                .build();

        Session session = Session.create(params);

        // Save purchases with the generated session ID
        for (Purchase purchase : purchases) {
            purchase.setStripeSessionId(session.getId());
            purchaseRepository.save(purchase);
        }

        return session.getUrl();
    }
}

















/*
@Service
public class StripeService {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${stripe.success.url}")
    private String successUrl;

    @Value("${stripe.cancel.url}")
    private String cancelUrl;

    private final PurchaseRepository purchaseRepository;

    public StripeService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    public String createCheckoutSession(CreateCheckoutSessionRequest request) throws StripeException {
        List<SessionCreateParams.LineItem> lineItems = new ArrayList<>();
        List<Purchase> purchases = new ArrayList<>();

        for (CreateCheckoutSessionRequest.Item item : request.getItems()) {
            var productData = SessionCreateParams.LineItem.PriceData.ProductData.builder()
                    .setName(item.getName()).build();

            var priceData = SessionCreateParams.LineItem.PriceData.builder()
                    .setCurrency(item.getCurrency())
                    .setUnitAmount(item.getAmount())
                    .setProductData(productData).build();

            var lineItem = SessionCreateParams.LineItem.builder()
                    .setPriceData(priceData)
                    .setQuantity((long) item.getQuantity())
                    .build();

            lineItems.add(lineItem);

            Purchase purchase = new Purchase();
            purchase.setProductName(item.getName());
            purchase.setQuantity(item.getQuantity());
            purchase.setAmount(item.getAmount());
            purchase.setCurrency(item.getCurrency());
            purchase.setPaid(false);
            purchase.setUserId(request.getUserId());
            purchases.add(purchase);
        }

        var params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl + "?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(cancelUrl)
                .addAllLineItem(lineItems)
                .build();

        Session session = Session.create(params);

        // Assign sessionId to each purchase
        for (Purchase purchase : purchases) {
            purchase.setStripeSessionId(session.getId());
            purchaseRepository.save(purchase);
        }

        return session.getUrl();
    }
}

 */