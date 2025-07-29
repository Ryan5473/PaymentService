package net.pm.userservice.paymentservice.dto;

public class EmailRequest {
    private String to;

    public EmailRequest() {}

    public EmailRequest(String to) {
        this.to = to;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }
}
