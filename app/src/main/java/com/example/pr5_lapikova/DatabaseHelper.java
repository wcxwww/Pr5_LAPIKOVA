package com.example.pr5_lapikova;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "contacts_db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_CONTACTS = "contacts";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_ADDRESS = "address";
    private static final String COLUMN_AGE = "age";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_CONTACTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_PHONE + " TEXT NOT NULL, " +
                COLUMN_EMAIL + " TEXT, " +
                COLUMN_ADDRESS + " TEXT, " +
                COLUMN_AGE + " INTEGER)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }

    public boolean addContact(Contact contact) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, contact.getName());
        values.put(COLUMN_PHONE, contact.getPhone());
        values.put(COLUMN_EMAIL, contact.getEmail());
        values.put(COLUMN_ADDRESS, contact.getAddress());
        values.put(COLUMN_AGE, contact.getAge());

        long result = db.insert(TABLE_CONTACTS, null, values);
        db.close();

        return result != -1;
    }

    public Contact findContactByPhone(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_CONTACTS,
                new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_PHONE, COLUMN_EMAIL, COLUMN_ADDRESS, COLUMN_AGE},
                COLUMN_PHONE + " = ?",
                new String[]{phone},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Contact contact = new Contact(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getInt(5)
            );
            cursor.close();
            db.close();
            return contact;
        }

        if (cursor != null) cursor.close();
        db.close();
        return null;
    }

    public boolean updateContact(String phone, String newName, String newPhone, String newEmail, String newAddress, int newAge) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, newName);
        values.put(COLUMN_PHONE, newPhone);
        values.put(COLUMN_EMAIL, newEmail);
        values.put(COLUMN_ADDRESS, newAddress);
        values.put(COLUMN_AGE, newAge);

        int result = db.update(TABLE_CONTACTS, values, COLUMN_PHONE + " = ?", new String[]{phone});
        db.close();

        return result > 0;
    }

    public boolean deleteContact(String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_CONTACTS, COLUMN_PHONE + " = ?", new String[]{phone});
        db.close();

        return result > 0;
    }

    public List<Contact> getAllContacts() {
        List<Contact> contactList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CONTACTS, null);

        if (cursor.moveToFirst()) {
            do {
                Contact contact = new Contact(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getInt(5)
                );
                contactList.add(contact);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return contactList;
    }

    public String getAllContactsAsString() {
        List<Contact> contacts = getAllContacts();
        if (contacts.isEmpty()) {
            return "База данных пуста";
        }

        StringBuilder sb = new StringBuilder();
        for (Contact c : contacts) {
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            sb.append("ID: ").append(c.getId()).append("\n");
            sb.append("Имя: ").append(c.getName()).append("\n");
            sb.append("Телефон: ").append(c.getPhone()).append("\n");
            sb.append("Email: ").append(c.getEmail()).append("\n");
            sb.append("Адрес: ").append(c.getAddress()).append("\n");
            sb.append("Возраст: ").append(c.getAge()).append("\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        }
        return sb.toString();
    }
}