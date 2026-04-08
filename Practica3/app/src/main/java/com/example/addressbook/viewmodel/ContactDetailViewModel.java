package com.example.addressbook.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.addressbook.data.ContactEntity;
import com.example.addressbook.data.ContactRepository;

public class ContactDetailViewModel extends ViewModel {

    private final LiveData<ContactEntity> contact;

    public ContactDetailViewModel(ContactRepository repository, long contactId) {
        contact = repository.getContactById(contactId);
    }

    public LiveData<ContactEntity> getContact() {
        return contact;
    }
}
