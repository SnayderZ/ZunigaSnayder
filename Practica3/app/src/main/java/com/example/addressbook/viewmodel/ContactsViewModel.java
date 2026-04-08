package com.example.addressbook.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.addressbook.data.ContactEntity;
import com.example.addressbook.data.ContactRepository;

import java.util.List;

public class ContactsViewModel extends AndroidViewModel {

    private final ContactRepository repository;
    private final LiveData<List<ContactEntity>> contacts;

    public ContactsViewModel(@NonNull Application application) {
        super(application);
        repository = ContactRepository.getInstance(application);
        contacts = repository.getAllContacts();
    }

    public LiveData<List<ContactEntity>> getContacts() {
        return contacts;
    }
}
