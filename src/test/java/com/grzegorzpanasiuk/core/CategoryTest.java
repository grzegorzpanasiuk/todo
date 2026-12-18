package com.grzegorzpanasiuk.core;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class CategoryTest {

    @Test
    public void fromText_categoryName_returnsMatchingCategory() {
        assertEquals(Optional.of(Category.HEALTH), Category.fromText("HEALTH"));
    }

    @Test
    public void fromText_lowercaseCategoryName_returnsMatchingCategory() {
        assertEquals(Optional.of(Category.SHOPPING), Category.fromText("shopping"));
    }

    @Test
    public void fromText_unrecognizedText_returnsEmpty() {
        assertEquals(Optional.empty(), Category.fromText("Other"));
    }
}
