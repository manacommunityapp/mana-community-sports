package com.manacommunity.sports.legacy.support;

import org.slf4j.MDC;

public final class EmailDeliveryContext {

    private EmailDeliveryContext() {
    }

    public static void withContext(String templateType, Runnable action) {
        withContext(templateType, null, action);
    }

    public static void withContext(String templateType, Long communityId, Runnable action) {
        try {
            if (templateType != null) MDC.put("templateType", templateType);
            if (communityId != null) MDC.put("communityId", communityId.toString());
            action.run();
        } finally {
            MDC.remove("templateType");
            MDC.remove("communityId");
        }
    }
}
