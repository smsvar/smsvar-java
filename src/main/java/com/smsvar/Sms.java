package com.smsvar;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** State of an order and the code if it arrived. */
public final class Sms {
    private final long orderId;
    private final OrderStatus status;
    private final String code;
    private final List<SmsMessage> messages;
    private final boolean canRequestAnother;
    private final Instant expiresAt;

    Sms(long orderId, OrderStatus status, String code, List<SmsMessage> messages, boolean canRequestAnother, Instant expiresAt) {
        this.orderId = orderId;
        this.status = status;
        this.code = code;
        this.messages = Collections.unmodifiableList(messages);
        this.canRequestAnother = canRequestAnother;
        this.expiresAt = expiresAt;
    }

    /**
     * Order id.
     *
     * @return order id
     */
    public long orderId() {
        return orderId;
    }

    /**
     * Waiting, received or cancelled.
     *
     * @return waiting, received or cancelled
     */
    public OrderStatus status() {
        return status;
    }

    /**
     * The code when the status is RECEIVED, otherwise null.
     *
     * @return the code when the status is RECEIVED, otherwise null
     */
    public String code() {
        return code;
    }

    /**
     * Every SMS received for the order.
     *
     * @return every SMS received for the order
     */
    public List<SmsMessage> messages() {
        return messages;
    }

    /**
     * One more SMS can be requested with {@link SmsvarClient#requestAnotherSms(long)}.
     *
     * @return one more SMS can be requested with {@link SmsvarClient#requestAnotherSms(long)}
     */
    public boolean canRequestAnother() {
        return canRequestAnother;
    }

    /**
     * When the order expires, or null.
     *
     * @return when the order expires, or null
     */
    public Instant expiresAt() {
        return expiresAt;
    }

    /**
     * True when the code arrived.
     *
     * @return true when the code arrived
     */
    public boolean isReceived() {
        return status == OrderStatus.RECEIVED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Sms)) {
            return false;
        }
        Sms other = (Sms) o;
        return orderId == other.orderId
                && Objects.equals(status, other.status)
                && Objects.equals(code, other.code)
                && Objects.equals(messages, other.messages)
                && canRequestAnother == other.canRequestAnother
                && Objects.equals(expiresAt, other.expiresAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, status, code, messages, canRequestAnother, expiresAt);
    }

    @Override
    public String toString() {
        return "Sms{" + "orderId=" + orderId + ", status=" + status + ", code=" + code + ", messages=" + messages + ", canRequestAnother=" + canRequestAnother + ", expiresAt=" + expiresAt + "}";
    }
}
