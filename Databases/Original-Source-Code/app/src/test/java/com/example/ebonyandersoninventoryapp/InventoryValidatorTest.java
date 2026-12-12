
package com.example.ebonyandersoninventoryapp;

import org.junit.Test;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

public class InventoryValidatorTest {

    // Verify that valid inventory names are accepted.
    @Test
    public void validItemName_isAccepted() {
        assertTrue(InventoryValidator.isValidItemName("Office Desk"));
        assertTrue(InventoryValidator.isValidItemName("  Laptop  "));
    }

    // Reject missing or whitespace-only item names.
    @Test
    public void invalidItemName_isRejected() {
        assertFalse(InventoryValidator.isValidItemName(null));
        assertFalse(InventoryValidator.isValidItemName(""));
        assertFalse(InventoryValidator.isValidItemName("   "));
    }

    // Zero and positive quantities are valid inventory values.
    @Test
    public void validQuantity_isAccepted() {
        assertTrue(InventoryValidator.isValidQuantity(0));
        assertTrue(InventoryValidator.isValidQuantity(15));
    }

    @Test
    public void negativeQuantity_isRejected() {
        assertFalse(InventoryValidator.isValidQuantity(-1));
        assertFalse(InventoryValidator.isValidQuantity(-10));
    }

    // Verify that valid whole-number input can be processed.
    @Test
    public void validQuantityInput_isAccepted() {
        assertTrue(InventoryValidator.isValidQuantityInput("0"));
        assertTrue(InventoryValidator.isValidQuantityInput("25"));
        assertTrue(InventoryValidator.isValidQuantityInput(" 10 "));
    }

    @Test
    public void emptyQuantityInput_isRejected() {
        assertFalse(InventoryValidator.isValidQuantityInput(null));
        assertFalse(InventoryValidator.isValidQuantityInput(""));
        assertFalse(InventoryValidator.isValidQuantityInput("   "));
    }

    @Test
    public void negativeQuantityInput_isRejected() {
        assertFalse(InventoryValidator.isValidQuantityInput("-5"));
    }

    @Test
    public void decimalQuantityInput_isRejected() {
        assertFalse(InventoryValidator.isValidQuantityInput("2.5"));
    }

    @Test
    public void nonNumericQuantityInput_isRejected() {
        assertFalse(InventoryValidator.isValidQuantityInput("abc"));
        assertFalse(InventoryValidator.isValidQuantityInput("12abc"));
    }

    // Verify the upper boundary of Java's integer range.
    @Test
    public void maximumQuantityInput_isAccepted() {
        assertTrue(
                InventoryValidator.isValidQuantityInput("2147483647")
        );
    }

    // Prevent integer overflow from causing application errors.
    @Test
    public void quantityOverflow_isRejected() {
        assertFalse(
                InventoryValidator.isValidQuantityInput("2147483648")
        );
        assertFalse(
                InventoryValidator.isValidQuantityInput("999999999999")
        );
    }
}
