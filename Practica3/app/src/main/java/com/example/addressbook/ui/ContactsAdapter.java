package com.example.addressbook.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.addressbook.R;
import com.example.addressbook.data.ContactEntity;

public class ContactsAdapter extends ListAdapter<ContactEntity, ContactsAdapter.ContactViewHolder> {

    public interface OnContactClickListener {
        void onContactClick(ContactEntity contact);
    }

    private final OnContactClickListener listener;

    public ContactsAdapter(OnContactClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameTextView;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.contactNameTextView);
        }

        void bind(ContactEntity contact, OnContactClickListener listener) {
            nameTextView.setText(contact.getName());
            itemView.setOnClickListener(v -> listener.onContactClick(contact));
        }
    }

    private static final DiffUtil.ItemCallback<ContactEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<ContactEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull ContactEntity oldItem,
                        @NonNull ContactEntity newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull ContactEntity oldItem,
                        @NonNull ContactEntity newItem) {
                    return oldItem.getName().equals(newItem.getName())
                            && safeEquals(oldItem.getPhone(), newItem.getPhone())
                            && safeEquals(oldItem.getEmail(), newItem.getEmail())
                            && safeEquals(oldItem.getStreet(), newItem.getStreet())
                            && safeEquals(oldItem.getCity(), newItem.getCity())
                            && safeEquals(oldItem.getState(), newItem.getState())
                            && safeEquals(oldItem.getZip(), newItem.getZip());
                }
            };

    private static boolean safeEquals(String first, String second) {
        if (first == null) {
            return second == null;
        }

        return first.equals(second);
    }
}
