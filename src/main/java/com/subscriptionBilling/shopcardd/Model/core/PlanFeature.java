package com.subscriptionBilling.shopcardd.Model.core;

import com.subscriptionBilling.shopcardd.Model.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
@Table(
        name = "plan_features",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_plan_version_feature",
                        columnNames = {"plan_version_id", "feature_key"}
                )
        }
)
public class PlanFeature extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_version_id", nullable = false)
    private PlanVersion planVersion;

    @Column(name = "feature_key", nullable = false)
    private String key;

    @Column(name = "feature_value", nullable = false)
    private String value;
}
