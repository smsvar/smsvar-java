// Buy a WhatsApp number, wait for the code and close the order.
//
//     javac --release 8 -d build/classes src/main/java/com/smsvar/*.java
//     SMSVAR_API_KEY=sandbox java -cp build/classes examples/Quickstart.java
//
// With the key "sandbox" nothing is charged: the number is fictional and a code arrives after about 15 seconds.

import com.smsvar.BuyOptions;
import com.smsvar.CountryOffer;
import com.smsvar.ErrorCodes;
import com.smsvar.Order;
import com.smsvar.Platform;
import com.smsvar.Sms;
import com.smsvar.SmsvarClient;
import com.smsvar.SmsvarException;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Quickstart {
    public static void main(String[] args) throws InterruptedException {
        String key = System.getenv("SMSVAR_API_KEY") != null ? System.getenv("SMSVAR_API_KEY") : SmsvarClient.SANDBOX_KEY;
        SmsvarClient client = SmsvarClient.builder().apiKey(key).userAgent("quickstart/1.0").build();

        Platform whatsapp = client.listPlatforms().stream()
                .filter(p -> p.name().equalsIgnoreCase("whatsapp")).findFirst().orElseThrow(IllegalStateException::new);
        List<CountryOffer> offers = client.listCountries(whatsapp.id()).stream()
                .filter(o -> o.stock() > 0)
                .sorted(Comparator.comparing((CountryOffer o) -> o.recommended() == null ? 99 : o.recommended()).thenComparing(CountryOffer::price))
                .collect(Collectors.toList());
        CountryOffer offer = offers.get(0);
        System.out.printf("Buying %s for at most %.2f TRY%n", offer.country(), offer.price());

        Order order;
        try {
            order = client.buyNumber(offer.serviceId(), new BuyOptions().maxPrice(offer.price()));
        } catch (SmsvarException e) {
            if (ErrorCodes.PRICE_CHANGED.equals(e.getCode())) {
                System.out.printf("The price is now %.2f TRY; run again to accept it.%n", e.getNewPrice());
                return;
            }
            throw e;
        }
        System.out.printf("Number: +%s (order %d)%n", order.phoneNumber(), order.orderId());

        try {
            Sms sms = client.waitForSms(order.orderId(), Duration.ofMinutes(5), Duration.ofSeconds(5));
            System.out.println("Code: " + sms.code());
            client.finishOrder(order.orderId());
        } catch (SmsvarException e) {
            if (!ErrorCodes.TIMEOUT.equals(e.getCode())) {
                throw e;
            }
            client.cancelOrder(order.orderId());   // allowed 2-10 minutes after purchase; the price goes back to the balance
            System.out.println("No SMS in 5 minutes, the order was cancelled.");
        }
    }
}
