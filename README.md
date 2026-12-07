# SMSVAR Java SDK

Official Java client for the [SMSVAR](https://smsvar.com) SMS verification API. Buy a one-time virtual number for WhatsApp, Telegram, Google and many other apps, read the SMS code and cancel or close the order from your code.

- No dependencies; Java 8+ and Android (uses `HttpURLConnection`)
- Immutable result objects, prices as `BigDecimal`, times as `Instant`
- One unchecked exception with stable error codes
- Test mode: try every call for free with the key `sandbox`

## Install

[JitPack](https://jitpack.io/#smsvar/smsvar-java) builds the package straight from this repository.

Maven:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.smsvar</groupId>
    <artifactId>smsvar-java</artifactId>
    <version>v1.0.0</version>
</dependency>
```

Gradle:

```kotlin
repositories { maven("https://jitpack.io") }
dependencies { implementation("com.github.smsvar:smsvar-java:v1.0.0") }
```

The client has no dependencies, so you can also copy `src/main/java/com/smsvar` into your project.

## Quick start

```java
import com.smsvar.*;

SmsvarClient client = new SmsvarClient(System.getenv("SMSVAR_API_KEY"));   // Profile page of the panel

// 1. Find the platform and a country
Platform whatsapp = client.listPlatforms().stream().filter(p -> p.name().equals("Whatsapp")).findFirst().get();
CountryOffer offer = client.listCountries(whatsapp.id()).stream()
        .filter(o -> Integer.valueOf(1).equals(o.recommended())).findFirst().get();

// 2. Buy the number; nothing is charged if the live price is above maxPrice
Order order = client.buyNumber(offer.serviceId(), new BuyOptions().maxPrice(offer.price()));
System.out.println("Number: " + order.phoneNumber());

// 3. Wait for the code, then close the order
Sms sms = client.waitForSms(order.orderId());
System.out.println("Code: " + sms.code());
client.finishOrder(order.orderId());
```

`SmsvarClient` is thread-safe; create one and reuse it. Methods block, so on Android call them off the main thread.

## Test mode

```java
SmsvarClient client = SmsvarClient.sandbox();         // same as new SmsvarClient("sandbox")
Order order = client.buyNumber(1146);                 // fictional number, no charge
Sms sms = client.waitForSms(order.orderId());         // code arrives after about 15 seconds
```

Test mode uses the real catalog and the same rules and response shapes as live orders, but no account, balance or real number. `listOrders` returns sample orders; orders bought in test mode are not listed. Use `BuyOptions.scenario` for the other outcomes:

| `scenario` | Result |
| --- | --- |
| `no_sms` | No code arrives; the order can be cancelled 2 to 10 minutes after purchase and expires at 20 minutes. |
| `no_numbers` | `no_numbers` error |
| `no_balance` | `insufficient_balance` error |
| `price_changed` | `price_changed` error with `getNewPrice()` |

## Methods

| Method | API endpoint | Returns |
| --- | --- | --- |
| `listPlatforms()` | `getCategories` | `List<Platform>` |
| `listCountries(platformId)` | `getServicesLive/{id}` | `List<CountryOffer>` with live price and stock |
| `getPrice(serviceId)` | `getServiceDetails/{id}` | `ServicePrice` |
| `getPriceOptions(serviceId)` | `getServiceOffers/{id}` | `PriceOptions` |
| `getBalance()` | `getBalance` | `Balance` |
| `buyNumber(serviceId, options)` | `getNumber/{id}` | `Order` |
| `getSms(orderId)` | `getMessage/{id}` | `Sms` |
| `waitForSms(orderId, timeout, interval)` | polls `getMessage` | `Sms` |
| `requestAnotherSms(orderId)` | `requestAnotherSms/{id}` | `void` |
| `finishOrder(orderId)` | `finishActivation/{id}` | `void` |
| `cancelOrder(orderId)` | `cancelNumber/{id}` | `void` |
| `listOrders()`, `listOrders(limit, offset)` | `getActivations` | `List<OrderInfo>` |

Catalog methods work without an API key. Prices are Turkish lira (TRY). Phone numbers include the country code without `+`. Order ids are `long`. `waitForSms` throws `InterruptedException` when the thread is interrupted.

## Errors

Every failure throws `SmsvarException` (unchecked). Branch on `getCode()` (constants in `ErrorCodes`); `getMessage()` follows `lang`.

```java
try {
    Order order = client.buyNumber(1146, new BuyOptions().maxPrice(30));
} catch (SmsvarException e) {
    if (ErrorCodes.PRICE_CHANGED.equals(e.getCode())) {
        System.out.println("New price: " + e.getNewPrice());   // buy again with it as maxPrice to accept it
    } else if (ErrorCodes.INSUFFICIENT_BALANCE.equals(e.getCode())) {
        System.out.println("Price " + e.getPrice() + ", balance " + e.getBalance());
    } else {
        System.out.println(e.getCode() + ": " + e.getMessage());
    }
}
```

`getHttpStatus()` and `getResponse()` give the HTTP status and the raw JSON body.

| Code | Meaning |
| --- | --- |
| `invalid_api_key` | Wrong or reset API key |
| `account_restricted` | The account is restricted (HTTP 403); contact support |
| `service_not_found` | Unknown service id |
| `no_numbers` | No numbers in stock for this offer right now |
| `price_changed` | Live price is above `maxPrice`; nothing was charged (`getNewPrice()`) |
| `tier_unavailable` | The price tier is no longer available |
| `insufficient_balance` | Balance is lower than the price (`getPrice()`, `getBalance()`) |
| `order_not_found` | No such order in this account |
| `cancel_too_early` | Cancelling opens 2 minutes after purchase (`getRetryAfter()`) |
| `cancel_window_closed` | 10 minutes have passed; an order without a code is refunded when it expires |
| `already_completed` | The code has arrived; the order cannot be cancelled |
| `already_cancelled` | The order is already cancelled |
| `finish_not_allowed` | Only orders with a code can be finished |
| `repeat_not_available` | Another SMS cannot be requested for this order |
| `order_expired` | The order has expired |
| `temporarily_unavailable`, `internal_error` | Try again in a few minutes |
| `timeout`, `order_cancelled` | Thrown by `waitForSms` |
| `network_error`, `invalid_response` | The API could not be reached or did not answer with JSON |

Invalid arguments (for example a max price of 0 or an unknown language) throw `IllegalArgumentException`.

## Order rules

- An order lasts 20 minutes. If no code arrives, it is cancelled automatically and the price is refunded to your SMSVAR balance.
- An order without a code can be cancelled from 2 to 10 minutes after purchase.
- An order that has received a code cannot be cancelled. While it is active you can request one more SMS for free.
- Refunds go to the SMSVAR balance only.
- `getSms` asks the provider at most every 5 seconds; poll every 5 to 10 seconds.
- `buyNumber`, `cancelOrder`, `finishOrder` and `requestAnotherSms` are never retried automatically. If `buyNumber` times out, check `listOrders()` before buying again.

## Options

```java
SmsvarClient client = SmsvarClient.builder()
        .apiKey("YOUR_API_KEY")
        .lang("en")                          // message language: tr, en, zh, pt, es
        .timeout(Duration.ofSeconds(30))     // connect and read limit per request
        .maxRetries(2)                       // for read-only calls on network errors, HTTP 429 and 5xx
        .userAgent("my-app/1.0")             // sent before smsvar-java/x.y.z
        .build();
```

Keep the API key on the server; do not put it in an app you distribute, because anyone who extracts it can spend your balance.

## Development

```bash
javac --release 8 -d build/classes src/main/java/com/smsvar/*.java
java -cp build/classes tests/SmsvarClientTest.java   # starts tests/mock_server.py (needs python3 and Java 11+)
```

## Links

- API documentation: https://smsvar.com/en/sms-verification-api
- MCP server for AI assistants: https://smsvar.com/mcp
- OpenAPI: https://smsvar.com/openapi.json
- Support: https://smsvar.com/en/contact

## Türkçe

SMSVAR SMS onay API'sinin resmi Java kütüphanesi. Belge: https://smsvar.com/sms-onay-api. Ücretsiz denemek için anahtar yerine `sandbox` yazın.

## License

MIT © IRODEV LTD
