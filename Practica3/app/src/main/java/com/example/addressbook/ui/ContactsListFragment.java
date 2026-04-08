package com.example.addressbook.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.addressbook.R;
import com.example.addressbook.data.ContactEntity;
import com.example.addressbook.viewmodel.ContactsViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ContactsListFragment extends Fragment {

    public interface Listener {
        void onContactSelected(long contactId);
        void onAddContactRequested();
    }

    private Listener listener;
    private ContactsAdapter adapter;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        listener = (Listener) context;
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
        View view = inflater.inflate(R.layout.fragment_contacts_list, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.contactsRecyclerView);
        FloatingActionButton addFab = view.findViewById(R.id.addContactFab);

        adapter = new ContactsAdapter(contact -> listener.onContactSelected(contact.getId()));
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
        recyclerView.addItemDecoration(
                new DividerItemDecoration(requireContext(), RecyclerView.VERTICAL));

        addFab.setOnClickListener(v -> listener.onAddContactRequested());

        ContactsViewModel viewModel = new ViewModelProvider(this).get(ContactsViewModel.class);
        viewModel.getContacts().observe(getViewLifecycleOwner(), adapter::submitList);

        return view;
    }
}
