package com.smsvar;

import java.util.Objects;

/** An app or website you can receive codes for (WhatsApp, Telegram, ...). */
public final class Platform {
    private final int id;
    private final String name;

    Platform(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Platform id for {@link SmsvarClient#listCountries(int)}.
     *
     * @return platform id for {@link SmsvarClient#listCountries(int)}
     */
    public int id() {
        return id;
    }

    /**
     * Platform name.
     *
     * @return platform name
     */
    public String name() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Platform)) {
            return false;
        }
        Platform other = (Platform) o;
        return id == other.id
                && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "Platform{" + "id=" + id + ", name=" + name + "}";
    }
}
