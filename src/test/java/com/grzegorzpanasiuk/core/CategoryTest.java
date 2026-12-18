package com.grzegorzpanasiuk.core;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    void fromText_categoryName_returnsMatchingCategory() {
        assertEquals(Optional.of(Category.HEALTH), Category.fromText("HEALTH"));
    }

    @Test
    void fromText_lowercaseCategoryName_returnsMatchingCategory() {
        assertEquals(Optional.of(Category.SHOPPING), Category.fromText("shopping"));
    }

    @Test
    void fromText_unrecognizedText_returnsEmpty() {
        assertEquals(Optional.empty(), Category.fromText("Other"));
    }
}
