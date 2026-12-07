package com.smsvar;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/** A number you bought. */
public final class Order {
    private final long orderId;
    private final String phoneNumber;
    private final BigDecimal price;
    private final Instant expiresAt;

    Order(long orderId, String phoneNumber, BigDecimal price, Instant expiresAt) {
        this.orderId = orderId;
        this.phoneNumber = phoneNumber;
        this.price = price;
        this.expiresAt = expiresAt;
    }

    /**
     * Order id for the other order methods.
     *
     * @return order id for the other order methods
     */
    public long orderId() {
        return orderId;
    }

    /**
     * Phone number with the country code and no "+".
     *
     * @return phone number with the country code and no "+"
     */
    public String phoneNumber() {
        return phoneNumber;
    }

    /**
     * Price paid (TRY), or null.
     *
     * @return price paid (TRY), or null
     */
    public BigDecimal price() {
        return price;
    }

    /**
     * When the order expires (20 minutes after purchase), or null.
     *
     * @return when the order expires (20 minutes after purchase), or null
     */
    public Instant expiresAt() {
        return expiresAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Order)) {
            return false;
        }
        Order other = (Order) o;
        return orderId == other.orderId
                && Objects.equals(phoneNumber, other.phoneNumber)
                && Objects.equals(price, other.price)
                && Objects.equals(expiresAt, other.expiresAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, phoneNumber, price, expiresAt);
    }

    @Override
    public String toString() {
        return "Order{" + "orderId=" + orderId + ", phoneNumber=" + phoneNumber + ", price=" + price + ", expiresAt=" + expiresAt + "}";
    }
}
