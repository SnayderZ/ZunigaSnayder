package com.example.addressbook.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.addressbook.data.ContactRepository;

public class ContactDetailViewModelFactory implements ViewModelProvider.Factory {

    private final ContactRepository repository;
    private final long contactId;

    public ContactDetailViewModelFactory(ContactRepository repository, long contactId) {
        this.repository = repository;
        this.contactId = contactId;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(ContactDetailViewModel.class)) {
            return (T) new ContactDetailViewModel(repository, contactId);
        }

        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
