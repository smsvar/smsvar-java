package com.smsvar;

import java.math.BigDecimal;

/** Optional parameters of {@link SmsvarClient#buyNumber(int, BuyOptions)}. */
public final class BuyOptions {
    private BigDecimal maxPrice;
    private BigDecimal tier;
    private String scenario;

    /** Creates options without a max price, tier or scenario. */
    public BuyOptions() {
    }

    /**
     * Highest price you accept (TRY). If the live price is higher, nothing is charged and
     * {@link SmsvarException} "price_changed" is thrown with {@link SmsvarException#getNewPrice()}.
     *
     * @param maxPrice greater than 0
     * @return these options
     */
    public BuyOptions maxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
        return this;
    }

    /**
     * Highest price you accept (TRY).
     *
     * @param maxPrice greater than 0
     * @return these options
     */
    public BuyOptions maxPrice(double maxPrice) {
        return maxPrice(BigDecimal.valueOf(maxPrice));
    }

    /**
     * Buy at a price tier from {@link SmsvarClient#getPriceOptions(int)}.
     *
     * @param tier tier key
     * @return these options
     */
    public BuyOptions tier(BigDecimal tier) {
        this.tier = tier;
        return this;
    }

    /**
     * Buy at a price tier from {@link SmsvarClient#getPriceOptions(int)}.
     *
     * @param tier tier key
     * @return these options
     */
    public BuyOptions tier(double tier) {
        return tier(BigDecimal.valueOf(tier));
    }

    /**
     * Test mode only: no_sms, no_numbers, no_balance or price_changed.
     *
     * @param scenario scenario name
     * @return these options
     */
    public BuyOptions scenario(String scenario) {
        this.scenario = scenario;
        return this;
    }

    BigDecimal maxPrice() {
        return maxPrice;
    }

    BigDecimal tier() {
        return tier;
    }

    String scenario() {
        return scenario;
    }
}
