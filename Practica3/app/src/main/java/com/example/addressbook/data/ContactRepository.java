package com.example.addressbook.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ContactRepository {

    public interface RepositoryCallback<T> {
        void onComplete(T result);
    }

    private static volatile ContactRepository instance;

    private final ContactDao contactDao;
    private final ExecutorService executorService;
    private final Handler mainHandler;

    private ContactRepository(Context context) {
        contactDao = AddressBookDatabase.getInstance(context).contactDao();
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public static ContactRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (ContactRepository.class) {
                if (instance == null) {
                    instance = new ContactRepository(context.getApplicationContext());
                }
            }
        }

        return instance;
    }

    public LiveData<List<ContactEntity>> getAllContacts() {
        return contactDao.getAllContacts();
    }

    public LiveData<ContactEntity> getContactById(long contactId) {
        return contactDao.getContactById(contactId);
    }

    public void insert(ContactEntity contact, RepositoryCallback<Long> callback) {
        executorService.execute(() -> {
            long id = contactDao.insert(contact);
            mainHandler.post(() -> callback.onComplete(id));
        });
    }

    public void update(ContactEntity contact, RepositoryCallback<Integer> callback) {
        executorService.execute(() -> {
            int rows = contactDao.update(contact);
            mainHandler.post(() -> callback.onComplete(rows));
        });
    }

    public void delete(ContactEntity contact, RepositoryCallback<Integer> callback) {
        executorService.execute(() -> {
            int rows = contactDao.delete(contact);
            mainHandler.post(() -> callback.onComplete(rows));
        });
    }
}
