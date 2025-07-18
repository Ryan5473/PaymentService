package net.pm.userservice.paymentservice.dto;

import java.util.List;

public class CreateCheckoutSessionRequest {

    public static class Item {
        private String name;
        private long amount; // amount in cents
        private int quantity;
        private String currency;

        // getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public long getAmount() { return amount; }
        public void setAmount(long amount) { this.amount = amount; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
    }

    private List<Item> items;

    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }
}
