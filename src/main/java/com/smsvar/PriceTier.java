package com.smsvar;

import java.math.BigDecimal;
import java.util.Objects;

/** An optional price level. Pass {@link #tier()} to {@link BuyOptions#tier(BigDecimal)} to pay that price. */
public final class PriceTier {
    private final BigDecimal tier;
    private final BigDecimal price;
    private final int stock;

    PriceTier(BigDecimal tier, BigDecimal price, int stock) {
        this.tier = tier;
        this.price = price;
        this.stock = stock;
    }

    /**
     * Tier key.
     *
     * @return tier key
     */
    public BigDecimal tier() {
        return tier;
    }

    /**
     * Price of the tier (TRY).
     *
     * @return price of the tier (TRY)
     */
    public BigDecimal price() {
        return price;
    }

    /**
     * Numbers in stock at this price.
     *
     * @return numbers in stock at this price
     */
    public int stock() {
        return stock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PriceTier)) {
            return false;
        }
        PriceTier other = (PriceTier) o;
        return Objects.equals(tier, other.tier)
                && Objects.equals(price, other.price)
                && stock == other.stock;
    }

    @Override
    public int hashCode() {
        return Objects.hash(tier, price, stock);
    }

    @Override
    public String toString() {
        return "PriceTier{" + "tier=" + tier + ", price=" + price + ", stock=" + stock + "}";
    }
}
