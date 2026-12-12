
package com.example.ebonyandersoninventoryapp;

import android.database.Cursor;

public class InventoryRepository {

    private final DatabaseHelper databaseHelper;

    // Receive the database helper instead of creating one inside this class.
    public InventoryRepository(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    // Retrieve inventory items through the existing database helper.
    public Cursor getAllInventoryItems() {
        return databaseHelper.getAllInventoryItems();
    }

    // Add an inventory item and return its database row ID.
    public long addInventoryItem(String itemName, int quantity) {
        return databaseHelper.addInventoryItem(itemName, quantity);
    }

    // Update an existing inventory item using its unique ID.
    public boolean updateInventoryItem(int id, String itemName, int quantity) {
        return databaseHelper.updateInventoryItem(id, itemName, quantity);
    }

    // Delete an inventory item using its unique ID.
    public boolean deleteInventoryItem(int id) {
        return databaseHelper.deleteInventoryItem(id);
    }

}
