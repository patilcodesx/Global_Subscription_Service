package com.subscriptionBilling.shopcardd.Model.core;



import com.subscriptionBilling.shopcardd.Model.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    private String companyName;

    @Column(nullable = false, unique = true)
    private String email;

    private String password;
}
