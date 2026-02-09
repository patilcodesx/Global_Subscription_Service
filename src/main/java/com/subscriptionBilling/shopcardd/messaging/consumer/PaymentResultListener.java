package com.subscriptionBilling.shopcardd.messaging.consumer;

import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import com.subscriptionBilling.shopcardd.Service.SubscriptionService;
import com.subscriptionBilling.shopcardd.messaging.config.RabbitMQConfig;
import com.subscriptionBilling.shopcardd.messaging.dto.PaymentResultEvent;
import com.subscriptionBilling.shopcardd.messaging.dto.PaymentStatus;
import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentResultListener {

    private final SubscriptionService subscriptionService;
    private final ProjectRepository projectRepository;


    @RabbitListener(queues = RabbitMQConfig.PAYMENT_RESULT_QUEUE)
    public void handlePaymentResult(PaymentResultEvent event) {
        String tenantId =
                projectRepository.findTenantIdByProjectId(event.getProjectId());

        TenantContext.setTenantId(tenantId);

        log.info("📥 Payment result received subscriptionId={}, status={}",
                event.getSubscriptionId(), event.getStatus());

        try {
            if (event.getStatus() == PaymentStatus.SUCCESS) {
                subscriptionService.handlePaymentSuccess(event.getSubscriptionId(),
                        event.getProjectId());
            } else {
                subscriptionService.handlePaymentFailure(
                        event.getSubscriptionId(),
                        event.getProjectId(),
                        event.getAttempt()
                );
            }
        }catch (Exception ex)
        {
            log.error( "Error processing payment result", ex);
        } finally{
            TenantContext.clear();

        }
    }
}
