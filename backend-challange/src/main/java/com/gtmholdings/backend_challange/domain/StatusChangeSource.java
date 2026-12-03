package com.gtmholdings.backend_challange.domain;

/** Who triggered a status change (stored in payment_status_history.source). */
public enum StatusChangeSource {
    API,
    GATEWAY,
    WEBHOOK
}
