package com.framework.utils;

import com.framework.api.models.UserPayload;
import net.datafaker.Faker;

/**
 * Generates realistic, randomized test data using DataFaker instead of
 * hardcoded strings like "Test User 1". This surfaces edge cases
 * (unicode names, varied lengths) that fixed fixtures never would, and
 * keeps data-driven tests readable — call a method, get a valid object.
 */
public final class TestDataFactory {

    private static final Faker FAKER = new Faker();

    private TestDataFactory() {
    }

    public static UserPayload randomUser() {
        return new UserPayload(FAKER.name().fullName(), FAKER.job().title());
    }

    public static String randomEmail() {
        return FAKER.internet().emailAddress();
    }

    public static String randomUsername() {
        return FAKER.name().username();
    }
}
