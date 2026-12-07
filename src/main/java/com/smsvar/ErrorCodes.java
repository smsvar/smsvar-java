package com.smsvar;

/** Error codes of {@link SmsvarException#getCode()}. */
public final class ErrorCodes {
    /** Wrong or reset API key. */
    public static final String INVALID_API_KEY = "invalid_api_key";
    /** The account is restricted (HTTP 403); contact support. */
    public static final String ACCOUNT_RESTRICTED = "account_restricted";
    /** Unknown service id. */
    public static final String SERVICE_NOT_FOUND = "service_not_found";
    /** The service is not on sale right now. */
    public static final String SERVICE_UNAVAILABLE = "service_unavailable";
    /** No numbers in stock for this offer right now. */
    public static final String NO_NUMBERS = "no_numbers";
    /** The price tier is no longer available. */
    public static final String TIER_UNAVAILABLE = "tier_unavailable";
    /** The live price is above the max price; nothing was charged. */
    public static final String PRICE_CHANGED = "price_changed";
    /** The balance is lower than the price. */
    public static final String INSUFFICIENT_BALANCE = "insufficient_balance";
    /** Try again in a few minutes. */
    public static final String TEMPORARILY_UNAVAILABLE = "temporarily_unavailable";
    /** Try again in a few minutes. */
    public static final String INTERNAL_ERROR = "internal_error";
    /** No such order in this account. */
    public static final String ORDER_NOT_FOUND = "order_not_found";
    /** The order has expired. */
    public static final String ORDER_EXPIRED = "order_expired";
    /** The code has arrived; the order cannot be cancelled. */
    public static final String ALREADY_COMPLETED = "already_completed";
    /** The order is already cancelled. */
    public static final String ALREADY_CANCELLED = "already_cancelled";
    /** Cancelling opens 2 minutes after purchase. */
    public static final String CANCEL_TOO_EARLY = "cancel_too_early";
    /** 10 minutes have passed; an order without a code is refunded when it expires. */
    public static final String CANCEL_WINDOW_CLOSED = "cancel_window_closed";
    /** The order cannot be cancelled. */
    public static final String CANCEL_NOT_ALLOWED = "cancel_not_allowed";
    /** The order could not be cancelled; contact support. */
    public static final String CANCEL_FAILED = "cancel_failed";
    /** Another SMS cannot be requested for this order. */
    public static final String REPEAT_NOT_AVAILABLE = "repeat_not_available";
    /** Another SMS could not be requested right now. */
    public static final String REPEAT_FAILED = "repeat_failed";
    /** Only orders with a code can be finished. */
    public static final String FINISH_NOT_ALLOWED = "finish_not_allowed";
    /** Not supported for this order. */
    public static final String NOT_SUPPORTED = "not_supported";
    /** A parameter is not valid. */
    public static final String INVALID_PARAMETER = "invalid_parameter";
    /** waitForSms: no SMS within the timeout. */
    public static final String TIMEOUT = "timeout";
    /** waitForSms: the order was cancelled or expired. */
    public static final String ORDER_CANCELLED = "order_cancelled";
    /** The API could not be reached. */
    public static final String NETWORK_ERROR = "network_error";
    /** The API did not answer with JSON. */
    public static final String INVALID_RESPONSE = "invalid_response";
    /** HTTP 4xx/5xx without an error code. */
    public static final String HTTP_ERROR = "http_error";
    /** A failed response without an error code. */
    public static final String REQUEST_FAILED = "request_failed";

    private ErrorCodes() {
    }
}
