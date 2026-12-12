
package com.example.ebonyandersoninventoryapp;

import android.content.Context;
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
public class DatabaseHelperTest {

    private DatabaseHelper databaseHelper;

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry
                .getInstrumentation().getTargetContext();

        // Create an isolated in-memory test database.
        databaseHelper = new DatabaseHelper(context, null);
    }

    @After
    public void tearDown() {
        // Close the database after each test.
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    @Test
    public void addUser_storesHashedPassword() {

        String username = "TestUser";
        String password = "Inventory123!";

        // Create a test account.
        assertTrue(databaseHelper.addUser(username, password));

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        // Retrieve the stored password directly from SQLite.
        try (Cursor cursor = db.query(
                "users",
                new String[]{"password"},
                "username = ?",
                new String[]{username},
                null,
                null,
                null
        )) {
            assertTrue(cursor.moveToFirst());

            String storedHash = cursor.getString(
                    cursor.getColumnIndexOrThrow("password"));

            // Confirm the original password is not stored.
            assertNotEquals(password, storedHash);

            // Confirm the stored hash matches the original password.
            assertTrue(PasswordHasher.verifyPassword(
                    password, storedHash));
        }
    }

    @Test
    public void checkUser_acceptsCorrectPassword() {

        // Create a test account.
        assertTrue(databaseHelper.addUser(
                "TestUser", "Inventory123!"));

        // Confirm valid credentials are accepted.
        assertTrue(databaseHelper.checkUser(
                "TestUser", "Inventory123!"));
    }

    @Test
    public void checkUser_rejectsIncorrectPassword() {

        // Create a test account.
        assertTrue(databaseHelper.addUser(
                "TestUser", "Inventory123!"));

        // Confirm an incorrect password is rejected.
        assertFalse(databaseHelper.checkUser(
                "TestUser", "WrongPassword!"));
    }

    @Test
    public void checkUser_rejectsUnknownUsername() {

        // Confirm an account that does not exist cannot log in.
        assertFalse(databaseHelper.checkUser(
                "UnknownUser", "Inventory123!"));
    }

    @Test
    public void addUser_rejectsDuplicateUsername() {

        // Create the original account.
        assertTrue(databaseHelper.addUser(
                "TestUser", "Inventory123!"));

        // Reject a second account with the same username.
        assertFalse(databaseHelper.addUser(
                "TestUser", "DifferentPassword!"));

        // Confirm the original account remains unchanged.
        assertTrue(databaseHelper.checkUser(
                "TestUser", "Inventory123!"));

        assertFalse(databaseHelper.checkUser(
                "TestUser", "DifferentPassword!"));
    }

}
