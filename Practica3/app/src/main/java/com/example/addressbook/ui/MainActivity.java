package com.example.addressbook.ui;

import android.os.Bundle;

import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;

import com.example.addressbook.R;

public class MainActivity extends AppCompatActivity implements
        ContactsListFragment.Listener,
        ContactDetailFragment.Listener,
        AddEditContactFragment.Listener {

    private boolean isTwoPane;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        isTwoPane = findViewById(R.id.detailContainer) != null;
        setupToolbarMenu();
        getSupportFragmentManager().addOnBackStackChangedListener(this::invalidateOptionsMenu);

        if (savedInstanceState == null) {
            replaceFragment(R.id.listContainer, new ContactsListFragment(), false);
            if (isTwoPane) {
                replaceFragment(R.id.detailContainer, new EmptyStateFragment(), false);
            }
        }

        invalidateOptionsMenu();
    }

    @Override
    public void onContactSelected(long contactId) {
        showContactDetails(contactId);
        invalidateOptionsMenu();
    }

    @Override
    public void onAddContactRequested() {
        showAddEditFragment(-1L);
        invalidateOptionsMenu();
    }

    @Override
    public void onEditContactRequested(long contactId) {
        showAddEditFragment(contactId);
        invalidateOptionsMenu();
    }

    @Override
    public void onContactDeleted() {
        if (isTwoPane) {
            replaceFragment(R.id.detailContainer, new EmptyStateFragment(), false);
        } else {
            getSupportFragmentManager().popBackStack();
        }
        invalidateOptionsMenu();
    }

    @Override
    public void onAddEditCompleted(long contactId, boolean wasEdit) {
        if (wasEdit) {
            if (!isTwoPane) {
                getSupportFragmentManager().popBackStack();
            }
            showContactDetails(contactId);
            invalidateOptionsMenu();
            return;
        }

        if (isTwoPane) {
            replaceFragment(R.id.detailContainer, new EmptyStateFragment(), false);
        } else {
            getSupportFragmentManager().popBackStack(
                    null,
                    FragmentManager.POP_BACK_STACK_INCLUSIVE
            );
        }
        invalidateOptionsMenu();
    }

    private void showContactDetails(long contactId) {
        Fragment fragment = ContactDetailFragment.newInstance(contactId);
        replaceFragment(getDetailHostId(), fragment, !isTwoPane);
    }

    private void showAddEditFragment(long contactId) {
        Fragment fragment = contactId > 0
                ? AddEditContactFragment.newInstance(contactId)
                : AddEditContactFragment.newInstance();
        replaceFragment(getDetailHostId(), fragment, !isTwoPane);
    }

    @IdRes
    private int getDetailHostId() {
        return isTwoPane ? R.id.detailContainer : R.id.listContainer;
    }

    private void replaceFragment(@IdRes int containerId, Fragment fragment, boolean addToBackStack) {
        if (addToBackStack) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(containerId, fragment)
                    .addToBackStack(null)
                    .commit();
        } else {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(containerId, fragment)
                    .commit();
        }
    }

    private void setupToolbarMenu() {
        MenuHost menuHost = this;
        menuHost.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@androidx.annotation.NonNull android.view.Menu menu,
                    @androidx.annotation.NonNull android.view.MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.contact_detail_menu, menu);
            }

            @Override
            public void onPrepareMenu(@androidx.annotation.NonNull android.view.Menu menu) {
                boolean showActions = getActiveDetailFragment() != null;
                menu.findItem(R.id.action_edit).setVisible(showActions);
                menu.findItem(R.id.action_delete).setVisible(showActions);
            }

            @Override
            public boolean onMenuItemSelected(@androidx.annotation.NonNull android.view.MenuItem item) {
                ContactDetailFragment detailFragment = getActiveDetailFragment();
                if (detailFragment == null) {
                    return false;
                }

                int itemId = item.getItemId();
                if (itemId == R.id.action_edit) {
                    onEditContactRequested(detailFragment.getContactId());
                    return true;
                }
                if (itemId == R.id.action_delete) {
                    detailFragment.showDeleteConfirmation();
                    return true;
                }
                return false;
            }
        }, this, Lifecycle.State.RESUMED);
    }

    private ContactDetailFragment getActiveDetailFragment() {
        Fragment fragment = getSupportFragmentManager().findFragmentById(getDetailHostId());
        if (fragment instanceof ContactDetailFragment && fragment.isVisible()) {
            return (ContactDetailFragment) fragment;
        }
        return null;
    }
}
