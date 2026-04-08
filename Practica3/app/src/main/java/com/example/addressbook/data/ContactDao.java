package com.example.addressbook.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ContactDao {

    @Query("SELECT * FROM contacts ORDER BY LOWER(name) ASC")
    LiveData<List<ContactEntity>> getAllContacts();

    @Query("SELECT * FROM contacts WHERE id = :contactId LIMIT 1")
    LiveData<ContactEntity> getContactById(long contactId);

    @Insert
    long insert(ContactEntity contact);

    @Update
    int update(ContactEntity contact);

    @Delete
    int delete(ContactEntity contact);
}
