package com.subscriptionBilling.shopcardd.Model.core;

import com.subscriptionBilling.shopcardd.Model.base.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Getter
@Setter
@Entity
@Table(name = "plans")
public class Plan extends BaseEntity {

    private String name;

    private BigDecimal price;

    private String billingCycle; // MONTHLY / YEARLY
}
