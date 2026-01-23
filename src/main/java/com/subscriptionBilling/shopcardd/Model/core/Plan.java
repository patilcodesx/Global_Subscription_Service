package com.subscriptionBilling.shopcardd.Model.core;

import com.subscriptionBilling.shopcardd.Model.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "plans",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_project_plan_name",
                        columnNames = {"project_id", "name"}
                )
        }
)
public class Plan extends BaseEntity {

    @Column(nullable = false)
    private String name;           // internal key (power_plus)

    @Column(nullable = false)
    private String displayName;    // UI name

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false)
    private Boolean active;

    @Column(nullable = false)
    private Boolean latest;

}
