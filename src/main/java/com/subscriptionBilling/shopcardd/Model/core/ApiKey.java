package com.subscriptionBilling.shopcardd.Model.core;

import com.subscriptionBilling.shopcardd.Model.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "api_keys")
public class ApiKey extends BaseEntity {
    @Column(name ="api_key" ,nullable = false, unique = true)
    private String key;

    private boolean active;

    @OneToOne
    private Project project;
}
