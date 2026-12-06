package com.haipham.automation.utils;

import com.haipham.automation.models.User;

import java.util.UUID;

/**
 * Builds unique test data so every test (and every parallel thread) works with its own user.
 */
public final class TestDataFactory {

    private static final String USER_TEMPLATE = "user-template.json";

    private TestDataFactory() {
    }

    /** A new user based on the JSON template, with a unique name and e-mail. */
    public static User newUser() {
        User user = JsonDataReader.read(USER_TEMPLATE, User.class);
        String suffix = uniqueSuffix();
        user.setName("QA " + suffix);
        user.setEmail("qa.auto." + suffix + "@example.com");
        return user;
    }

    public static String uniqueEmail() {
        return "qa.auto." + uniqueSuffix() + "@example.com";
    }

    private static String uniqueSuffix() {
        return System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6);
    }
}
