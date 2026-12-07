package com.smsvar;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/** One row of {@link SmsvarClient#listOrders()}. */
public final class OrderInfo {
    private final long orderId;
    private final String phoneNumber;
    private final int serviceId;
    private final String platform;
    private final String country;
    private final OrderStatus status;
    private final String code;
    private final BigDecimal price;
    private final Instant createdAt;
    private final Instant expiresAt;
    private final boolean canRequestAnother;

    OrderInfo(long orderId, String phoneNumber, int serviceId, String platform, String country, OrderStatus status, String code, BigDecimal price, Instant createdAt, Instant expiresAt, boolean canRequestAnother) {
        this.orderId = orderId;
        this.phoneNumber = phoneNumber;
        this.serviceId = serviceId;
        this.platform = platform;
        this.country = country;
        this.status = status;
        this.code = code;
        this.price = price;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.canRequestAnother = canRequestAnother;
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
     * Phone number with the country code and no "+".
     *
     * @return phone number with the country code and no "+"
     */
    public String phoneNumber() {
        return phoneNumber;
    }

    /**
     * Service id.
     *
     * @return service id
     */
    public int serviceId() {
        return serviceId;
    }

    /**
     * Platform name.
     *
     * @return platform name
     */
    public String platform() {
        return platform;
    }

    /**
     * Country name.
     *
     * @return country name
     */
    public String country() {
        return country;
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
     * The code, or null.
     *
     * @return the code, or null
     */
    public String code() {
        return code;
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
     * Purchase time, or null.
     *
     * @return purchase time, or null
     */
    public Instant createdAt() {
        return createdAt;
    }

    /**
     * Expiry time, or null.
     *
     * @return expiry time, or null
     */
    public Instant expiresAt() {
        return expiresAt;
    }

    /**
     * One more SMS can be requested.
     *
     * @return one more SMS can be requested
     */
    public boolean canRequestAnother() {
        return canRequestAnother;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderInfo)) {
            return false;
        }
        OrderInfo other = (OrderInfo) o;
        return orderId == other.orderId
                && Objects.equals(phoneNumber, other.phoneNumber)
                && serviceId == other.serviceId
                && Objects.equals(platform, other.platform)
                && Objects.equals(country, other.country)
                && Objects.equals(status, other.status)
                && Objects.equals(code, other.code)
                && Objects.equals(price, other.price)
                && Objects.equals(createdAt, other.createdAt)
                && Objects.equals(expiresAt, other.expiresAt)
                && canRequestAnother == other.canRequestAnother;
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, phoneNumber, serviceId, platform, country, status, code, price, createdAt, expiresAt, canRequestAnother);
    }

    @Override
    public String toString() {
        return "OrderInfo{" + "orderId=" + orderId + ", phoneNumber=" + phoneNumber + ", serviceId=" + serviceId + ", platform=" + platform + ", country=" + country + ", status=" + status + ", code=" + code + ", price=" + price + ", createdAt=" + createdAt + ", expiresAt=" + expiresAt + ", canRequestAnother=" + canRequestAnother + "}";
    }
}
