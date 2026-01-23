package com.subscriptionBilling.shopcardd.Model.core;

import com.subscriptionBilling.shopcardd.Model.base.BaseEntity;
import com.subscriptionBilling.shopcardd.Model.enums.BillingCycle;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(
        name = "plan_versions")
public class PlanVersion extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private Plan plan;

    @Column(nullable = false)
    private Integer version; // 1,2,3...

    @Column(name = "is_current", nullable = false)
    private Boolean isCurrent = true;

    @Column(nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BillingCycle billingCycle;

    @OneToMany(
            mappedBy = "planVersion",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<PlanFeature> features = new ArrayList<>();
}
