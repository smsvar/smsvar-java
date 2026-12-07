package com.smsvar;

import java.util.Objects;

/** One SMS received for an order. */
public final class SmsMessage {
    private final String code;
    private final String text;
    private final String date;

    SmsMessage(String code, String text, String date) {
        this.code = code;
        this.text = text;
        this.date = date;
    }

    /**
     * Code in the SMS, or null.
     *
     * @return code in the SMS, or null
     */
    public String code() {
        return code;
    }

    /**
     * Full text of the SMS, or null.
     *
     * @return full text of the SMS, or null
     */
    public String text() {
        return text;
    }

    /**
     * Time the SMS arrived, or null.
     *
     * @return time the SMS arrived, or null
     */
    public String date() {
        return date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SmsMessage)) {
            return false;
        }
        SmsMessage other = (SmsMessage) o;
        return Objects.equals(code, other.code)
                && Objects.equals(text, other.text)
                && Objects.equals(date, other.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, text, date);
    }

    @Override
    public String toString() {
        return "SmsMessage{" + "code=" + code + ", text=" + text + ", date=" + date + "}";
    }
}
