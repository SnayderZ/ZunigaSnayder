package com.example.addressbook.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.addressbook.R;
import com.example.addressbook.data.ContactEntity;
import com.example.addressbook.data.ContactRepository;
import com.example.addressbook.viewmodel.ContactDetailViewModel;
import com.example.addressbook.viewmodel.ContactDetailViewModelFactory;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;

public class ContactDetailFragment extends Fragment {

    public interface Listener {
        void onEditContactRequested(long contactId);
        void onContactDeleted();
    }

    private static final String ARG_CONTACT_ID = "contact_id";

    private Listener listener;
    private ContactRepository repository;
    private long contactId;
    private ContactEntity currentContact;

    private TextView nameTextView;
    private TextView phoneTextView;
    private TextView emailTextView;
    private TextView streetTextView;
    private TextView cityTextView;
    private TextView stateTextView;
    private TextView zipTextView;

    public static ContactDetailFragment newInstance(long contactId) {
        ContactDetailFragment fragment = new ContactDetailFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_CONTACT_ID, contactId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        listener = (Listener) context;
        repository = ContactRepository.getInstance(context);
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contact_detail, container, false);

        contactId = requireArguments().getLong(ARG_CONTACT_ID);
        nameTextView = view.findViewById(R.id.nameTextView);
        phoneTextView = view.findViewById(R.id.phoneTextView);
        emailTextView = view.findViewById(R.id.emailTextView);
        streetTextView = view.findViewById(R.id.streetTextView);
        cityTextView = view.findViewById(R.id.cityTextView);
        stateTextView = view.findViewById(R.id.stateTextView);
        zipTextView = view.findViewById(R.id.zipTextView);

        ContactDetailViewModelFactory factory =
                new ContactDetailViewModelFactory(repository, contactId);
        ContactDetailViewModel viewModel =
                new ViewModelProvider(this, factory).get(ContactDetailViewModel.class);
        viewModel.getContact().observe(getViewLifecycleOwner(), contact -> {
            currentContact = contact;
            if (contact != null) {
                bindContact(contact);
            }
        });

        return view;
    }

    public long getContactId() {
        return contactId;
    }

    private void bindContact(ContactEntity contact) {
        nameTextView.setText(contact.getName());
        phoneTextView.setText(valueOrPlaceholder(contact.getPhone()));
        emailTextView.setText(valueOrPlaceholder(contact.getEmail()));
        streetTextView.setText(valueOrPlaceholder(contact.getStreet()));
        cityTextView.setText(valueOrPlaceholder(contact.getCity()));
        stateTextView.setText(valueOrPlaceholder(contact.getState()));
        zipTextView.setText(valueOrPlaceholder(contact.getZip()));
    }

    public void showDeleteConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_title)
                .setMessage(R.string.confirm_message)
                .setNegativeButton(R.string.button_cancel, null)
                .setPositiveButton(R.string.button_delete, (dialog, which) -> {
                    if (currentContact == null) {
                        return;
                    }
                    repository.delete(currentContact, rows -> {
                        if (!isAdded()) {
                            return;
                        }
                        if (rows > 0) {
                            showDeleteSnackbarWithUndo(currentContact);
                        } else {
                            Snackbar.make(requireView(), R.string.contact_not_deleted,
                                    Snackbar.LENGTH_LONG).show();
                        }
                    });
                })
                .show();
    }

    private void showDeleteSnackbarWithUndo(ContactEntity deletedContact) {
        final boolean[] wasRestored = {false};

        Snackbar snackbar = Snackbar.make(
                requireActivity().findViewById(android.R.id.content),
                R.string.contact_deleted_undo,
                Snackbar.LENGTH_LONG
        );

        snackbar.setAction(R.string.undo, v -> {
            wasRestored[0] = true;
            repository.insert(deletedContact, newId -> {
                if (!isAdded()) {
                    return;
                }
                if (newId > 0) {
                    deletedContact.setId(newId);
                    currentContact = deletedContact;
                    bindContact(deletedContact);
                } else {
                    Snackbar.make(requireView(), R.string.contact_not_added,
                            Snackbar.LENGTH_LONG).show();
                }
            });
        });

        snackbar.addCallback(new BaseTransientBottomBar.BaseCallback<Snackbar>() {
            @Override
            public void onDismissed(Snackbar transientBottomBar, int event) {
                if (!wasRestored[0] && listener != null) {
                    listener.onContactDeleted();
                }
            }
        });

        snackbar.show();
    }

    private String valueOrPlaceholder(String value) {
        if (value == null || value.trim().isEmpty()) {
            return getString(R.string.not_provided);
        }
        return value;
    }
}
