package com.subscriptionBilling.shopcardd.Model.core;


import com.subscriptionBilling.shopcardd.Model.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "projects")
public class Project extends BaseEntity {

    @Column(nullable = false)
    private String projectName;

    @Column(nullable = false, unique = true)
    private String tenantId;

    @ManyToOne
    private User owner;
}
