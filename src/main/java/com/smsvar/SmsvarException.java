package com.smsvar;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Collections;
import java.util.Map;

/**
 * Thrown for every failed request. Branch on {@link #getCode()} (see {@link ErrorCodes}); the
 * message follows the client language.
 */
public final class SmsvarException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String code;
    private final Integer httpStatus;
    private final transient Map<String, Object> response;

    SmsvarException(String code, String message) {
        this(code, message, null, null, null);
    }

    SmsvarException(String code, String message, Integer httpStatus, Map<String, Object> response, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.httpStatus = httpStatus;
        this.response = response == null ? Collections.<String, Object>emptyMap() : Collections.unmodifiableMap(response);
    }

    /**
     * Stable error code, for example "price_changed".
     *
     * @return stable error code, for example "price_changed"
     */
    public String getCode() {
        return code;
    }

    /**
     * HTTP status of the response, or null when no response was received.
     *
     * @return hTTP status of the response, or null when no response was received
     */
    public Integer getHttpStatus() {
        return httpStatus;
    }

    /**
     * Raw JSON body of the error response (numbers are BigDecimal).
     *
     * @return raw JSON body of the error response (numbers are BigDecimal)
     */
    public Map<String, Object> getResponse() {
        return response;
    }

    /**
     * Current price for "price_changed"; buy again with it as max price to accept it.
     *
     * @return current price for "price_changed"; buy again with it as max price to accept it
     */
    public BigDecimal getNewPrice() {
        BigDecimal value = Json.decimal(response.get("new_price"));
        return value != null ? value : Json.decimal(response.get("yeni_fiyat"));
    }

    /**
     * Time until the order can be cancelled, for "cancel_too_early".
     *
     * @return time until the order can be cancelled, for "cancel_too_early"
     */
    public Duration getRetryAfter() {
        BigDecimal seconds = Json.decimal(response.get("retry_after"));
        return seconds == null ? null : Duration.ofMillis(seconds.movePointRight(3).longValue());
    }

    /**
     * Price of the number, for "insufficient_balance".
     *
     * @return price of the number, for "insufficient_balance"
     */
    public BigDecimal getPrice() {
        return Json.decimal(response.get("price"));
    }

    /**
     * Balance at the time of the request, for "insufficient_balance".
     *
     * @return balance at the time of the request, for "insufficient_balance"
     */
    public BigDecimal getBalance() {
        return Json.decimal(response.get("balance"));
    }

    @Override
    public String toString() {
        return "SmsvarException{code=" + code + ", httpStatus=" + httpStatus + ", message=" + getMessage() + "}";
    }
}
