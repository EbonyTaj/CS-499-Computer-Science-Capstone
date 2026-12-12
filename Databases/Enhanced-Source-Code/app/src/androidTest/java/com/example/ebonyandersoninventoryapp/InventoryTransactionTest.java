package com.example.ebonyandersoninventoryapp;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertFalse;

@RunWith(AndroidJUnit4.class)
public class InventoryTransactionTest {

    private DatabaseHelper databaseHelper;
    private SQLiteDatabase db;

    @Before
    public void setUp() {

        // Retrieve the application context.
        Context context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Create an isolated in-memory test database.
        databaseHelper = new DatabaseHelper(context, null);

        // Open the enhanced database for testing.
        db = databaseHelper.getWritableDatabase();
    }

    @Test
    public void addInventoryItem_recordsAddTransaction() {

        // Add a new inventory item.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Verify the inventory record was created.
        try (Cursor cursor = db.query(
                "inventory",
                new String[]{"id", "item_name", "quantity"},
                "id = ?",
                new String[]{String.valueOf(inventoryId)},
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("quantity")));
        }

        // Verify the associated ADD transaction.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("inventory_id")));

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("original_inventory_id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals("ADD", cursor.getString(
                    cursor.getColumnIndexOrThrow("transaction_type")));

            assertEquals(0, cursor.getInt(
                    cursor.getColumnIndexOrThrow("previous_quantity")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("new_quantity")));

            // Confirm a transaction timestamp was generated.
            String transactionDate = cursor.getString(
                    cursor.getColumnIndexOrThrow("transaction_date"));

            assertNotNull(transactionDate);
            assertFalse(transactionDate.trim().isEmpty());
        }
    }

    @Test
    public void updateInventoryItem_recordsUpdateTransaction() {

        // Create the original inventory item.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Update the existing inventory quantity.
        boolean updated = databaseHelper.updateInventoryItem(
                (int) inventoryId, "Laptop", 25);

        assertTrue(updated);

        // Verify the updated inventory record.
        try (Cursor cursor = db.query(
                "inventory",
                new String[]{"id", "item_name", "quantity"},
                "id = ?",
                new String[]{String.valueOf(inventoryId)},
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals(25, cursor.getInt(
                    cursor.getColumnIndexOrThrow("quantity")));
        }

        // Verify both transaction history records.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            assertEquals(2, cursor.getCount());

            String[] expectedTypes = {"ADD", "UPDATE"};
            int[] expectedPreviousQuantities = {0, 15};
            int[] expectedNewQuantities = {15, 25};

            for (int i = 0; i < expectedTypes.length; i++) {

                assertTrue(cursor.moveToNext());

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow("inventory_id")));

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow("original_inventory_id")));

                assertEquals("Laptop", cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals(expectedTypes[i], cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_type")));

                assertEquals(expectedPreviousQuantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("previous_quantity")));

                assertEquals(expectedNewQuantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("new_quantity")));

                // Confirm each transaction has a timestamp.
                String transactionDate = cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_date"));

                assertNotNull(transactionDate);
                assertFalse(transactionDate.trim().isEmpty());
            }
        }
    }

    @Test
    public void deleteInventoryItem_preservesTransactionHistory() {

        // Create the original inventory item.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Update the inventory quantity.
        assertTrue(databaseHelper.updateInventoryItem(
                (int) inventoryId, "Laptop", 25));

        // Delete the existing inventory item.
        boolean deleted = databaseHelper.deleteInventoryItem(
                (int) inventoryId);

        assertTrue(deleted);

        // Verify the inventory item was removed.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(0, cursor.getCount());
        }

        // Verify all three transaction records were preserved.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            assertEquals(3, cursor.getCount());

            String[] expectedTypes = {"ADD", "UPDATE", "DELETE"};
            int[] expectedPreviousQuantities = {0, 15, 25};
            int[] expectedNewQuantities = {15, 25, 0};

            for (int i = 0; i < expectedTypes.length; i++) {

                assertTrue(cursor.moveToNext());

                // Verify the foreign key was automatically cleared.
                assertTrue(cursor.isNull(
                        cursor.getColumnIndexOrThrow("inventory_id")));

                // Verify the original inventory ID was preserved.
                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow("original_inventory_id")));

                assertEquals("Laptop", cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals(expectedTypes[i], cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_type")));

                assertEquals(expectedPreviousQuantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("previous_quantity")));

                assertEquals(expectedNewQuantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("new_quantity")));

                // Confirm each transaction has a timestamp.
                String transactionDate = cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_date"));

                assertNotNull(transactionDate);
                assertFalse(transactionDate.trim().isEmpty());
            }
        }
    }

    @Test
    public void foreignKey_rejectsNonexistentInventoryId() {

        // Create a valid inventory item and transaction.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Select an inventory ID that does not exist.
        long invalidInventoryId = inventoryId + 999;

        // Prepare an invalid transaction record.
        ContentValues values = new ContentValues();

        values.put("inventory_id", invalidInventoryId);
        values.put("original_inventory_id", invalidInventoryId);
        values.put("item_name", "Monitor");
        values.put("transaction_type", "ADD");
        values.put("previous_quantity", 0);
        values.put("new_quantity", 10);

        // Verify SQLite rejects the invalid foreign key.
        try {

            db.insertOrThrow(
                    "inventory_transactions", null, values);

            fail("Database accepted an invalid foreign key");

        } catch (SQLiteConstraintException expected) {

            // Confirm the foreign key caused the rejection.
            assertNotNull(expected.getMessage());

            assertTrue(expected.getMessage()
                    .contains("FOREIGN KEY"));
        }

        // Verify the original inventory record remains intact.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("quantity")));
        }

        // Verify no invalid transaction record was stored.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("inventory_id")));

            assertEquals("ADD", cursor.getString(
                    cursor.getColumnIndexOrThrow("transaction_type")));
        }
    }

    @Test
    public void checkConstraint_rejectsMismatchedInventoryIds() {

        // Create two valid inventory items.
        long laptopId =
                databaseHelper.addInventoryItem("Laptop", 15);

        long monitorId =
                databaseHelper.addInventoryItem("Monitor", 10);

        assertTrue(laptopId > 0);
        assertTrue(monitorId > 0);
        assertTrue(laptopId != monitorId);

        // Prepare a transaction with mismatched identifiers.
        ContentValues values = new ContentValues();

        values.put("inventory_id", laptopId);
        values.put("original_inventory_id", monitorId);
        values.put("item_name", "Laptop");
        values.put("transaction_type", "ADD");
        values.put("previous_quantity", 0);
        values.put("new_quantity", 15);

        // Verify SQLite rejects the inconsistent identifiers.
        try {

            db.insertOrThrow(
                    "inventory_transactions", null, values);

            fail("Database accepted mismatched inventory IDs");

        } catch (SQLiteConstraintException expected) {

            // Confirm the CHECK constraint caused the rejection.
            assertNotNull(expected.getMessage());

            assertTrue(expected.getMessage()
                    .contains("CHECK"));
        }

        // Verify both original inventory records remain.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(2, cursor.getCount());
        }

        // Verify only the two valid transactions remain.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            assertEquals(2, cursor.getCount());

            long[] expectedIds = {laptopId, monitorId};
            String[] expectedNames = {"Laptop", "Monitor"};
            int[] expectedQuantities = {15, 10};

            for (int i = 0; i < expectedIds.length; i++) {

                assertTrue(cursor.moveToNext());

                assertEquals(expectedIds[i], cursor.getLong(
                        cursor.getColumnIndexOrThrow("inventory_id")));

                assertEquals(expectedIds[i], cursor.getLong(
                        cursor.getColumnIndexOrThrow("original_inventory_id")));

                assertEquals(expectedNames[i], cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals("ADD", cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_type")));

                assertEquals(0, cursor.getInt(
                        cursor.getColumnIndexOrThrow("previous_quantity")));

                assertEquals(expectedQuantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("new_quantity")));
            }
        }
    }

    @Test
    public void checkConstraint_rejectsNegativeInventoryQuantity() {

        // Create a valid inventory item and transaction.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Prepare an inventory item with an invalid quantity.
        ContentValues values = new ContentValues();

        values.put("item_name", "Monitor");
        values.put("quantity", -5);

        // Verify SQLite rejects the negative quantity.
        try {

            db.insertOrThrow("inventory", null, values);

            fail("Database accepted a negative inventory quantity");

        } catch (SQLiteConstraintException expected) {

            // Confirm the CHECK constraint caused the rejection.
            assertNotNull(expected.getMessage());

            assertTrue(expected.getMessage()
                    .contains("CHECK"));
        }

        // Verify the original inventory record remains intact.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("quantity")));
        }

        // Verify the original transaction history remains intact.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("inventory_id")));

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("original_inventory_id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals("ADD", cursor.getString(
                    cursor.getColumnIndexOrThrow("transaction_type")));

            assertEquals(0, cursor.getInt(
                    cursor.getColumnIndexOrThrow("previous_quantity")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("new_quantity")));
        }
    }

    @Test
    public void checkConstraint_enforcesMaximumInventoryQuantity() {

        // Create inventory just below the maximum quantity.
        long belowMaximumId = databaseHelper.addInventoryItem(
                "Laptop", Integer.MAX_VALUE - 1);

        assertTrue(belowMaximumId > 0);

        // Create inventory at the maximum allowed quantity.
        long maximumId = databaseHelper.addInventoryItem(
                "Monitor", Integer.MAX_VALUE);

        assertTrue(maximumId > 0);

        // Prepare a quantity exceeding the Java integer limit.
        ContentValues values = new ContentValues();

        values.put("item_name", "Keyboard");
        values.put("quantity", (long) Integer.MAX_VALUE + 1);

        // Verify SQLite rejects the excessive quantity.
        try {

            db.insertOrThrow("inventory", null, values);

            fail("Database accepted a quantity above the maximum");

        } catch (SQLiteConstraintException expected) {

            // Confirm the CHECK constraint caused the rejection.
            assertNotNull(expected.getMessage());

            assertTrue(expected.getMessage()
                    .contains("CHECK"));
        }

        // Verify both valid inventory records remain intact.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            assertEquals(2, cursor.getCount());

            long[] expectedIds = {belowMaximumId, maximumId};

            String[] expectedNames = {"Laptop", "Monitor"};

            int[] expectedQuantities = {
                    Integer.MAX_VALUE - 1,
                    Integer.MAX_VALUE
            };

            for (int i = 0; i < expectedIds.length; i++) {

                assertTrue(cursor.moveToNext());

                assertEquals(expectedIds[i], cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));

                assertEquals(expectedNames[i], cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals(expectedQuantities[i], cursor.getLong(
                        cursor.getColumnIndexOrThrow("quantity")));

                assertEquals(expectedQuantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantity")));
            }
        }

        // Verify both valid transaction records remain intact.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            assertEquals(2, cursor.getCount());

            long[] expectedIds = {belowMaximumId, maximumId};

            String[] expectedNames = {"Laptop", "Monitor"};

            int[] expectedQuantities = {
                    Integer.MAX_VALUE - 1,
                    Integer.MAX_VALUE
            };

            for (int i = 0; i < expectedIds.length; i++) {

                assertTrue(cursor.moveToNext());

                assertEquals(expectedIds[i], cursor.getLong(
                        cursor.getColumnIndexOrThrow("inventory_id")));

                assertEquals(expectedIds[i], cursor.getLong(
                        cursor.getColumnIndexOrThrow("original_inventory_id")));

                assertEquals(expectedNames[i], cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals("ADD", cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_type")));

                assertEquals(0, cursor.getInt(
                        cursor.getColumnIndexOrThrow("previous_quantity")));

                assertEquals(expectedQuantities[i], cursor.getLong(
                        cursor.getColumnIndexOrThrow("new_quantity")));
            }
        }
    }

    @Test
    public void checkConstraint_rejectsNonintegerInventoryQuantity() {

        // Create a valid inventory item and transaction.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Define invalid fractional inventory quantities.
        double[] invalidQuantities = {2.5, 15.75};

        // Verify SQLite rejects each fractional quantity.
        for (double invalidQuantity : invalidQuantities) {

            ContentValues values = new ContentValues();

            values.put("item_name", "Monitor");
            values.put("quantity", invalidQuantity);

            try {

                db.insertOrThrow("inventory", null, values);

                fail("Database accepted a fractional quantity: "
                        + invalidQuantity);

            } catch (SQLiteConstraintException expected) {

                // Confirm the CHECK constraint caused the rejection.
                assertNotNull(expected.getMessage());

                assertTrue(expected.getMessage()
                        .contains("CHECK"));
            }
        }

        // Verify the original inventory record remains intact.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("quantity")));
        }

        // Verify the original quantity uses integer storage.
        try (Cursor cursor = db.rawQuery(
                "SELECT typeof(quantity) AS quantity_type " +
                        "FROM inventory WHERE id = ?",
                new String[]{String.valueOf(inventoryId)}
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals("integer", cursor.getString(
                    cursor.getColumnIndexOrThrow("quantity_type")));
        }

        // Verify the original transaction history remains intact.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("inventory_id")));

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("original_inventory_id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals("ADD", cursor.getString(
                    cursor.getColumnIndexOrThrow("transaction_type")));

            assertEquals(0, cursor.getInt(
                    cursor.getColumnIndexOrThrow("previous_quantity")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("new_quantity")));
        }
    }

    @Test
    public void checkConstraint_rejectsEmptyInventoryName() {

        // Create a valid inventory item and transaction.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Define invalid empty and space-only inventory names.
        String[] invalidNames = {"", "   "};

        // Verify SQLite rejects each invalid inventory name.
        for (String invalidName : invalidNames) {

            ContentValues values = new ContentValues();

            values.put("item_name", invalidName);
            values.put("quantity", 10);

            try {

                db.insertOrThrow("inventory", null, values);

                fail("Database accepted an empty inventory name");

            } catch (SQLiteConstraintException expected) {

                // Confirm the CHECK constraint caused the rejection.
                assertNotNull(expected.getMessage());

                assertTrue(expected.getMessage()
                        .contains("CHECK"));
            }
        }

        // Verify the original inventory record remains intact.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("quantity")));
        }

        // Verify the original transaction history remains intact.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("inventory_id")));

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("original_inventory_id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals("ADD", cursor.getString(
                    cursor.getColumnIndexOrThrow("transaction_type")));

            assertEquals(0, cursor.getInt(
                    cursor.getColumnIndexOrThrow("previous_quantity")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("new_quantity")));
        }
    }

    @Test
    public void checkConstraint_rejectsInvalidTransactionType() {

        // Create a valid inventory item and transaction.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Define unsupported transaction types.
        String[] invalidTypes = {
                "TRANSFER",
                "INVALID",
                "",
                "add"
        };

        // Verify SQLite rejects each unsupported transaction type.
        for (String invalidType : invalidTypes) {

            ContentValues values = new ContentValues();

            values.put("inventory_id", inventoryId);
            values.put("original_inventory_id", inventoryId);
            values.put("item_name", "Laptop");
            values.put("transaction_type", invalidType);
            values.put("previous_quantity", 15);
            values.put("new_quantity", 25);

            try {

                db.insertOrThrow(
                        "inventory_transactions", null, values);

                fail("Database accepted an invalid transaction type: "
                        + invalidType);

            } catch (SQLiteConstraintException expected) {

                // Confirm the CHECK constraint caused the rejection.
                assertNotNull(expected.getMessage());

                assertTrue(expected.getMessage()
                        .contains("CHECK"));
            }
        }

        // Verify the original inventory record remains intact.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("quantity")));
        }

        // Verify the original transaction history remains intact.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("inventory_id")));

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("original_inventory_id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals("ADD", cursor.getString(
                    cursor.getColumnIndexOrThrow("transaction_type")));

            assertEquals(0, cursor.getInt(
                    cursor.getColumnIndexOrThrow("previous_quantity")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("new_quantity")));

            // Confirm the original timestamp remains available.
            String transactionDate = cursor.getString(
                    cursor.getColumnIndexOrThrow("transaction_date"));

            assertNotNull(transactionDate);
            assertFalse(transactionDate.trim().isEmpty());
        }
    }

    @Test
    public void addInventoryItem_rollsBackWhenHistoryFails() {

        // Create a valid inventory item and transaction.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Simulate a failure when inserting transaction history.
        db.execSQL(
                "CREATE TRIGGER simulate_add_history_failure " +
                        "BEFORE INSERT ON inventory_transactions " +
                        "WHEN NEW.transaction_type = 'ADD' " +
                        "BEGIN " +
                        "SELECT RAISE(ABORT, 'Simulated ADD history failure'); " +
                        "END"
        );

        try {

            // Attempt to add an item while history insertion fails.
            long failedInventoryId =
                    databaseHelper.addInventoryItem("Monitor", 10);

            // Verify the application reports an unsuccessful insertion.
            assertEquals(-1L, failedInventoryId);

            // Verify the incomplete inventory insertion was reversed.
            try (Cursor cursor = db.query(
                    "inventory",
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            )) {

                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));

                assertEquals("Laptop", cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals(15, cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantity")));
            }

            // Verify the original transaction history remains intact.
            try (Cursor cursor = db.query(
                    "inventory_transactions",
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            )) {

                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow("inventory_id")));

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                                "original_inventory_id")));

                assertEquals("Laptop", cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals("ADD", cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_type")));

                assertEquals(0, cursor.getInt(
                        cursor.getColumnIndexOrThrow("previous_quantity")));

                assertEquals(15, cursor.getInt(
                        cursor.getColumnIndexOrThrow("new_quantity")));

                // Confirm the original timestamp remains available.
                String transactionDate = cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_date"));

                assertNotNull(transactionDate);
                assertFalse(transactionDate.trim().isEmpty());
            }

        } finally {

            // Remove the simulated database failure.
            db.execSQL(
                    "DROP TRIGGER IF EXISTS simulate_add_history_failure");
        }

        // Verify normal inventory operations can resume.
        long recoveredInventoryId =
                databaseHelper.addInventoryItem("Monitor", 10);

        assertTrue(recoveredInventoryId > 0);

        // Confirm both valid inventory records now exist.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(2, cursor.getCount());
        }

        // Confirm both successful ADD transactions exist.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(2, cursor.getCount());
        }
    }

    @Test
    public void updateInventoryItem_rollsBackWhenHistoryFails() {

        // Create a valid inventory item and transaction.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Simulate a failure when recording UPDATE history.
        db.execSQL(
                "CREATE TRIGGER simulate_update_history_failure " +
                        "BEFORE INSERT ON inventory_transactions " +
                        "WHEN NEW.transaction_type = 'UPDATE' " +
                        "BEGIN " +
                        "SELECT RAISE(ABORT, 'Simulated UPDATE history failure'); " +
                        "END"
        );

        try {

            // Attempt to modify the inventory while history insertion fails.
            boolean updated = databaseHelper.updateInventoryItem(
                    (int) inventoryId, "Gaming Laptop", 25);

            // Verify the application reports an unsuccessful update.
            assertFalse(updated);

            // Verify the original inventory values were restored.
            try (Cursor cursor = db.query(
                    "inventory",
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            )) {

                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));

                assertEquals("Laptop", cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals(15, cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantity")));
            }

            // Verify the original transaction history remains intact.
            try (Cursor cursor = db.query(
                    "inventory_transactions",
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            )) {

                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow("inventory_id")));

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                                "original_inventory_id")));

                assertEquals("Laptop", cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals("ADD", cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_type")));

                assertEquals(0, cursor.getInt(
                        cursor.getColumnIndexOrThrow("previous_quantity")));

                assertEquals(15, cursor.getInt(
                        cursor.getColumnIndexOrThrow("new_quantity")));

                // Confirm the original timestamp remains available.
                String transactionDate = cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_date"));

                assertNotNull(transactionDate);
                assertFalse(transactionDate.trim().isEmpty());
            }

        } finally {

            // Remove the simulated database failure.
            db.execSQL(
                    "DROP TRIGGER IF EXISTS simulate_update_history_failure");
        }

        // Verify normal inventory updates can resume.
        boolean recovered = databaseHelper.updateInventoryItem(
                (int) inventoryId, "Gaming Laptop", 25);

        assertTrue(recovered);

        // Verify the recovered inventory update.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals("Gaming Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals(25, cursor.getInt(
                    cursor.getColumnIndexOrThrow("quantity")));
        }

        // Verify both successful transaction records exist.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            assertEquals(2, cursor.getCount());

            String[] expectedTypes = {"ADD", "UPDATE"};
            String[] expectedNames = {"Laptop", "Gaming Laptop"};
            int[] expectedPreviousQuantities = {0, 15};
            int[] expectedNewQuantities = {15, 25};

            for (int i = 0; i < expectedTypes.length; i++) {

                assertTrue(cursor.moveToNext());

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow("inventory_id")));

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                                "original_inventory_id")));

                assertEquals(expectedNames[i], cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals(expectedTypes[i], cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_type")));

                assertEquals(expectedPreviousQuantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("previous_quantity")));

                assertEquals(expectedNewQuantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("new_quantity")));

                // Confirm each transaction has a timestamp.
                String transactionDate = cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_date"));

                assertNotNull(transactionDate);
                assertFalse(transactionDate.trim().isEmpty());
            }
        }
    }

    @Test
    public void deleteInventoryItem_rollsBackWhenDeletionFails() {

        // Create a valid inventory item and transaction.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Simulate a failure when deleting an inventory item.
        db.execSQL(
                "CREATE TRIGGER simulate_inventory_delete_failure " +
                        "BEFORE DELETE ON inventory " +
                        "BEGIN " +
                        "SELECT RAISE(ABORT, 'Simulated inventory deletion failure'); " +
                        "END"
        );

        try {

            // Attempt to delete the inventory item.
            boolean deleted = databaseHelper.deleteInventoryItem(
                    (int) inventoryId);

            // Verify the application reports an unsuccessful deletion.
            assertFalse(deleted);

            // Verify the original inventory record remains intact.
            try (Cursor cursor = db.query(
                    "inventory",
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            )) {

                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));

                assertEquals("Laptop", cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals(15, cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantity")));
            }

            // Verify the incomplete DELETE history was rolled back.
            try (Cursor cursor = db.query(
                    "inventory_transactions",
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            )) {

                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());

                // Verify the original foreign key remains intact.
                assertFalse(cursor.isNull(
                        cursor.getColumnIndexOrThrow("inventory_id")));

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow("inventory_id")));

                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                                "original_inventory_id")));

                assertEquals("Laptop", cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals("ADD", cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_type")));

                assertEquals(0, cursor.getInt(
                        cursor.getColumnIndexOrThrow("previous_quantity")));

                assertEquals(15, cursor.getInt(
                        cursor.getColumnIndexOrThrow("new_quantity")));

                // Confirm the original timestamp remains available.
                String transactionDate = cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_date"));

                assertNotNull(transactionDate);
                assertFalse(transactionDate.trim().isEmpty());
            }

        } finally {

            // Remove the simulated database failure.
            db.execSQL(
                    "DROP TRIGGER IF EXISTS simulate_inventory_delete_failure");
        }

        // Verify normal inventory deletion can resume.
        boolean recovered = databaseHelper.deleteInventoryItem(
                (int) inventoryId);

        assertTrue(recovered);

        // Verify the inventory item was successfully removed.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(0, cursor.getCount());
        }

        // Verify both successful transaction records were preserved.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            assertEquals(2, cursor.getCount());

            String[] expectedTypes = {"ADD", "DELETE"};
            int[] expectedPreviousQuantities = {0, 15};
            int[] expectedNewQuantities = {15, 0};

            for (int i = 0; i < expectedTypes.length; i++) {

                assertTrue(cursor.moveToNext());

                // Verify the foreign key was automatically cleared.
                assertTrue(cursor.isNull(
                        cursor.getColumnIndexOrThrow("inventory_id")));

                // Verify the original inventory ID was preserved.
                assertEquals(inventoryId, cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                                "original_inventory_id")));

                assertEquals("Laptop", cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals(expectedTypes[i], cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_type")));

                assertEquals(expectedPreviousQuantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("previous_quantity")));

                assertEquals(expectedNewQuantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("new_quantity")));

                // Confirm each transaction has a timestamp.
                String transactionDate = cursor.getString(
                        cursor.getColumnIndexOrThrow("transaction_date"));

                assertNotNull(transactionDate);
                assertFalse(transactionDate.trim().isEmpty());
            }
        }
    }

    @Test
    public void checkConstraint_rejectsInvalidTransactionQuantities() {

        // Create a valid inventory item and transaction.
        long inventoryId =
                databaseHelper.addInventoryItem("Laptop", 15);

        assertTrue(inventoryId > 0);

        // Define invalid previous and new quantity combinations.
        Object[][] invalidQuantities = {
                {-5, 15},
                {15, -10},
                {2147483648L, 15},
                {15, 2147483648L},
                {2.5, 15},
                {15, 3.5},
                {"invalid", 15},
                {15, "invalid"}
        };

        // Attempt to insert each invalid transaction directly.
        for (Object[] quantities : invalidQuantities) {

            boolean rejected = false;

            try {

                db.execSQL(
                        "INSERT INTO inventory_transactions " +
                                "(inventory_id, original_inventory_id, " +
                                "item_name, transaction_type, " +
                                "previous_quantity, new_quantity) " +
                                "VALUES (?, ?, ?, ?, ?, ?)",
                        new Object[]{
                                inventoryId,
                                inventoryId,
                                "Laptop",
                                "UPDATE",
                                quantities[0],
                                quantities[1]
                        }
                );

            } catch (android.database.sqlite.SQLiteConstraintException e) {

                // Confirm the database rejected the invalid values.
                rejected = true;
            }

            assertTrue(
                    "Invalid transaction quantities were accepted: "
                            + quantities[0] + ", " + quantities[1],
                    rejected
            );

            // Verify no invalid transaction was stored.
            try (Cursor cursor = db.query(
                    "inventory_transactions",
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            )) {

                assertEquals(1, cursor.getCount());
            }
        }

        // Verify the original transaction remains intact.
        try (Cursor cursor = db.query(
                "inventory_transactions",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("inventory_id")));

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow(
                            "original_inventory_id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals("ADD", cursor.getString(
                    cursor.getColumnIndexOrThrow("transaction_type")));

            assertEquals(0, cursor.getInt(
                    cursor.getColumnIndexOrThrow("previous_quantity")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("new_quantity")));

            // Confirm the original transaction has a timestamp.
            String transactionDate = cursor.getString(
                    cursor.getColumnIndexOrThrow("transaction_date"));

            assertNotNull(transactionDate);
            assertFalse(transactionDate.trim().isEmpty());
        }

        // Verify the original inventory record remains intact.
        try (Cursor cursor = db.query(
                "inventory",
                null,
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(inventoryId, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("quantity")));
        }
    }

    @After
    public void tearDown() {

        // Close the temporary database after each test.
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}