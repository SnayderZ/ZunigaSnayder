package com.example.addressbook.ui;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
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
    private TextInputLayout phoneInputLayout;
    private TextInputLayout emailInputLayout;
    private TextInputLayout streetInputLayout;
    private TextInputLayout cityInputLayout;
    private TextInputLayout stateInputLayout;
    private TextInputLayout zipInputLayout;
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
        phoneInputLayout = view.findViewById(R.id.phoneInputLayout);
        emailInputLayout = view.findViewById(R.id.emailInputLayout);
        streetInputLayout = view.findViewById(R.id.streetInputLayout);
        cityInputLayout = view.findViewById(R.id.cityInputLayout);
        stateInputLayout = view.findViewById(R.id.stateInputLayout);
        zipInputLayout = view.findViewById(R.id.zipInputLayout);
        nameEditText = view.findViewById(R.id.nameEditText);
        phoneEditText = view.findViewById(R.id.phoneEditText);
        emailEditText = view.findViewById(R.id.emailEditText);
        streetEditText = view.findViewById(R.id.streetEditText);
        cityEditText = view.findViewById(R.id.cityEditText);
        stateEditText = view.findViewById(R.id.stateEditText);
        zipEditText = view.findViewById(R.id.zipEditText);
        saveFab = view.findViewById(R.id.saveContactFab);

        nameEditText.addTextChangedListener(new SimpleTextWatcher(nameInputLayout));
        phoneEditText.addTextChangedListener(new SimpleTextWatcher(phoneInputLayout));
        emailEditText.addTextChangedListener(new SimpleTextWatcher(emailInputLayout));
        streetEditText.addTextChangedListener(new SimpleTextWatcher(streetInputLayout));
        cityEditText.addTextChangedListener(new SimpleTextWatcher(cityInputLayout));
        stateEditText.addTextChangedListener(new SimpleTextWatcher(stateInputLayout));
        zipEditText.addTextChangedListener(new SimpleTextWatcher(zipInputLayout));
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
        String email = valueOf(emailEditText).trim();
        String phoneRaw = valueOf(phoneEditText).trim();
        String phone = phoneRaw.replaceAll("[\\s-]", "");

        String zip = valueOf(zipEditText).trim();
        boolean isValid = true;

        clearFormErrors();

        if (name.isEmpty()) {
            nameInputLayout.setError(getString(R.string.error_name_required));
            isValid = false;
        }
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.setError(getString(R.string.error_email_invalid));
            isValid = false;
        }
        if (phone.isEmpty()) {
            phoneInputLayout.setError(getString(R.string.error_phone_required));
            isValid = false;
        } else if (!phone.matches("\\d{10}")) {
            phoneInputLayout.setError(getString(R.string.error_phone_invalid));
            isValid = false;
        }

        if (zip.isEmpty()) {
            zipInputLayout.setError(getString(R.string.error_zip_required));
            isValid = false;
        } else if (!zip.matches("\\d{5}")) {
            zipInputLayout.setError(getString(R.string.error_zip_invalid));
            isValid = false;
        }

        updateSaveButtonState();
        if (!isValid) {
            return;
        }

        ContactEntity contact = new ContactEntity(
                name,
                email,
                phone,
                valueOf(streetEditText).trim(),
                valueOf(cityEditText).trim(),
                valueOf(stateEditText).trim(),
                zip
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
        boolean enabled = !valueOf(nameEditText).trim().isEmpty()
                && !valueOf(phoneEditText).trim().isEmpty()
                && !valueOf(zipEditText).trim().isEmpty();
        saveFab.setEnabled(enabled);
        saveFab.setAlpha(enabled ? 1f : 0.5f);
    }

    private void clearFormErrors() {
        nameInputLayout.setError(null);
        emailInputLayout.setError(null);
        phoneInputLayout.setError(null);
        streetInputLayout.setError(null);
        cityInputLayout.setError(null);
        stateInputLayout.setError(null);
        zipInputLayout.setError(null);
    }

    private String valueOf(TextInputEditText editText) {
        Editable editable = editText.getText();
        return editable == null ? "" : editable.toString();
    }

    private final class SimpleTextWatcher implements TextWatcher {
        private final TextInputLayout targetLayout;

        private SimpleTextWatcher(TextInputLayout targetLayout) {
            this.targetLayout = targetLayout;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            if (targetLayout.getError() != null) {
                targetLayout.setError(null);
            }
            updateSaveButtonState();
        }
    }
}
