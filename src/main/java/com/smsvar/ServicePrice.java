package com.smsvar;

import java.math.BigDecimal;
import java.util.Objects;

/** Live price and stock of one country offer. */
public final class ServicePrice {
    private final int serviceId;
    private final BigDecimal price;
    private final int stock;

    ServicePrice(int serviceId, BigDecimal price, int stock) {
        this.serviceId = serviceId;
        this.price = price;
        this.stock = stock;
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
     * Live price in Turkish lira (TRY).
     *
     * @return live price in Turkish lira (TRY)
     */
    public BigDecimal price() {
        return price;
    }

    /**
     * Numbers in stock.
     *
     * @return numbers in stock
     */
    public int stock() {
        return stock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServicePrice)) {
            return false;
        }
        ServicePrice other = (ServicePrice) o;
        return serviceId == other.serviceId
                && Objects.equals(price, other.price)
                && stock == other.stock;
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceId, price, stock);
    }

    @Override
    public String toString() {
        return "ServicePrice{" + "serviceId=" + serviceId + ", price=" + price + ", stock=" + stock + "}";
    }
}
