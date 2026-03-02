package com.subscriptionBilling.shopcardd.messaging.consumer;

import com.subscriptionBilling.shopcardd.messaging.config.RabbitMQConfig;
import com.subscriptionBilling.shopcardd.messaging.dto.PaymentResultEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentResultListener {

    private final PaymentResultProcessor paymentResultProcessor;

    @RabbitListener(queues = RabbitMQConfig.PAYMENT_RESULT_QUEUE)
    public void handlePaymentResult(PaymentResultEvent event) {

        log.info("📥 Payment result received subscriptionId={}",
                event.getSubscriptionId());

        paymentResultProcessor.processPaymentResult(event);
    }
}