
package com.example.ebonyandersoninventoryapp;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DatabaseMigrationTest {

    private static final String TEST_DATABASE_NAME =
            "inventory_migration_test.db";

    private Context context;
    private DatabaseHelper databaseHelper;

    @Before
    public void setUp() {
        context = InstrumentationRegistry
                .getInstrumentation().getTargetContext();

        // Remove any previous migration test database.
        context.deleteDatabase(TEST_DATABASE_NAME);
    }

    @After
    public void tearDown() {

        // Close the database after testing.
        if (databaseHelper != null) {
            databaseHelper.close();
        }

        // Remove only the temporary test database.
        context.deleteDatabase(TEST_DATABASE_NAME);
    }

    // Recreate the original version 1 database structure.
    private void createVersionOneDatabase() {

        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {

            db.execSQL("CREATE TABLE users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL)");

            db.execSQL("CREATE TABLE inventory (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "item_name TEXT NOT NULL, " +
                    "quantity INTEGER NOT NULL)");

            // Identify the database as version 1.
            db.setVersion(1);
        }
    }

    // Recreate the version 2 database structure.
    private void createVersionTwoDatabase() {

        // Version 2 uses the same table structure as version 1.
        createVersionOneDatabase();

        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {

            // Identify the database as version 2.
            db.setVersion(2);
        }
    }

    @Test
    public void migration_rollsBackWhenInventoryIsInvalid() {

        // Create the original version 1 database.
        createVersionOneDatabase();

        String originalPassword = "LegacyPassword123!";

        // Insert an existing account and inventory records.
        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {

            ContentValues user = new ContentValues();
            user.put("id", 1);
            user.put("username", "LegacyUser");
            user.put("password", originalPassword);

            assertTrue(db.insert("users", null, user) != -1);

            ContentValues validItem = new ContentValues();
            validItem.put("id", 1);
            validItem.put("item_name", "Laptop");
            validItem.put("quantity", 15);

            assertTrue(db.insert(
                    "inventory", null, validItem) != -1);

            // Insert a quantity allowed by the legacy database.
            ContentValues invalidItem = new ContentValues();
            invalidItem.put("id", 2);
            invalidItem.put("item_name", "Keyboard");
            invalidItem.put("quantity", -5);

            assertTrue(db.insert(
                    "inventory", null, invalidItem) != -1);
        }

        // Attempt to upgrade the database to version 3.
        databaseHelper = new DatabaseHelper(
                context, TEST_DATABASE_NAME);

        try {

            databaseHelper.getWritableDatabase();

            fail("Migration should fail for a negative quantity");

        } catch (android.database.sqlite.SQLiteConstraintException expected) {

            // Confirm the inventory constraint caused the failure.
            assertNotNull(expected.getMessage());

            assertTrue(expected.getMessage()
                    .contains("CHECK constraint failed"));
        }

        // Close the helper before inspecting the original database.
        databaseHelper.close();

        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {

            // Confirm the database version was not changed.
            assertEquals(1, db.getVersion());

            // Verify the password migration was reversed.
            try (Cursor cursor = db.query(
                    "users",
                    new String[]{"id", "username", "password"},
                    null,
                    null,
                    null,
                    null,
                    null
            )) {

                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());

                assertEquals(1, cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));

                assertEquals("LegacyUser", cursor.getString(
                        cursor.getColumnIndexOrThrow("username")));

                assertEquals(originalPassword, cursor.getString(
                        cursor.getColumnIndexOrThrow("password")));
            }

            // Verify both original inventory records remain unchanged.
            try (Cursor cursor = db.query(
                    "inventory",
                    new String[]{"id", "item_name", "quantity"},
                    null,
                    null,
                    null,
                    null,
                    "id ASC"
            )) {

                assertEquals(2, cursor.getCount());

                long[] expectedIds = {1, 2};
                String[] expectedNames = {"Laptop", "Keyboard"};
                int[] expectedQuantities = {15, -5};

                for (int i = 0; i < expectedIds.length; i++) {

                    assertTrue(cursor.moveToNext());

                    assertEquals(expectedIds[i], cursor.getLong(
                            cursor.getColumnIndexOrThrow("id")));

                    assertEquals(expectedNames[i], cursor.getString(
                            cursor.getColumnIndexOrThrow("item_name")));

                    assertEquals(expectedQuantities[i], cursor.getInt(
                            cursor.getColumnIndexOrThrow("quantity")));
                }
            }

            // Confirm no partially migrated tables remain.
            try (Cursor cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM sqlite_master " +
                            "WHERE type = ? AND name IN (?, ?)",
                    new String[]{
                            "table",
                            "inventory_legacy",
                            "inventory_transactions"
                    }
            )) {

                assertTrue(cursor.moveToFirst());
                assertEquals(0, cursor.getInt(0));
            }

            // Confirm the original autoincrement sequence was restored.
            try (Cursor cursor = db.rawQuery(
                    "SELECT seq FROM sqlite_sequence WHERE name = ?",
                    new String[]{"inventory"}
            )) {

                assertTrue(cursor.moveToFirst());
                assertEquals(2, cursor.getLong(0));
            }
        }
    }

    @Test
    public void migration_preservesInventoryAutoIncrementSequence() {

        // Create the version 2 database.
        createVersionTwoDatabase();

        // Insert inventory records with nonconsecutive IDs.
        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {

            long[] itemIds = {1, 5, 10};

            String[] itemNames = {
                    "Laptop",
                    "Keyboard",
                    "Monitor"
            };

            for (int i = 0; i < itemIds.length; i++) {

                ContentValues values = new ContentValues();
                values.put("id", itemIds[i]);
                values.put("item_name", itemNames[i]);
                values.put("quantity", 15);

                assertTrue(db.insert(
                        "inventory", null, values) != -1);
            }

            // Delete the item with the highest assigned ID.
            int rowsDeleted = db.delete(
                    "inventory",
                    "id = ?",
                    new String[]{"10"}
            );

            assertEquals(1, rowsDeleted);

            // Confirm the original autoincrement sequence.
            try (Cursor cursor = db.rawQuery(
                    "SELECT seq FROM sqlite_sequence WHERE name = ?",
                    new String[]{"inventory"}
            )) {

                assertTrue(cursor.moveToFirst());
                assertEquals(10, cursor.getLong(0));
            }
        }

        // Upgrade the database to version 3.
        databaseHelper = new DatabaseHelper(
                context, TEST_DATABASE_NAME);

        SQLiteDatabase upgradedDb =
                databaseHelper.getWritableDatabase();

        assertEquals(3, upgradedDb.getVersion());

        // Confirm the autoincrement sequence was preserved.
        try (Cursor cursor = upgradedDb.rawQuery(
                "SELECT seq FROM sqlite_sequence WHERE name = ?",
                new String[]{"inventory"}
        )) {

            assertTrue(cursor.moveToFirst());
            assertEquals(10, cursor.getLong(0));
        }

        // Add a new item using the enhanced database helper.
        long newInventoryId =
                databaseHelper.addInventoryItem("Mouse", 20);

        // Confirm previously assigned IDs are not reused.
        assertEquals(11, newInventoryId);

        // Verify the new item and remaining inventory records.
        try (Cursor cursor = upgradedDb.query(
                "inventory",
                new String[]{"id"},
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            assertEquals(3, cursor.getCount());

            long[] expectedIds = {1, 5, 11};

            for (long expectedId : expectedIds) {

                assertTrue(cursor.moveToNext());
                assertEquals(expectedId, cursor.getLong(0));
            }
        }
    }

    @Test
    public void migration_preservesVersionTwoData() {

        // Create the version 2 database.
        createVersionTwoDatabase();

        String username = "VersionTwoUser";
        String password = "VersionTwoPassword123!";
        String originalHash = PasswordHasher.hashPassword(password);

        // Insert an existing account and inventory item.
        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {

            assertEquals(2, db.getVersion());

            ContentValues user = new ContentValues();
            user.put("id", 1);
            user.put("username", username);
            user.put("password", originalHash);

            assertTrue(db.insert("users", null, user) != -1);

            ContentValues item = new ContentValues();
            item.put("id", 5);
            item.put("item_name", "Laptop");
            item.put("quantity", 15);

            assertTrue(db.insert("inventory", null, item) != -1);
        }

        // Upgrade the database to version 3.
        databaseHelper = new DatabaseHelper(
                context, TEST_DATABASE_NAME);

        SQLiteDatabase upgradedDb =
                databaseHelper.getWritableDatabase();

        assertEquals(3, upgradedDb.getVersion());

        // Verify the existing password hash remains unchanged.
        try (Cursor cursor = upgradedDb.query(
                "users",
                new String[]{"id", "username", "password"},
                "username = ?",
                new String[]{username},
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(1, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals(originalHash, cursor.getString(
                    cursor.getColumnIndexOrThrow("password")));
        }

        // Confirm the existing account can still log in.
        assertTrue(databaseHelper.checkUser(username, password));

        // Confirm an incorrect password is rejected.
        assertFalse(databaseHelper.checkUser(
                username, "WrongPassword!"));

        // Verify the original inventory record is preserved.
        try (Cursor cursor = upgradedDb.query(
                "inventory",
                new String[]{"id", "item_name", "quantity"},
                null,
                null,
                null,
                null,
                null
        )) {

            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            assertEquals(5, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            assertEquals("Laptop", cursor.getString(
                    cursor.getColumnIndexOrThrow("item_name")));

            assertEquals(15, cursor.getInt(
                    cursor.getColumnIndexOrThrow("quantity")));
        }

        // Confirm the new transaction history table exists.
        try (Cursor cursor = upgradedDb.rawQuery(
                "SELECT COUNT(*) FROM inventory_transactions",
                null
        )) {

            assertTrue(cursor.moveToFirst());
            assertEquals(0, cursor.getInt(0));
        }
    }

    @Test
    public void migration_preservesExistingUserAccount() {

        // Create the original version 1 database.
        createVersionOneDatabase();

        String username = "LegacyUser";
        String password = "LegacyPassword123!";

        // Insert an account using the original plaintext format.
        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {
            ContentValues values = new ContentValues();
            values.put("id", 1);
            values.put("username", username);
            values.put("password", password);

            assertTrue(db.insert("users", null, values) != -1);
        }

        // Open the database using the enhanced version 3 helper.
        databaseHelper = new DatabaseHelper(
                context, TEST_DATABASE_NAME);

        SQLiteDatabase upgradedDb =
                databaseHelper.getWritableDatabase();

        // Confirm the database upgraded to version 3.
        assertEquals(3, upgradedDb.getVersion());

        // Confirm the existing account can still log in.
        assertTrue(databaseHelper.checkUser(username, password));

        // Confirm an incorrect password is rejected.
        assertFalse(databaseHelper.checkUser(
                username, "WrongPassword!"));

        // Verify the original account and migrated password.
        try (Cursor cursor = upgradedDb.query(
                "users",
                new String[]{"id", "username", "password"},
                "username = ?",
                new String[]{username},
                null,
                null,
                null
        )) {
            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            // Confirm the original account ID is preserved.
            assertEquals(1, cursor.getLong(
                    cursor.getColumnIndexOrThrow("id")));

            String storedHash = cursor.getString(
                    cursor.getColumnIndexOrThrow("password"));

            // Confirm the plaintext password was replaced.
            assertNotEquals(password, storedHash);

            // Confirm the migrated hash is valid.
            assertTrue(PasswordHasher.verifyPassword(
                    password, storedHash));
        }
    }

    @Test
    public void migration_preservesMultipleUserAccounts() {

        // Create the original version 1 database.
        createVersionOneDatabase();

        String[] usernames = {
                "LegacyUserOne",
                "LegacyUserTwo",
                "LegacyUserThree"
        };

        String[] passwords = {
                "LegacyPassword123!",
                "LegacyPassword456!",
                "LegacyPassword123!"
        };

        // Use nonconsecutive IDs to test migration across gaps.
        long[] userIds = {1, 5, 10};

        // Insert multiple accounts with plaintext passwords.
        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {
            for (int i = 0; i < usernames.length; i++) {

                ContentValues values = new ContentValues();
                values.put("id", userIds[i]);
                values.put("username", usernames[i]);
                values.put("password", passwords[i]);

                assertTrue(db.insert("users", null, values) != -1);
            }
        }

        // Upgrade the database to version 3.
        databaseHelper = new DatabaseHelper(
                context, TEST_DATABASE_NAME);

        SQLiteDatabase upgradedDb =
                databaseHelper.getWritableDatabase();

        assertEquals(3, upgradedDb.getVersion());

        String[] storedHashes = new String[usernames.length];

        // Verify every account was preserved and migrated.
        try (Cursor cursor = upgradedDb.query(
                "users",
                new String[]{"id", "username", "password"},
                null,
                null,
                null,
                null,
                "id ASC"
        )) {
            assertEquals(usernames.length, cursor.getCount());

            for (int i = 0; i < usernames.length; i++) {

                assertTrue(cursor.moveToNext());

                assertEquals(userIds[i], cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));

                assertEquals(usernames[i], cursor.getString(
                        cursor.getColumnIndexOrThrow("username")));

                storedHashes[i] = cursor.getString(
                        cursor.getColumnIndexOrThrow("password"));

                // Confirm plaintext passwords were replaced.
                assertNotEquals(passwords[i], storedHashes[i]);
            }
        }

        // Confirm every existing account can still log in.
        for (int i = 0; i < usernames.length; i++) {
            assertTrue(databaseHelper.checkUser(
                    usernames[i], passwords[i]));
        }

        // Identical passwords should produce different salted hashes.
        assertNotEquals(storedHashes[0], storedHashes[2]);
    }

    @Test
    public void migration_preservesExistingInventory() {

        // Create the original version 1 database.
        createVersionOneDatabase();

        long[] itemIds = {1, 5, 10};

        String[] itemNames = {
                "Laptop",
                "Keyboard",
                "Monitor"
        };

        int[] quantities = {15, 0, 25};

        // Insert inventory records into the original database.
        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {
            for (int i = 0; i < itemNames.length; i++) {

                ContentValues values = new ContentValues();
                values.put("id", itemIds[i]);
                values.put("item_name", itemNames[i]);
                values.put("quantity", quantities[i]);

                assertTrue(db.insert(
                        "inventory", null, values) != -1);
            }
        }

        // Upgrade the database to version 3.
        databaseHelper = new DatabaseHelper(
                context, TEST_DATABASE_NAME);

        SQLiteDatabase upgradedDb =
                databaseHelper.getWritableDatabase();

        assertEquals(3, upgradedDb.getVersion());

        // Verify all original inventory records remain unchanged.
        try (Cursor cursor = upgradedDb.query(
                "inventory",
                new String[]{"id", "item_name", "quantity"},
                null,
                null,
                null,
                null,
                "id ASC"
        )) {
            assertEquals(itemNames.length, cursor.getCount());

            for (int i = 0; i < itemNames.length; i++) {

                assertTrue(cursor.moveToNext());

                assertEquals(itemIds[i], cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));

                assertEquals(itemNames[i], cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals(quantities[i], cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantity")));
            }
        }
    }

    @Test
    public void migration_rollsBackWhenPasswordIsInvalid() {

        // Create the original version 1 database.
        createVersionOneDatabase();

        String originalPassword = "LegacyPassword123!";

        // Insert one valid account and one invalid account.
        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {
            ContentValues validUser = new ContentValues();
            validUser.put("id", 1);
            validUser.put("username", "ValidLegacyUser");
            validUser.put("password", originalPassword);

            assertTrue(db.insert(
                    "users", null, validUser) != -1);

            ContentValues invalidUser = new ContentValues();
            invalidUser.put("id", 2);
            invalidUser.put("username", "InvalidLegacyUser");
            invalidUser.put("password", "");

            assertTrue(db.insert(
                    "users", null, invalidUser) != -1);

            // Insert inventory data to verify it is preserved.
            ContentValues inventoryItem = new ContentValues();
            inventoryItem.put("id", 1);
            inventoryItem.put("item_name", "Laptop");
            inventoryItem.put("quantity", 15);

            assertTrue(db.insert(
                    "inventory", null, inventoryItem) != -1);
        }

        // Attempt to upgrade the database to version 3.
        databaseHelper = new DatabaseHelper(
                context, TEST_DATABASE_NAME);

        try {
            databaseHelper.getWritableDatabase();

            fail("Migration should fail for an empty password");

        } catch (IllegalStateException expected) {

            // Confirm the expected migration error occurred.
            assertEquals(
                    "Invalid legacy password during migration",
                    expected.getMessage());
        }

        // Close the helper before inspecting the original database.
        databaseHelper.close();

        try (SQLiteDatabase db = context.openOrCreateDatabase(
                TEST_DATABASE_NAME,
                Context.MODE_PRIVATE,
                null
        )) {

            // Confirm the failed upgrade did not change the version.
            assertEquals(1, db.getVersion());

            // Verify both original accounts remain unchanged.
            try (Cursor cursor = db.query(
                    "users",
                    new String[]{"id", "username", "password"},
                    null,
                    null,
                    null,
                    null,
                    "id ASC"
            )) {
                assertEquals(2, cursor.getCount());

                assertTrue(cursor.moveToNext());

                assertEquals(1, cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));

                assertEquals("ValidLegacyUser", cursor.getString(
                        cursor.getColumnIndexOrThrow("username")));

                // Confirm the first password update was reversed.
                assertEquals(originalPassword, cursor.getString(
                        cursor.getColumnIndexOrThrow("password")));

                assertTrue(cursor.moveToNext());

                assertEquals(2, cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));

                assertEquals("InvalidLegacyUser", cursor.getString(
                        cursor.getColumnIndexOrThrow("username")));

                assertEquals("", cursor.getString(
                        cursor.getColumnIndexOrThrow("password")));
            }

            // Confirm the original inventory record was preserved.
            try (Cursor cursor = db.query(
                    "inventory",
                    new String[]{"id", "item_name", "quantity"},
                    null,
                    null,
                    null,
                    null,
                    null
            )) {
                assertEquals(1, cursor.getCount());
                assertTrue(cursor.moveToFirst());

                assertEquals(1, cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")));

                assertEquals("Laptop", cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")));

                assertEquals(15, cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantity")));
            }
        }
    }
}
