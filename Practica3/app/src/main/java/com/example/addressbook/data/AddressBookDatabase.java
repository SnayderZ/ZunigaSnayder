package com.example.addressbook.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {ContactEntity.class}, version = 1, exportSchema = false)
public abstract class AddressBookDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "address_book.db";
    private static volatile AddressBookDatabase instance;

    public abstract ContactDao contactDao();

    public static AddressBookDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AddressBookDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AddressBookDatabase.class,
                                    DATABASE_NAME)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }

        return instance;
    }
}
