package com.smsvar;

import java.math.BigDecimal;
import java.util.Objects;

/** Balance of the account in Turkish lira (TRY). */
public final class Balance {
    private final BigDecimal balance;
    private final BigDecimal totalSpent;

    Balance(BigDecimal balance, BigDecimal totalSpent) {
        this.balance = balance;
        this.totalSpent = totalSpent;
    }

    /**
     * Current balance.
     *
     * @return current balance
     */
    public BigDecimal balance() {
        return balance;
    }

    /**
     * Total spent.
     *
     * @return total spent
     */
    public BigDecimal totalSpent() {
        return totalSpent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Balance)) {
            return false;
        }
        Balance other = (Balance) o;
        return Objects.equals(balance, other.balance)
                && Objects.equals(totalSpent, other.totalSpent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(balance, totalSpent);
    }

    @Override
    public String toString() {
        return "Balance{" + "balance=" + balance + ", totalSpent=" + totalSpent + "}";
    }
}
