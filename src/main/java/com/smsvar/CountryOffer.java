package com.smsvar;

import java.math.BigDecimal;
import java.util.Objects;

/** One country of a platform. Buy it with {@link #serviceId()}. */
public final class CountryOffer {
    private final int serviceId;
    private final String country;
    private final BigDecimal price;
    private final int stock;
    private final Integer recommended;
    private final String iso2;

    CountryOffer(int serviceId, String country, BigDecimal price, int stock, Integer recommended, String iso2) {
        this.serviceId = serviceId;
        this.country = country;
        this.price = price;
        this.stock = stock;
        this.recommended = recommended;
        this.iso2 = iso2;
    }

    /**
     * Service id for {@link SmsvarClient#buyNumber(int, BuyOptions)}.
     *
     * @return service id for {@link SmsvarClient#buyNumber(int, BuyOptions)}
     */
    public int serviceId() {
        return serviceId;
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

    /**
     * Rank of a recommended country (1 is best), or null.
     *
     * @return rank of a recommended country (1 is best), or null
     */
    public Integer recommended() {
        return recommended;
    }

    /**
     * ISO 3166-1 alpha-2 code of recommended countries, or null.
     *
     * @return iSO 3166-1 alpha-2 code of recommended countries, or null
     */
    public String iso2() {
        return iso2;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CountryOffer)) {
            return false;
        }
        CountryOffer other = (CountryOffer) o;
        return serviceId == other.serviceId
                && Objects.equals(country, other.country)
                && Objects.equals(price, other.price)
                && stock == other.stock
                && Objects.equals(recommended, other.recommended)
                && Objects.equals(iso2, other.iso2);
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceId, country, price, stock, recommended, iso2);
    }

    @Override
    public String toString() {
        return "CountryOffer{" + "serviceId=" + serviceId + ", country=" + country + ", price=" + price + ", stock=" + stock + ", recommended=" + recommended + ", iso2=" + iso2 + "}";
    }
}
