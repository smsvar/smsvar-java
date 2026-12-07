// Tests against the mock API (tests/mock_server.py, started automatically; needs python3).
//
//     javac --release 8 -d build/classes src/main/java/com/smsvar/*.java
//     java -cp build/classes tests/SmsvarClientTest.java
//
// Set SMSVAR_MOCK_URL (for example http://127.0.0.1:8787/api/) to use a running mock instead.

import com.smsvar.*;

import java.io.InputStream;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class SmsvarClientTest {
    static String base;

    interface Body {
        void run() throws Exception;
    }

    static SmsvarClient client(String key) {
        return SmsvarClient.builder().apiKey(key).baseUrl(base).build();
    }

    static String last() throws Exception {
        try (InputStream in = URI.create(base.replaceAll("api/$", "") + "__last").toURL().openStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static int count() throws Exception {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"count\": (\\d+)").matcher(last());
        if (!m.find()) {
            throw new AssertionError("no count in /__last");
        }
        return Integer.parseInt(m.group(1));
    }

    static void same(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected " + expected + ", got " + actual);
        }
    }

    static void contains(String text, String part) {
        if (!text.contains(part)) {
            throw new AssertionError("'" + part + "' not in " + text);
        }
    }

    static SmsvarException fails(String code, Body body) throws Exception {
        try {
            body.run();
        } catch (SmsvarException e) {
            same(code, e.getCode());
            return e;
        }
        throw new AssertionError("expected error " + code);
    }

    static void illegal(Body body) throws Exception {
        try {
            body.run();
        } catch (IllegalArgumentException e) {
            return;
        }
        throw new AssertionError("expected IllegalArgumentException");
    }

    static BigDecimal d(String value) {
        return new BigDecimal(value);
    }

    public static void main(String[] args) throws Exception {
        base = System.getenv("SMSVAR_MOCK_URL");
        Process server = null;
        if (base == null || base.isEmpty()) {
            int port;
            try (ServerSocket socket = new ServerSocket(0)) {
                port = socket.getLocalPort();
            }
            String python = System.getenv("PYTHON") != null ? System.getenv("PYTHON") : "python3";
            server = new ProcessBuilder(python, "tests/mock_server.py", String.valueOf(port)).redirectErrorStream(true).start();
            base = "http://127.0.0.1:" + port + "/api/";
            boolean ready = false;
            for (int i = 0; i < 100 && !ready; i++) {
                try (InputStream in = URI.create(base + "getCategories").toURL().openStream()) {
                    ready = true;
                } catch (Exception e) {
                    Thread.sleep(50);
                }
            }
            if (!ready) {
                server.destroy();
                System.err.println("mock server did not start");
                System.exit(1);
            }
        }

        List<Object[]> tests = new ArrayList<>();
        tests.add(new Object[] {"platforms", (Body) () -> {
            Platform p = client(null).listPlatforms().get(0);
            same(Arrays.asList(3, "Whatsapp"), Arrays.asList(p.id(), p.name()));
        }});
        tests.add(new Object[] {"countries", (Body) () -> {
            List<CountryOffer> offers = client(null).listCountries(3);
            same(4, offers.size());
            CountryOffer best = offers.stream().filter(o -> Integer.valueOf(1).equals(o.recommended())).findFirst().get();
            same(Arrays.asList(1146, "ID", 1520), Arrays.asList(best.serviceId(), best.iso2(), best.stock()));
            CountryOffer kenya = offers.stream().filter(o -> o.country().equals("Kenya")).findFirst().get();
            same(0, d("20.10").compareTo(kenya.price()));
            same(Arrays.asList(40, null), Arrays.asList(kenya.stock(), kenya.recommended()));
            same(0, client(null).listCountries(99).size());
        }});
        tests.add(new Object[] {"price and options", (Body) () -> {
            same(d("27.26"), client(null).getPrice(1146).price());
            fails(ErrorCodes.SERVICE_NOT_FOUND, () -> client(null).getPrice(424242));
            PriceOptions options = client("TESTKEY").getPriceOptions(1146);
            same(d("27.26"), options.autoPrice());
            same(Arrays.asList(d("0.1"), d("0.25")), Arrays.asList(options.tiers().get(0).tier(), options.tiers().get(1).tier()));
        }});
        tests.add(new Object[] {"balance", (Body) () -> {
            Balance b = client("TESTKEY").getBalance();
            same(0, d("250").compareTo(b.balance()));
            same(0, d("1240.5").compareTo(b.totalSpent()));
        }});
        tests.add(new Object[] {"invalid key", (Body) () -> {
            fails(ErrorCodes.INVALID_API_KEY, () -> client("WRONG").getBalance());
            fails(ErrorCodes.INVALID_API_KEY, () -> client("WRONG").listOrders());
            fails(ErrorCodes.INVALID_API_KEY, () -> client(null).getBalance());
        }});
        tests.add(new Object[] {"restricted", (Body) () -> {
            SmsvarException e = fails(ErrorCodes.ACCOUNT_RESTRICTED, () -> client("RESTRICTED").getBalance());
            same(403, e.getHttpStatus());
            same("account_restricted", e.getResponse().get("error"));
        }});
        tests.add(new Object[] {"html response", (Body) () -> {
            SmsvarClient c = SmsvarClient.builder().apiKey("HTMLKEY").baseUrl(base).maxRetries(0).build();
            SmsvarException e = fails(ErrorCodes.INVALID_RESPONSE, c::getBalance);
            same(503, e.getHttpStatus());
            contains(e.getMessage(), "firewall");
        }});
        tests.add(new Object[] {"busy answer", (Body) () -> {
            int before = count();
            SmsvarClient reader = SmsvarClient.builder().apiKey("BUSYKEY").baseUrl(base).maxRetries(1).build();
            SmsvarException e = fails(ErrorCodes.TEMPORARILY_UNAVAILABLE, reader::getBalance);
            same(503, e.getHttpStatus());
            same(2, count() - before);
            SmsvarClient buyer = SmsvarClient.builder().apiKey("BUSYKEY").baseUrl(base).maxRetries(2).build();
            fails(ErrorCodes.TEMPORARILY_UNAVAILABLE, () -> buyer.buyNumber(1146));
            same(3, count() - before);
        }});
        tests.add(new Object[] {"price changed", (Body) () -> {
            SmsvarException e = fails(ErrorCodes.PRICE_CHANGED, () -> client("TESTKEY").buyNumber(1146, new BuyOptions().maxPrice(10)));
            same(d("27.26"), e.getNewPrice());
        }});
        tests.add(new Object[] {"buy errors", (Body) () -> {
            fails(ErrorCodes.NO_NUMBERS, () -> client("TESTKEY").buyNumber(7001));
            SmsvarException e = fails(ErrorCodes.INSUFFICIENT_BALANCE, () -> client("TESTKEY").buyNumber(9000));
            same(0, d("300").compareTo(e.getPrice()));
            same(0, d("250").compareTo(e.getBalance()));
            fails(ErrorCodes.TIER_UNAVAILABLE, () -> client("TESTKEY").buyNumber(1146, new BuyOptions().tier(0.3)));
            illegal(() -> client("TESTKEY").buyNumber(1146, new BuyOptions().maxPrice(0)));
        }});
        tests.add(new Object[] {"buy and wait", (Body) () -> {
            SmsvarClient c = client("TESTKEY");
            Order order = c.buyNumber(1146, new BuyOptions().maxPrice(40));
            same(true, order.orderId() > 0);
            same(Arrays.asList("6281234567890", d("27.26"), 1796413472L),
                    Arrays.asList(order.phoneNumber(), order.price(), order.expiresAt().getEpochSecond()));
            contains(last(), "\"max_price\": \"40\"");
            Sms sms = c.waitForSms(order.orderId(), Duration.ofSeconds(10), Duration.ofMillis(50));
            same(OrderStatus.RECEIVED, sms.status());
            same(Arrays.asList("482913", 1, true), Arrays.asList(sms.code(), sms.messages().size(), sms.canRequestAnother()));
            same("Your WhatsApp code: 482-913", sms.messages().get(0).text());
            c.finishOrder(order.orderId());
        }});
        tests.add(new Object[] {"tier buy", (Body) () -> {
            same(d("43.62"), client("TESTKEY").buyNumber(1146, new BuyOptions().tier(0.25)).price());
            contains(last(), "\"tier\": \"0.25\"");
        }});
        tests.add(new Object[] {"cancel", (Body) () -> {
            SmsvarException e = fails(ErrorCodes.CANCEL_TOO_EARLY, () -> client("TESTKEY").cancelOrder(601));
            same(Duration.ofSeconds(42), e.getRetryAfter());
            fails(ErrorCodes.ALREADY_COMPLETED, () -> client("TESTKEY").cancelOrder(603));
            client("TESTKEY").cancelOrder(602);
        }});
        tests.add(new Object[] {"cancelled and timeout", (Body) () -> {
            same(OrderStatus.CANCELLED, client("TESTKEY").getSms(777).status());
            fails(ErrorCodes.ORDER_CANCELLED, () -> client("TESTKEY").waitForSms(777, Duration.ofMinutes(1), Duration.ofMillis(50)));
            fails(ErrorCodes.TIMEOUT, () -> client("TESTKEY").waitForSms(888, Duration.ofMillis(300), Duration.ofMillis(50)));
            fails(ErrorCodes.ORDER_NOT_FOUND, () -> client("TESTKEY").getSms(404));
        }});
        tests.add(new Object[] {"minimal sms", (Body) () -> {
            Sms sms = client("TESTKEY").getSms(555);
            same(Arrays.asList(555L, OrderStatus.RECEIVED, "1234", 0, false, null),
                    Arrays.asList(sms.orderId(), sms.status(), sms.code(), sms.messages().size(), sms.canRequestAnother(), sms.expiresAt()));
        }});
        tests.add(new Object[] {"finish and repeat", (Body) () -> {
            fails(ErrorCodes.FINISH_NOT_ALLOWED, () -> client("TESTKEY").finishOrder(605));
            fails(ErrorCodes.REPEAT_NOT_AVAILABLE, () -> client("TESTKEY").requestAnotherSms(606));
            client("TESTKEY").requestAnotherSms(607);
        }});
        tests.add(new Object[] {"orders", (Body) () -> {
            List<OrderInfo> orders = client("TESTKEY").listOrders(2, 0);
            same(2, orders.size());
            same(Arrays.asList(123457L, OrderStatus.RECEIVED, "482913", d("27.26")),
                    Arrays.asList(orders.get(1).orderId(), orders.get(1).status(), orders.get(1).code(), orders.get(1).price()));
            same(Arrays.asList(OrderStatus.WAITING, null), Arrays.asList(orders.get(0).status(), orders.get(0).code()));
            contains(last(), "\"query\": {\"limit\": \"2\", \"offset\": \"0\", \"lang\": \"en\"}");
            List<OrderInfo> rows = client("TESTKEY").listOrders();
            same(Arrays.asList(OrderStatus.CANCELLED, null, null, "Telegram"),
                    Arrays.asList(rows.get(2).status(), rows.get(2).price(), rows.get(2).expiresAt(), rows.get(2).platform()));
        }});
        tests.add(new Object[] {"user agent and lang", (Body) () -> {
            SmsvarClient.builder().apiKey("TESTKEY").baseUrl(base).userAgent("my-app/2.0").lang("tr").build().getBalance();
            String request = last();
            contains(request, "\"user_agent\": \"my-app/2.0 smsvar-java/" + SmsvarClient.VERSION + "\"");
            contains(request, "\"lang\": \"tr\"");
            illegal(() -> SmsvarClient.builder().lang("de").build());
        }});
        tests.add(new Object[] {"network error", (Body) () -> {
            SmsvarClient c = SmsvarClient.builder().apiKey("SECRETKEY").baseUrl("http://127.0.0.1:9/api/").maxRetries(0).timeout(Duration.ofSeconds(2)).build();
            SmsvarException e = fails(ErrorCodes.NETWORK_ERROR, c::getBalance);
            same(false, e.toString().contains("SECRETKEY"));
        }});
        tests.add(new Object[] {"timeout", (Body) () -> {
            try (ServerSocket silent = new ServerSocket(0)) {
                SmsvarClient c = SmsvarClient.builder().apiKey("TESTKEY").baseUrl("http://127.0.0.1:" + silent.getLocalPort() + "/api/")
                        .maxRetries(0).timeout(Duration.ofMillis(300)).build();
                SmsvarException e = fails(ErrorCodes.NETWORK_ERROR, c::getBalance);
                contains(e.getMessage(), "timed out");
            }
        }});
        tests.add(new Object[] {"value objects", (Body) () -> {
            same(client(null).listPlatforms().get(0), client(null).listPlatforms().get(0));
            contains(client(null).listPlatforms().get(0).toString(), "Platform{id=3, name=Whatsapp}");
        }});

        int passed = 0;
        int failed = 0;
        for (Object[] test : tests) {
            try {
                ((Body) test[1]).run();
                passed++;
                System.out.println("ok - " + test[0]);
            } catch (Throwable e) {
                failed++;
                System.out.println("not ok - " + test[0] + ": " + e);
            }
        }
        System.out.println("\n" + passed + " passed, " + failed + " failed (Java " + System.getProperty("java.version") + ")");
        if (server != null) {
            server.destroy();
            server.waitFor();
        }
        System.exit(failed > 0 ? 1 : 0);
    }
}
