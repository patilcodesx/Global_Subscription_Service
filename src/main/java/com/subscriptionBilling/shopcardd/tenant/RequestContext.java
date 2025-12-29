package com.subscriptionBilling.shopcardd.tenant;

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
