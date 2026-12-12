package com.example.ebonyandersoninventoryapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;


public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "inventory.db";
    private static final int DATABASE_VERSION = 3;


    // Use the standard database for normal application operations.
    public DatabaseHelper(Context context) {
        this(context, DATABASE_NAME);
    }

    // Allow a separate database configuration for testing.
    DatabaseHelper(Context context, String databaseName) {
        super(context, databaseName, null, DATABASE_VERSION);
    }

    // Enable foreign key enforcement for database relationships.
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Create the user accounts table.
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL)");

        // Create the inventory table with database-level validation.
        createInventoryTable(db);

        // Create the inventory transaction history table.
        createInventoryTransactionsTable(db);
    }

    // Create the inventory table with database-level constraints.
    private void createInventoryTable(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE inventory (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "item_name TEXT NOT NULL " +
                "CHECK(length(trim(item_name)) > 0), " +
                "quantity INTEGER NOT NULL " +
                "CHECK(typeof(quantity) = 'integer' " +
                "AND quantity BETWEEN 0 AND 2147483647))");
    }

    // Create the inventory transaction history table.
    private void createInventoryTransactionsTable(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE inventory_transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "inventory_id INTEGER, " +
                "original_inventory_id INTEGER NOT NULL, " +
                "item_name TEXT NOT NULL, " +
                "transaction_type TEXT NOT NULL " +
                "CHECK(transaction_type IN ('ADD', 'UPDATE', 'DELETE')), " +
                "previous_quantity INTEGER NOT NULL " +
                "CHECK(typeof(previous_quantity) = 'integer' " +
                "AND previous_quantity BETWEEN 0 AND 2147483647), " +
                "new_quantity INTEGER NOT NULL " +
                "CHECK(typeof(new_quantity) = 'integer' " +
                "AND new_quantity BETWEEN 0 AND 2147483647), " +
                "transaction_date TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "CHECK(inventory_id IS NULL OR inventory_id = original_inventory_id), " +
                "FOREIGN KEY(inventory_id) REFERENCES inventory(id) " +
                "ON DELETE SET NULL)");

        // Improve transaction lookup by inventory item ID.
        db.execSQL("CREATE INDEX idx_transactions_inventory_id " +
                "ON inventory_transactions(inventory_id)");

        // Support historical lookups after inventory deletion.
        db.execSQL("CREATE INDEX idx_transactions_original_inventory_id " +
                "ON inventory_transactions(original_inventory_id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        // Version 2: Convert existing plaintext passwords to hashes.
        if (oldVersion < 2 && newVersion >= 2) {
            migratePasswordsToHashes(db);
        }

        // Version 3: Strengthen inventory validation and add transaction history.
        if (oldVersion < 3 && newVersion >= 3) {
            migrateInventoryTable(db);
            createInventoryTransactionsTable(db);
        }
    }

    // Preserve existing inventory while adding database constraints.
    private void migrateInventoryTable(SQLiteDatabase db) {

        long previousSequence = 0;

        // Preserve the highest previously assigned inventory ID.
        try (Cursor cursor = db.rawQuery(
                "SELECT seq FROM sqlite_sequence WHERE name = ?",
                new String[]{"inventory"}
        )) {
            if (cursor.moveToFirst()) {
                previousSequence = cursor.getLong(0);
            }
        }

        // Preserve the original inventory table temporarily.
        db.execSQL("ALTER TABLE inventory RENAME TO inventory_legacy");

        // Create the enhanced inventory table.
        createInventoryTable(db);

        // Copy existing records while preserving their original IDs.
        db.execSQL("INSERT INTO inventory (id, item_name, quantity) " +
                "SELECT id, item_name, quantity FROM inventory_legacy");

        // Remove the legacy table after a successful copy.
        db.execSQL("DROP TABLE inventory_legacy");

        // Preserve the autoincrement sequence without lowering it.
        db.execSQL("INSERT INTO sqlite_sequence (name, seq) " +
                "SELECT 'inventory', 0 WHERE NOT EXISTS " +
                "(SELECT 1 FROM sqlite_sequence WHERE name = 'inventory')");

        db.execSQL("UPDATE sqlite_sequence SET seq = MAX(seq, ?) " +
                        "WHERE name = ?",
                new Object[]{previousSequence, "inventory"});
    }

    // Convert existing plaintext passwords into salted password hashes.
    private void migratePasswordsToHashes(SQLiteDatabase db) {

        Long lastUserId = null;

        while (true) {
            long userId;
            String plaintextPassword;

            // Retrieve one account at a time in ID order.
            try (Cursor cursor = db.query(
                    "users",
                    new String[]{"id", "password"},
                    lastUserId == null ? null : "id > ?",
                    lastUserId == null ? null :
                            new String[]{String.valueOf(lastUserId)},
                    null,
                    null,
                    "id ASC",
                    "1"
            )) {
                if (!cursor.moveToFirst()) {
                    break;
                }

                userId = cursor.getLong(
                        cursor.getColumnIndexOrThrow("id"));

                plaintextPassword = cursor.getString(
                        cursor.getColumnIndexOrThrow("password"));
            }

            // Reject invalid legacy passwords without losing account data.
            if (plaintextPassword == null || plaintextPassword.isEmpty()) {
                throw new IllegalStateException(
                        "Invalid legacy password during migration");
            }

            // Hash the password after the cursor has closed.
            String passwordHash =
                    PasswordHasher.hashPassword(plaintextPassword);

            ContentValues values = new ContentValues();
            values.put("password", passwordHash);

            // Update only the selected account.
            int rowsUpdated = db.update(
                    "users",
                    values,
                    "id = ?",
                    new String[]{String.valueOf(userId)}
            );

            // Stop the migration if an account cannot be updated.
            if (rowsUpdated != 1) {
                throw new IllegalStateException(
                        "Password migration failed");
            }

            lastUserId = userId;
        }
    }


    // Create a new user account with a securely hashed password.
    public boolean addUser(String username, String password) {

        // Reject missing or empty credentials.
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }

        // Hash the password before storing it in the database.
        String passwordHash = PasswordHasher.hashPassword(password);

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("username", username.trim());
        values.put("password", passwordHash);

        // Return false if the account cannot be created.
        long result = db.insert("users", null, values);

        return result != -1;
    }


    // Authenticate a user by verifying their stored password hash.
    public boolean checkUser(String username, String password) {

        // Reject missing or empty login credentials.
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }

        SQLiteDatabase db = this.getReadableDatabase();

        // Retrieve only the stored password hash for the selected user.
        try (Cursor cursor = db.query(
                "users",
                new String[]{"password"},
                "username = ?",
                new String[]{username.trim()},
                null,
                null,
                null
        )) {

            // Reject the login if the username does not exist.
            if (!cursor.moveToFirst()) {
                return false;
            }

            String storedHash = cursor.getString(
                    cursor.getColumnIndexOrThrow("password"));

            // Verify the entered password against the stored hash.
            return PasswordHasher.verifyPassword(password, storedHash);
        }
    }

    // Record an inventory change in the transaction history.
    private void recordInventoryTransaction(
            SQLiteDatabase db,
            long inventoryId,
            String itemName,
            String transactionType,
            int previousQuantity,
            int newQuantity
    ) {
        ContentValues values = new ContentValues();

        values.put("inventory_id", inventoryId);
        values.put("original_inventory_id", inventoryId);
        values.put("item_name", itemName);
        values.put("transaction_type", transactionType);
        values.put("previous_quantity", previousQuantity);
        values.put("new_quantity", newQuantity);

        // Throw an exception if the history record cannot be saved.
        db.insertOrThrow("inventory_transactions", null, values);
    }

    // Add an inventory item and its history as one atomic transaction.
    public long addInventoryItem(String itemName, int quantity) {

        // Reject invalid inventory information.
        if (itemName == null || itemName.trim().isEmpty()
                || quantity < 0) {
            return -1;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        // Begin an atomic database transaction.
        db.beginTransaction();

        try {
            ContentValues values = new ContentValues();
            values.put("item_name", itemName.trim());
            values.put("quantity", quantity);

            // Insert the inventory item and retrieve its generated ID.
            long inventoryId = db.insertOrThrow(
                    "inventory", null, values);

            // Record the initial inventory quantity.
            recordInventoryTransaction(
                    db,
                    inventoryId,
                    itemName.trim(),
                    "ADD",
                    0,
                    quantity
            );

            // Commit only when both operations succeed.
            db.setTransactionSuccessful();

            return inventoryId;

        } catch (android.database.sqlite.SQLiteException e) {

            // Report the failure without exposing inventory data.
            android.util.Log.e(
                    "DatabaseHelper",
                    "Inventory creation transaction failed"
            );

            return -1;

        } finally {

            // Commit successful transactions or roll back failed ones.
            db.endTransaction();
        }
    }

    public Cursor getAllInventoryItems() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM inventory ORDER BY id DESC",
                null
        );
    }

    // Delete an inventory item while preserving its transaction history.
    public boolean deleteInventoryItem(int id) {

        // Reject invalid inventory IDs.
        if (id <= 0) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        // Begin an atomic database transaction.
        db.beginTransaction();

        try {
            String itemName;
            int previousQuantity;

            // Retrieve the inventory information before deletion.
            try (Cursor cursor = db.query(
                    "inventory",
                    new String[]{"item_name", "quantity"},
                    "id = ?",
                    new String[]{String.valueOf(id)},
                    null,
                    null,
                    null
            )) {
                // Reject deletion if the inventory item does not exist.
                if (!cursor.moveToFirst()) {
                    return false;
                }

                itemName = cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name"));

                previousQuantity = cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantity"));
            }

            // Record the deletion before removing the inventory item.
            recordInventoryTransaction(
                    db,
                    id,
                    itemName,
                    "DELETE",
                    previousQuantity,
                    0
            );

            // Delete only the selected inventory item.
            int rowsDeleted = db.delete(
                    "inventory",
                    "id = ?",
                    new String[]{String.valueOf(id)}
            );

            // Stop the transaction if deletion is unsuccessful.
            if (rowsDeleted != 1) {
                return false;
            }

            // Commit only when both operations succeed.
            db.setTransactionSuccessful();

            return true;

        } catch (android.database.sqlite.SQLiteException e) {

            // Report the failure without exposing inventory data.
            android.util.Log.e(
                    "DatabaseHelper",
                    "Inventory deletion transaction failed"
            );

            return false;

        } finally {

            // Commit successful transactions or roll back failed ones.
            db.endTransaction();
        }
    }

    // Update an inventory item and its history as one atomic transaction.
    public boolean updateInventoryItem(int id, String itemName, int quantity) {

        // Reject invalid inventory information.
        if (id <= 0 || itemName == null || itemName.trim().isEmpty()
                || quantity < 0) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        // Begin an atomic database transaction.
        db.beginTransaction();

        try {
            int previousQuantity;

            // Retrieve the existing quantity before making changes.
            try (Cursor cursor = db.query(
                    "inventory",
                    new String[]{"quantity"},
                    "id = ?",
                    new String[]{String.valueOf(id)},
                    null,
                    null,
                    null
            )) {
                // Reject the update if the inventory item does not exist.
                if (!cursor.moveToFirst()) {
                    return false;
                }

                previousQuantity = cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantity"));
            }

            // Prepare the updated inventory information.
            ContentValues values = new ContentValues();
            values.put("item_name", itemName.trim());
            values.put("quantity", quantity);

            // Update only the selected inventory item.
            int rowsUpdated = db.update(
                    "inventory",
                    values,
                    "id = ?",
                    new String[]{String.valueOf(id)}
            );

            // Stop the transaction if the update is unsuccessful.
            if (rowsUpdated != 1) {
                return false;
            }

            // Record the previous and updated quantities.
            recordInventoryTransaction(
                    db,
                    id,
                    itemName.trim(),
                    "UPDATE",
                    previousQuantity,
                    quantity
            );

            // Commit only when both operations succeed.
            db.setTransactionSuccessful();

            return true;

        } catch (android.database.sqlite.SQLiteException e) {

            // Report the failure without exposing inventory data.
            android.util.Log.e(
                    "DatabaseHelper",
                    "Inventory update transaction failed"
            );

            return false;

        } finally {

            // Commit successful transactions or roll back failed ones.
            db.endTransaction();
        }
    }
}
