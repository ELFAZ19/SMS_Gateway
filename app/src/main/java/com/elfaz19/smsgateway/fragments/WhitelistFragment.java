package com.elfaz19.smsgateway.fragments;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.elfaz19.smsgateway.adapters.WhitelistAdapter;
import com.elfaz19.smsgateway.database.entities.WhitelistEntity;
import com.elfaz19.smsgateway.databinding.DialogAddWhitelistBinding;
import com.elfaz19.smsgateway.databinding.FragmentWhitelistBinding;
import com.elfaz19.smsgateway.repository.WhitelistRepository;
import com.elfaz19.smsgateway.storage.PreferencesManager;
import com.elfaz19.smsgateway.utils.PhoneNumberUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

public class WhitelistFragment extends Fragment implements WhitelistAdapter.OnItemActionListener {

    private FragmentWhitelistBinding binding;
    private WhitelistRepository repository;
    private WhitelistAdapter adapter;
    private ActivityResultLauncher<Intent> contactPickerLauncher;
    private DialogAddWhitelistBinding currentDialogBinding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        contactPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri contactUri = result.getData().getData();
                        if (contactUri != null) {
                            extractContact(contactUri);
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWhitelistBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new WhitelistRepository(requireContext());
        setupRecyclerView();
        setupSearch();
        setupListeners();
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new WhitelistAdapter(this);
        binding.rvWhitelist.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvWhitelist.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.getFilter().filter(s);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupListeners() {
        PreferencesManager prefs = PreferencesManager.getInstance(requireContext());
        binding.switchAllowAll.setChecked(prefs.isAllowAllNumbers());
        binding.switchAllowAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.setAllowAllNumbers(isChecked);
            if (isChecked) {
                Snackbar.make(binding.getRoot(), "Open Gateway active: SMS from all numbers will be forwarded", Snackbar.LENGTH_LONG).show();
            } else {
                Snackbar.make(binding.getRoot(), "Whitelist Enforcement active: Only trusted numbers allowed", Snackbar.LENGTH_SHORT).show();
            }
        });

        binding.fabAdd.setOnClickListener(v -> showAddEditDialog(null, null, null));
        binding.fabImportContact.setOnClickListener(v -> launchContactPicker());
    }

    private void launchContactPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
            contactPickerLauncher.launch(intent);
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "Unable to open phone contacts picker", Snackbar.LENGTH_SHORT).show();
        }
    }

    private void extractContact(Uri contactUri) {
        try (Cursor cursor = requireContext().getContentResolver().query(
                contactUri,
                new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                int phoneIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);

                String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
                String phone = phoneIdx != -1 ? cursor.getString(phoneIdx) : "";

                if (currentDialogBinding != null) {
                    currentDialogBinding.etContactName.setText(name);
                    currentDialogBinding.etPhoneNumber.setText(phone);
                } else {
                    showAddEditDialog(null, name, phone);
                }
            }
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "Failed to read contact details", Snackbar.LENGTH_SHORT).show();
        }
    }

    private void observeData() {
        repository.getAllLive().observe(getViewLifecycleOwner(), list -> {
            if (binding == null) return;
            adapter.setList(list);

            if (list == null || list.isEmpty()) {
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
                binding.rvWhitelist.setVisibility(View.GONE);
            } else {
                binding.layoutEmptyState.setVisibility(View.GONE);
                binding.rvWhitelist.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showAddEditDialog(@Nullable WhitelistEntity entityToEdit, @Nullable String initialName, @Nullable String initialPhone) {
        currentDialogBinding = DialogAddWhitelistBinding.inflate(getLayoutInflater());

        if (entityToEdit != null) {
            currentDialogBinding.tvDialogTitle.setText("Edit Phone Number");
            currentDialogBinding.etContactName.setText(entityToEdit.getName());
            currentDialogBinding.etPhoneNumber.setText(entityToEdit.getPhone());
            currentDialogBinding.switchDialogEnabled.setChecked(entityToEdit.isEnabled());
        } else {
            currentDialogBinding.tvDialogTitle.setText("Add Phone Number");
            if (initialName != null) currentDialogBinding.etContactName.setText(initialName);
            if (initialPhone != null) currentDialogBinding.etPhoneNumber.setText(initialPhone);
        }

        currentDialogBinding.btnPickContact.setOnClickListener(v -> launchContactPicker());

        Dialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(currentDialogBinding.getRoot())
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.setOnDismissListener(d -> currentDialogBinding = null);
        dialog.show();

        ((androidx.appcompat.app.AlertDialog) dialog).getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = currentDialogBinding.etContactName.getText() != null ? currentDialogBinding.etContactName.getText().toString().trim() : "";
            String phone = currentDialogBinding.etPhoneNumber.getText() != null ? currentDialogBinding.etPhoneNumber.getText().toString().trim() : "";
            boolean enabled = currentDialogBinding.switchDialogEnabled.isChecked();

            if (!PhoneNumberUtils.isValidPhoneNumber(phone)) {
                currentDialogBinding.etPhoneNumber.setError("Invalid phone number");
                return;
            }

            if (entityToEdit != null) {
                entityToEdit.setName(name);
                entityToEdit.setPhone(PhoneNumberUtils.normalizePhoneNumber(phone));
                entityToEdit.setEnabled(enabled);
                repository.update(entityToEdit, () -> {
                    Snackbar.make(binding.getRoot(), "Contact updated", Snackbar.LENGTH_SHORT).show();
                });
            } else {
                repository.insert(name, phone, enabled, () -> {
                    Snackbar.make(binding.getRoot(), "Contact added to whitelist", Snackbar.LENGTH_SHORT).show();
                });
            }

            dialog.dismiss();
        });
    }

    @Override
    public void onToggleEnabled(WhitelistEntity entity, boolean enabled) {
        entity.setEnabled(enabled);
        repository.update(entity, null);
    }

    @Override
    public void onEdit(WhitelistEntity entity) {
        showAddEditDialog(entity, null, null);
    }

    @Override
    public void onDelete(WhitelistEntity entity) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Whitelist Number?")
                .setMessage("Are you sure you want to remove " + entity.getPhone() + " from the trusted whitelist?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    repository.delete(entity, () -> {
                        Snackbar.make(binding.getRoot(), "Contact removed", Snackbar.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
