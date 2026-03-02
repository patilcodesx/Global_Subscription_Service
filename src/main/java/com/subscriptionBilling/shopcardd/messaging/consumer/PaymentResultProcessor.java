package com.subscriptionBilling.shopcardd.messaging.consumer;

import com.subscriptionBilling.shopcardd.Model.core.PaymentTransaction;
import com.subscriptionBilling.shopcardd.Repository.PaymentTransactionRepository;
import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import com.subscriptionBilling.shopcardd.Service.SubscriptionService;
import com.subscriptionBilling.shopcardd.messaging.dto.PaymentResultEvent;
import com.subscriptionBilling.shopcardd.messaging.dto.PaymentStatus;
import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentResultProcessor {

    private final SubscriptionService subscriptionService;
    private final ProjectRepository projectRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;

    @CircuitBreaker(name = "paymentConsumer", fallbackMethod = "consumerFallback")
    public void processPaymentResult(PaymentResultEvent event) {

        String tenantId =
                projectRepository.findTenantIdByProjectId(event.getProjectId());

        TenantContext.setTenantId(tenantId);

        log.info("📥 Processing payment result subscriptionId={}, status={}",
                event.getSubscriptionId(), event.getStatus());

        //  Idempotency check
        if (paymentTransactionRepository
                .existsByIdempotencyKey(event.getIdempotencyKey())) {

            log.warn("⚠️ Duplicate payment event ignored. IdempotencyKey={}",
                    event.getIdempotencyKey());
            return;
        }

        // Save transaction FIRST
        PaymentTransaction txn = new PaymentTransaction();
        txn.setIdempotencyKey(event.getIdempotencyKey());
        txn.setSubscriptionId(event.getSubscriptionId());
        txn.setProjectId(event.getProjectId());
        txn.setStatus(event.getStatus().name());

        paymentTransactionRepository.save(txn);

        //  Business logic
        if (event.getStatus() == PaymentStatus.SUCCESS) {

            subscriptionService.handlePaymentSuccess(
                    event.getSubscriptionId(),
                    event.getProjectId()
            );

        } else {

            subscriptionService.handlePaymentFailure(
                    event.getSubscriptionId(),
                    event.getProjectId(),
                    event.getAttempt()
            );
        }
    }

    // 🔥 Fallback method
    public void consumerFallback(PaymentResultEvent event, Exception ex)  {

        log.error("🚨 Circuit OPEN for paymentConsumer. subscriptionId={}",
                event.getSubscriptionId(), ex);

        throw new RuntimeException(ex); // Let Rabbit retry
    }
}