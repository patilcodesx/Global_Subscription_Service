package com.subscriptionBilling.shopcardd.Model.core;

import com.subscriptionBilling.shopcardd.Model.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "api_keys")
public class ApiKey extends BaseEntity {

    // Public identifier sent in request headers
    @Column(name = "app_id", nullable = false, unique = true)
    private String appId;

    // Hashed API key (Bearer token)
    @Column(name ="api_key_hash", nullable = false, unique = true)
    private String keyHash;

    // Encrypted secret key used for HMAC signature validation
    @Column(name = "secret_key_encrypted", nullable = false)
    private String secretKeyEncrypted;

    private boolean active;

    //@OneToOne
    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
}