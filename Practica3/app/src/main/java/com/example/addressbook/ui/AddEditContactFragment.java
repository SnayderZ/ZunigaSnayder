package com.example.addressbook.ui;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.addressbook.R;
import com.example.addressbook.data.ContactEntity;
import com.example.addressbook.data.ContactRepository;
import com.example.addressbook.viewmodel.ContactDetailViewModel;
import com.example.addressbook.viewmodel.ContactDetailViewModelFactory;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddEditContactFragment extends Fragment {

    public interface Listener {
        void onAddEditCompleted(long contactId, boolean wasEdit);
    }

    private static final String ARG_CONTACT_ID = "contact_id";

    private Listener listener;
    private ContactRepository repository;
    private long contactId = -1L;
    private boolean isEditMode;
    private ContactEntity loadedContact;

    private TextInputLayout nameInputLayout;
    private TextInputEditText nameEditText;
    private TextInputEditText phoneEditText;
    private TextInputEditText emailEditText;
    private TextInputEditText streetEditText;
    private TextInputEditText cityEditText;
    private TextInputEditText stateEditText;
    private TextInputEditText zipEditText;
    private FloatingActionButton saveFab;

    public static AddEditContactFragment newInstance() {
        return new AddEditContactFragment();
    }

    public static AddEditContactFragment newInstance(long contactId) {
        AddEditContactFragment fragment = new AddEditContactFragment();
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
        View view = inflater.inflate(R.layout.fragment_add_edit_contact, container, false);

        if (getArguments() != null) {
            contactId = getArguments().getLong(ARG_CONTACT_ID, -1L);
        }
        isEditMode = contactId > 0;

        nameInputLayout = view.findViewById(R.id.nameInputLayout);
        nameEditText = view.findViewById(R.id.nameEditText);
        phoneEditText = view.findViewById(R.id.phoneEditText);
        emailEditText = view.findViewById(R.id.emailEditText);
        streetEditText = view.findViewById(R.id.streetEditText);
        cityEditText = view.findViewById(R.id.cityEditText);
        stateEditText = view.findViewById(R.id.stateEditText);
        zipEditText = view.findViewById(R.id.zipEditText);
        saveFab = view.findViewById(R.id.saveContactFab);

        nameEditText.addTextChangedListener(new SimpleTextWatcher());
        saveFab.setOnClickListener(v -> saveContact());
        updateSaveButtonState();

        if (isEditMode) {
            ContactDetailViewModelFactory factory =
                    new ContactDetailViewModelFactory(repository, contactId);
            ContactDetailViewModel viewModel =
                    new ViewModelProvider(this, factory).get(ContactDetailViewModel.class);
            viewModel.getContact().observe(getViewLifecycleOwner(), contact -> {
                if (contact != null) {
                    loadedContact = contact;
                    populateForm(contact);
                }
            });
        }

        return view;
    }

    private void populateForm(ContactEntity contact) {
        nameEditText.setText(contact.getName());
        phoneEditText.setText(contact.getPhone());
        emailEditText.setText(contact.getEmail());
        streetEditText.setText(contact.getStreet());
        cityEditText.setText(contact.getCity());
        stateEditText.setText(contact.getState());
        zipEditText.setText(contact.getZip());
        updateSaveButtonState();
    }

    private void saveContact() {
        String name = valueOf(nameEditText).trim();
        if (name.isEmpty()) {
            nameInputLayout.setError(getString(R.string.error_name_required));
            updateSaveButtonState();
            return;
        }

        nameInputLayout.setError(null);

        ContactEntity contact = new ContactEntity(
                name,
                valueOf(emailEditText),
                valueOf(phoneEditText),
                valueOf(streetEditText),
                valueOf(cityEditText),
                valueOf(stateEditText),
                valueOf(zipEditText)
        );

        if (isEditMode) {
            long existingId = loadedContact != null ? loadedContact.getId() : contactId;
            contact.setId(existingId);
            repository.update(contact, rows -> {
                if (!isAdded()) {
                    return;
                }
                if (rows > 0) {
                    Snackbar.make(requireView(), R.string.contact_updated,
                            Snackbar.LENGTH_LONG).show();
                    listener.onAddEditCompleted(existingId, true);
                } else {
                    Snackbar.make(requireView(), R.string.contact_not_updated,
                            Snackbar.LENGTH_LONG).show();
                }
            });
        } else {
            repository.insert(contact, newId -> {
                if (!isAdded()) {
                    return;
                }
                if (newId > 0) {
                    Snackbar.make(requireView(), R.string.contact_added,
                            Snackbar.LENGTH_LONG).show();
                    listener.onAddEditCompleted(newId, false);
                } else {
                    Snackbar.make(requireView(), R.string.contact_not_added,
                            Snackbar.LENGTH_LONG).show();
                }
            });
        }
    }

    private void updateSaveButtonState() {
        boolean enabled = !valueOf(nameEditText).trim().isEmpty();
        saveFab.setEnabled(enabled);
        saveFab.setAlpha(enabled ? 1f : 0.5f);
    }

    private String valueOf(TextInputEditText editText) {
        Editable editable = editText.getText();
        return editable == null ? "" : editable.toString();
    }

    private final class SimpleTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            if (nameInputLayout.getError() != null && s != null && s.length() > 0) {
                nameInputLayout.setError(null);
            }
            updateSaveButtonState();
        }
    }
}
