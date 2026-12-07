package com.smsvar;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * Client for the SMSVAR SMS verification API. Thread-safe; create one and reuse it.
 *
 * <pre>{@code
 * SmsvarClient client = new SmsvarClient("YOUR_API_KEY");
 * Order order = client.buyNumber(1146, new BuyOptions().maxPrice(40));
 * Sms sms = client.waitForSms(order.orderId());
 * System.out.println(sms.code());
 * }</pre>
 *
 * <p>Use {@link #sandbox()} to try every method for free: numbers are fictional, a code arrives
 * after about 15 seconds and nothing is charged. Every failure throws {@link SmsvarException}.
 */
public final class SmsvarClient {
    /** Version of this SDK. */
    public static final String VERSION = "1.0.0";
    /** Address of the API. */
    public static final String DEFAULT_BASE_URL = "https://smsvar.com/api/";
    /** API key of test mode. */
    public static final String SANDBOX_KEY = "sandbox";

    private static final List<String> LANGUAGES = Arrays.asList("tr", "en", "zh", "pt", "es");

    private final String apiKey;
    private final String baseUrl;
    private final String lang;
    private final int timeoutMillis;
    private final int maxRetries;
    private final String userAgent;

    /**
     * A client with default options.
     *
     * @param apiKey API key from the Profile page of the panel, or {@link #SANDBOX_KEY}; null for catalog methods only
     */
    public SmsvarClient(String apiKey) {
        this(builder().apiKey(apiKey));
    }

    private SmsvarClient(Builder b) {
        this.apiKey = b.apiKey;
        this.baseUrl = b.baseUrl.endsWith("/") ? b.baseUrl : b.baseUrl + "/";
        this.lang = b.lang;
        this.timeoutMillis = (int) Math.min(Integer.MAX_VALUE, b.timeout.toMillis());
        this.maxRetries = Math.max(0, b.maxRetries);
        String sdk = "smsvar-java/" + VERSION;
        this.userAgent = b.userAgent == null || b.userAgent.trim().isEmpty() ? sdk : b.userAgent.trim() + " " + sdk;
    }

    /**
     * A client in test mode (API key "sandbox").
     *
     * @return a client in test mode (API key "sandbox")
     */
    public static SmsvarClient sandbox() {
        return new SmsvarClient(SANDBOX_KEY);
    }

    /**
     * A builder for the other options.
     *
     * @return a builder for the other options
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Options of {@link SmsvarClient}. */
    public static final class Builder {
        private String apiKey;
        private String baseUrl = DEFAULT_BASE_URL;
        private String lang = "en";
        private Duration timeout = Duration.ofSeconds(30);
        private int maxRetries = 2;
        private String userAgent;

        private Builder() {
        }

        /**
         * Sets the API key.
         *
         * @param apiKey API key from the Profile page of the panel, or {@link #SANDBOX_KEY} for test mode
         * @return this builder
         */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /**
         * Sets the API address.
         *
         * @param baseUrl address of the API (default {@link #DEFAULT_BASE_URL})
         * @return this builder
         */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * Sets the language of error messages.
         *
         * @param lang language of error messages: tr, en (default), zh, pt or es
         * @return this builder
         */
        public Builder lang(String lang) {
            this.lang = lang;
            return this;
        }

        /**
         * Sets the time limit of each request.
         *
         * @param timeout connect and read time limit of each request (default 30 seconds)
         * @return this builder
         */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /**
         * Sets how many times read-only calls are retried.
         *
         * @param maxRetries retries of read-only calls on network errors, HTTP 429 and 5xx (default 2);
         * buying, cancelling, finishing and requesting another SMS are never retried
         * @return this builder
         */
        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        /**
         * Adds your app name to the User-Agent header.
         *
         * @param userAgent your app name, sent before smsvar-java/x.y.z in the User-Agent header
         * @return this builder
         */
        public Builder userAgent(String userAgent) {
            this.userAgent = userAgent;
            return this;
        }

        /**
         * Creates the client.
         *
         * @return the client
         * @throws IllegalArgumentException for an unknown language, an empty base URL or a timeout of zero
         */
        public SmsvarClient build() {
            if (!LANGUAGES.contains(lang)) {
                throw new IllegalArgumentException("lang must be one of: " + String.join(", ", LANGUAGES));
            }
            if (baseUrl == null || baseUrl.trim().isEmpty()) {
                throw new IllegalArgumentException("baseUrl is required");
            }
            if (timeout == null || timeout.isZero() || timeout.isNegative()) {
                throw new IllegalArgumentException("timeout must be greater than zero");
            }
            return new SmsvarClient(this);
        }
    }

    // ------------------------------------------------------------ catalog (no key needed)

    /**
     * Platforms on sale, most used first.
     *
     * @return platforms on sale, most used first
     */
    public List<Platform> listPlatforms() {
        List<Platform> out = new ArrayList<>();
        for (Map<String, Object> r : Json.rows(request("getCategories", null, true))) {
            out.add(new Platform(Json.intValue(r.get("id"), 0), Json.text(r.get("name"))));
        }
        return out;
    }

    /**
     * Lists the countries of a platform.
     *
     * @param platformId id from {@link #listPlatforms()}
     * @return countries of the platform with live price and stock; recommended countries have a rank (1 is best)
     */
    public List<CountryOffer> listCountries(int platformId) {
        List<CountryOffer> out = new ArrayList<>();
        for (Map<String, Object> r : Json.rows(request("getServicesLive/" + platformId, null, true))) {
            out.add(new CountryOffer(Json.intValue(r.get("id"), 0), Json.text(r.get("name")), orZero(Json.decimal(r.get("price"))),
                    Json.intValue(r.get("stock"), 0), Json.integer(r.get("recommended")), Json.string(r.get("iso2"))));
        }
        return out;
    }

    /**
     * Gets the live price of one country offer.
     *
     * @param serviceId service id from {@link #listCountries(int)}
     * @return live price and stock of one country offer
     */
    public ServicePrice getPrice(int serviceId) {
        Map<String, Object> r = Json.object(request("getServiceDetails/" + serviceId, null, true));
        return new ServicePrice(Json.intValue(r.get("id"), serviceId), orZero(Json.decimal(r.get("price"))), Json.intValue(r.get("stock"), 0));
    }

    // ------------------------------------------------------------ account

    /**
     * Balance of the account.
     *
     * @return balance of the account
     */
    public Balance getBalance() {
        Map<String, Object> r = Json.object(keyed("getBalance", null, true));
        return new Balance(orZero(Json.decimal(r.get("balance"))), orZero(Json.decimal(r.get("total_spent"))));
    }

    /**
     * Gets the optional price tiers of an offer.
     *
     * @param serviceId service id
     * @return optional price tiers; pass a tier's key to {@link BuyOptions#tier(BigDecimal)} to pay that price
     */
    public PriceOptions getPriceOptions(int serviceId) {
        Map<String, Object> r = Json.object(keyed("getServiceOffers/" + serviceId, null, true));
        List<PriceTier> tiers = new ArrayList<>();
        for (Map<String, Object> t : Json.rows(r.get("tiers"))) {
            tiers.add(new PriceTier(orZero(Json.decimal(t.get("tier_key"))), orZero(Json.decimal(t.get("price"))), Json.intValue(t.get("stock"), 0)));
        }
        return new PriceOptions(Json.decimal(r.get("auto_price")), tiers);
    }

    // ------------------------------------------------------------ orders

    /**
     * Buys a number at the live price. See {@link #buyNumber(int, BuyOptions)}.
     *
     * @param serviceId service id from {@link #listCountries(int)}
     * @return the order
     */
    public Order buyNumber(int serviceId) {
        return buyNumber(serviceId, null);
    }

    /**
     * Buys a number; the price is taken from your balance. Never retried automatically: after a
     * network error, check {@link #listOrders()} before buying again.
     *
     * @param serviceId service id from {@link #listCountries(int)}
     * @param options   max price, price tier and test scenario; may be null
     * @return the order
     * @throws IllegalArgumentException when the max price is not greater than 0
     */
    public Order buyNumber(int serviceId, BuyOptions options) {
        Map<String, String> query = new LinkedHashMap<>();
        if (options != null && options.maxPrice() != null) {
            if (options.maxPrice().signum() <= 0) {
                throw new IllegalArgumentException("maxPrice must be greater than 0");
            }
            query.put("max_price", decimal(options.maxPrice()));
        }
        if (options != null && options.tier() != null) {
            query.put("tier", decimal(options.tier()));
        }
        if (options != null && options.scenario() != null && !options.scenario().isEmpty()) {
            query.put("scenario", options.scenario());
        }
        Map<String, Object> r = Json.object(keyed("getNumber/" + serviceId, query, false));
        Long id = Json.longValue(r.get("number_id"));
        return new Order(id == null ? 0 : id, Json.text(r.get("number")), Json.decimal(r.get("price")), Json.time(r.get("expires_at")));
    }

    /**
     * Gets the state of an order.
     *
     * @param orderId order id
     * @return state of the order and the code if it arrived; poll every 5 to 10 seconds
     */
    public Sms getSms(long orderId) {
        Map<String, Object> r = Json.object(keyed("getMessage/" + orderId, null, true));
        List<SmsMessage> messages = new ArrayList<>();
        for (Map<String, Object> m : Json.rows(r.get("messages"))) {
            messages.add(new SmsMessage(Json.string(m.get("code")), Json.string(m.get("text")), Json.string(m.get("date"))));
        }
        Long id = Json.longValue(r.get("id"));
        Long repeat = Json.longValue(r.get("can_repeat"));
        return new Sms(id == null ? orderId : id, Json.status(r.get("status")), Json.string(r.get("code")), messages,
                repeat != null && repeat == 1, Json.time(r.get("expires_at")));
    }

    /**
     * Waits up to 20 minutes for the code, checking every 5 seconds. See {@link #waitForSms(long, Duration, Duration)}.
     *
     * @param orderId order id
     * @return the order with the code
     * @throws InterruptedException when the thread is interrupted while waiting
     */
    public Sms waitForSms(long orderId) throws InterruptedException {
        return waitForSms(orderId, Duration.ofMinutes(20), Duration.ofSeconds(5));
    }

    /**
     * Polls {@link #getSms(long)} until the code arrives. Throws {@link SmsvarException} "order_cancelled"
     * if the order is cancelled or expires (its price is refunded to the balance) and "timeout" after {@code timeout}.
     *
     * @param orderId  order id
     * @param timeout  how long to wait
     * @param interval time between checks
     * @return the order with the code
     * @throws InterruptedException when the thread is interrupted while waiting
     */
    public Sms waitForSms(long orderId, Duration timeout, Duration interval) throws InterruptedException {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (true) {
            Sms sms = getSms(orderId);
            if (sms.status() == OrderStatus.RECEIVED) {
                return sms;
            }
            if (sms.status() == OrderStatus.CANCELLED) {
                throw new SmsvarException(ErrorCodes.ORDER_CANCELLED, "The order was cancelled or expired; its price was refunded to the balance.");
            }
            long left = deadline - System.nanoTime();
            if (left <= 0) {
                throw new SmsvarException(ErrorCodes.TIMEOUT, "No SMS arrived within " + decimal(BigDecimal.valueOf(timeout.toMillis()).movePointLeft(3)) + " seconds.");
            }
            Thread.sleep(Math.max(1, Math.min(interval.toMillis(), left / 1_000_000)));
        }
    }

    /**
     * Asks for one more SMS to the same number at no extra cost (when {@link Sms#canRequestAnother()} is true).
     *
     * @param orderId order id
     */
    public void requestAnotherSms(long orderId) {
        keyed("requestAnotherSms/" + orderId, null, false);
    }

    /**
     * Closes an order after using its code.
     *
     * @param orderId order id
     */
    public void finishOrder(long orderId) {
        keyed("finishActivation/" + orderId, null, false);
    }

    /**
     * Cancels an order that has no code and refunds its price to the balance. Allowed from 2 to 10 minutes
     * after purchase; before that "cancel_too_early" with {@link SmsvarException#getRetryAfter()}. An order
     * without a code is cancelled automatically when it expires.
     *
     * @param orderId order id
     */
    public void cancelOrder(long orderId) {
        keyed("cancelNumber/" + orderId, null, false);
    }

    /**
     * All your orders, newest first.
     *
     * @return all your orders, newest first
     */
    public List<OrderInfo> listOrders() {
        return orders(null);
    }

    /**
     * Lists your orders page by page.
     *
     * @param limit  at most 500
     * @param offset rows to skip
     * @return your orders, newest first
     */
    public List<OrderInfo> listOrders(int limit, int offset) {
        Map<String, String> query = new LinkedHashMap<>();
        query.put("limit", String.valueOf(Math.max(1, Math.min(500, limit))));
        query.put("offset", String.valueOf(Math.max(0, offset)));
        return orders(query);
    }

    private List<OrderInfo> orders(Map<String, String> query) {
        Map<String, Object> r = Json.object(keyed("getActivations", query, true));
        List<OrderInfo> out = new ArrayList<>();
        for (Map<String, Object> x : Json.rows(r.get("data"))) {
            Long id = Json.longValue(x.get("id"));
            Long repeat = Json.longValue(x.get("can_repeat"));
            out.add(new OrderInfo(id == null ? 0 : id, Json.text(x.get("number")), Json.intValue(x.get("service_id"), 0),
                    Json.text(x.get("category_name")), Json.text(x.get("service_name")), Json.status(x.get("status")),
                    Json.string(x.get("message")), Json.decimal(x.get("buy_price")), Json.time(x.get("time")),
                    Json.time(x.get("expires_at")), repeat != null && repeat == 1));
        }
        return out;
    }

    // ------------------------------------------------------------ HTTP

    private Object keyed(String path, Map<String, String> query, boolean retry) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new SmsvarException(ErrorCodes.INVALID_API_KEY, "This method needs an API key. Get it on the Profile page of the panel.");
        }
        return request(encode(apiKey).replace("+", "%20") + "/" + path, query, retry);
    }

    private Object request(String path, Map<String, String> query, boolean retry) {
        StringBuilder url = new StringBuilder(baseUrl).append(path).append('?');
        if (query != null) {
            for (Map.Entry<String, String> e : query.entrySet()) {
                url.append(encode(e.getKey())).append('=').append(encode(e.getValue())).append('&');
            }
        }
        url.append("lang=").append(lang);
        int attempts = 1 + (retry ? maxRetries : 0);
        for (int attempt = 0; ; attempt++) {
            try {
                return send(url.toString());
            } catch (SmsvarException e) {
                Integer status = e.getHttpStatus();
                boolean temporary = ErrorCodes.NETWORK_ERROR.equals(e.getCode()) || (status != null && (status == 429 || status >= 500));
                if (!temporary || attempt >= attempts - 1) {
                    throw e;
                }
                try {
                    Thread.sleep(500L << attempt);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }

    private Object send(String url) {
        HttpURLConnection connection = null;
        int status;
        byte[] body;
        try {
            connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(timeoutMillis);
            connection.setReadTimeout(timeoutMillis);
            connection.setRequestProperty("User-Agent", userAgent);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Accept-Encoding", "gzip");
            status = connection.getResponseCode();
            InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            if (stream != null && "gzip".equalsIgnoreCase(connection.getContentEncoding())) {
                stream = new GZIPInputStream(stream);
            }
            body = read(stream);
        } catch (SocketTimeoutException e) {
            throw new SmsvarException(ErrorCodes.NETWORK_ERROR, "Could not reach the SMSVAR API: timed out", null, null, null);
        } catch (IOException | IllegalArgumentException e) {
            String reason = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            if (apiKey != null && !apiKey.isEmpty()) {
                reason = reason.replace(apiKey, "***");
            }
            throw new SmsvarException(ErrorCodes.NETWORK_ERROR, "Could not reach the SMSVAR API: " + reason, null, null, null);
        } finally {
            if (connection != null && Thread.currentThread().isInterrupted()) {
                connection.disconnect();
            }
        }
        return decode(status, new String(body, StandardCharsets.UTF_8));
    }

    private static byte[] read(InputStream stream) throws IOException {
        if (stream == null) {
            return new byte[0];
        }
        try (InputStream in = stream) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        }
    }

    private static Object decode(int status, String body) {
        String text = body.trim();
        Object data = null;
        if (!text.isEmpty()) {
            try {
                data = Json.parse(text);
            } catch (IllegalArgumentException e) {
                data = null;
            }
        }
        if (data == null) {
            String snippet = text.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
            if (snippet.codePointCount(0, snippet.length()) > 160) {
                snippet = snippet.substring(0, snippet.offsetByCodePoints(0, 160));
            }
            String hint = text.contains("One moment") ? " The request may have been blocked by a firewall; send a descriptive User-Agent." : "";
            throw new SmsvarException(ErrorCodes.INVALID_RESPONSE,
                    "Unexpected response (HTTP " + status + "): " + (snippet.isEmpty() ? "empty body" : snippet) + hint, status, null, null);
        }
        if (data instanceof Map) {
            Map<String, Object> obj = Json.object(data);
            Object codeValue = obj.get("error_code");
            String code = codeValue instanceof String ? (String) codeValue : "";
            Object error = obj.get("error");
            boolean failed = Boolean.FALSE.equals(obj.get("success")) || (error instanceof String && !((String) error).trim().isEmpty());
            if (!code.isEmpty() || failed || status >= 400) {
                String message = "Request failed (HTTP " + status + ").";
                for (String key : new String[] {"message", "error", "title"}) {
                    Object value = obj.get(key);
                    if (value instanceof String && !((String) value).trim().isEmpty()) {
                        message = (String) value;
                        break;
                    }
                }
                if (code.isEmpty()) {
                    code = status >= 400 ? ErrorCodes.HTTP_ERROR : ErrorCodes.REQUEST_FAILED;
                }
                throw new SmsvarException(code, message, status, obj, null);
            }
        } else if (status >= 400) {
            throw new SmsvarException(ErrorCodes.HTTP_ERROR, "Request failed (HTTP " + status + ").", status, null, null);
        }
        return data;
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String decimal(BigDecimal value) {
        BigDecimal rounded = value.setScale(4, java.math.RoundingMode.HALF_UP).stripTrailingZeros();
        return rounded.scale() < 0 ? rounded.setScale(0).toPlainString() : rounded.toPlainString();
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
