package com.smsvar;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Price tiers of an offer. */
public final class PriceOptions {
    private final BigDecimal autoPrice;
    private final List<PriceTier> tiers;

    PriceOptions(BigDecimal autoPrice, List<PriceTier> tiers) {
        this.autoPrice = autoPrice;
        this.tiers = Collections.unmodifiableList(tiers);
    }

    /**
     * Price without a tier, or null.
     *
     * @return price without a tier, or null
     */
    public BigDecimal autoPrice() {
        return autoPrice;
    }

    /**
     * Optional price tiers.
     *
     * @return optional price tiers
     */
    public List<PriceTier> tiers() {
        return tiers;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PriceOptions)) {
            return false;
        }
        PriceOptions other = (PriceOptions) o;
        return Objects.equals(autoPrice, other.autoPrice)
                && Objects.equals(tiers, other.tiers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(autoPrice, tiers);
    }

    @Override
    public String toString() {
        return "PriceOptions{" + "autoPrice=" + autoPrice + ", tiers=" + tiers + "}";
    }
}
