package com.subscriptionBilling.shopcardd.Model.core;


import com.subscriptionBilling.shopcardd.Model.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "projects",   uniqueConstraints = {
        @UniqueConstraint(columnNames = "project_name"),
        @UniqueConstraint(columnNames = "company_name")
})
public class Project extends BaseEntity {

    @Column(name = "project_name", nullable = false)
    private String projectName;

    @Column(name = "company_name", nullable = false)
    private String companyName;


    @Column(nullable = false, unique = true)
    private String email;

    private String password;
    @Column(nullable = false, unique = true)
    private String tenantId;


}
