package com.github.marcoshssilva.eureka.support;

import java.util.UUID;

/**
 * Generates usernames that are unique per test, so tests never share database rows or cache keys,
 * whether they run one by one, in any order, or concurrently.
 * <p>
 * The result stays within the API constraints for usernames ({@code ^[A-Za-z0-9.-]{1,32}$}):
 * prefix + "-" + 16 hex characters.
 */
public final class TestUsernames {

    private TestUsernames() {}

    public static String unique(String prefix) {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        return prefix + "-" + suffix;
    }
}
