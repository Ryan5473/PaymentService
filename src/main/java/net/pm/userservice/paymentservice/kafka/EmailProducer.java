package net.pm.userservice.paymentservice.kafka;

import net.pm.userservice.paymentservice.dto.EmailRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EmailProducer {
    private final KafkaTemplate<String, EmailRequest> kafkaTemplate;
    private static final String TOPIC = "order-paid-topic";

    public EmailProducer(KafkaTemplate<String, EmailRequest> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEmailRequest(EmailRequest emailRequest) {
        System.out.println("Producing message to topic: " + TOPIC + ", email: " + emailRequest.getTo());
        kafkaTemplate.send(TOPIC, emailRequest);
    }
}