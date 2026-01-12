package com.subscriptionBilling.shopcardd.tenant;

import com.subscriptionBilling.shopcardd.Model.core.Project;

public class RequestContext {

    private static final ThreadLocal<Long> PROJECT_ID = new ThreadLocal<>();

    public static void setProjectId(Long projectId) {
        PROJECT_ID.set(projectId);
    }

    public static Long getProjectId() {
        return PROJECT_ID.get();
    }

    public static void clear() {
        PROJECT_ID.remove();
    }

}
