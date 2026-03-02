package com.subscriptionBilling.shopcardd;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
@EnableCaching
@SpringBootApplication
@EnableRabbit
public class SubscriptionBillingApplication {

	public static void main(String[] args) {
		SpringApplication.run(SubscriptionBillingApplication.class, args);
	}

}
