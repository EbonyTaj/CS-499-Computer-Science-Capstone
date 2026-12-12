
package com.example.ebonyandersoninventoryapp;

public class InventoryValidator {

    // Reject null, empty, or whitespace-only inventory names.
    public static boolean isValidItemName(String itemName) {
        return itemName != null && !itemName.trim().isEmpty();
    }

    // Inventory quantities cannot be negative.
    public static boolean isValidQuantity(int quantity) {
        return quantity >= 0;
    }
    // Accept only nonnegative whole numbers within Java's integer range.
    public static boolean isValidQuantityInput(String input) {
        if (input == null || !input.trim().matches("[0-9]+")) {
            return false;
        }

        try {
            // Reject values that exceed the supported integer range.
            return isValidQuantity(Integer.parseInt(input.trim()));
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
