package com.subscriptionBilling.shopcardd.messaging.producer;

import com.subscriptionBilling.shopcardd.messaging.config.RabbitMQConfig;
import com.subscriptionBilling.shopcardd.messaging.dto.PaymentRequestEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @CircuitBreaker(name = "rabbitPublisher", fallbackMethod = "rabbitFallback")
    public void publishPaymentRequest(PaymentRequestEvent event) {

        log.info("📤 Sending payment request for subscriptionId={}", event.getSubscriptionId());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.PAYMENT_REQUEST_QUEUE,
                event
        );
    }

    // Fallback method MUST match signature
    public void rabbitFallback(PaymentRequestEvent event, Exception ex) {

        log.error("❌ RabbitMQ unavailable. Circuit Open. subscriptionId={}",
                event.getSubscriptionId(), ex);


        throw new IllegalStateException("MESSAGE_QUEUE_UNAVAILABLE");
    }
}