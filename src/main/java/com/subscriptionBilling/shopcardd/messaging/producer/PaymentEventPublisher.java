package com.subscriptionBilling.shopcardd.messaging.producer;

import com.subscriptionBilling.shopcardd.messaging.config.RabbitMQConfig;
import com.subscriptionBilling.shopcardd.messaging.dto.PaymentRequestEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishPaymentRequest(PaymentRequestEvent event) {
        log.info("📤 Sending payment request for subscriptionId={}", event.getSubscriptionId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.PAYMENT_REQUEST_QUEUE,
                event
        );
    }
}
