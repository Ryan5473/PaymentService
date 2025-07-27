package net.pm.userservice.paymentservice.dto;

import java.util.List;

public class CreateCheckoutSessionRequest {

    public static class Item {
        private String name;
        private long amount; // in cents
        private int quantity;
        private String currency;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public long getAmount() { return amount; }
        public void setAmount(long amount) { this.amount = amount; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
    }

    private String userId;
    private String customerEmail; // ✅ NEW FIELD

    private List<Item> items;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getCustomerEmail() { return customerEmail; } // ✅ GETTER
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; } // ✅ SETTER

    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }
}