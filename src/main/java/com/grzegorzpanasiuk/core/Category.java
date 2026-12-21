package com.grzegorzpanasiuk.core;

import java.util.Arrays;
import java.util.Optional;

public enum Category {
    WORK,
    HOME,
    STUDY,
    HEALTH,
    SHOPPING;

    public static Optional<Category> fromText(String text) {
        return Arrays.stream(values())
                .filter(category -> category.name().equalsIgnoreCase(text))
                .findFirst();
    }
}
