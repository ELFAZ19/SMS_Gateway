package com.elfaz19.smsgateway.fragments;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.elfaz19.smsgateway.databinding.FragmentSettingsBinding;
import com.elfaz19.smsgateway.repository.LogRepository;
import com.elfaz19.smsgateway.repository.SettingsRepository;
import com.elfaz19.smsgateway.storage.PreferencesManager;
import com.elfaz19.smsgateway.utils.BatteryOptimizationUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SettingsRepository settingsRepository;
    private LogRepository logRepository;
    private PreferencesManager prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        settingsRepository = new SettingsRepository(requireContext());
        logRepository = new LogRepository(requireContext());
        prefs = settingsRepository.getPrefs();

        loadCurrentSettings();
        setupListeners();
    }

    private void loadCurrentSettings() {
        binding.etServerUrl.setText(prefs.getServerUrl());
        binding.etApiToken.setText(prefs.getApiToken());
        binding.etTimeout.setText(String.valueOf(prefs.getTimeoutSec()));
        binding.etRetry.setText(String.valueOf(prefs.getRetryCount()));
        binding.switchAutoStart.setChecked(prefs.isAutoStartEnabled());
        binding.switchBootStart.setChecked(prefs.isBootStartEnabled());

        binding.switchFallbackReply.setChecked(prefs.isOfflineReplyEnabled());
        binding.etFallbackText.setText(prefs.getOfflineFallbackReply());
    }

    private void setupListeners() {
        binding.btnSaveSettings.setOnClickListener(v -> saveSettings());

        binding.btnFixBattery.setOnClickListener(v -> {
            BatteryOptimizationUtils.requestIgnoreBatteryOptimizations(requireContext());
        });

        binding.btnExportLogs.setOnClickListener(v -> {
            logRepository.exportLogsAsString(exportContent -> {
                if (isAdded()) {
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Exported Log Summary")
                            .setMessage(exportContent.length() > 2000 ? exportContent.substring(0, 2000) + "...\n\n(Truncated for preview)" : exportContent)
                            .setPositiveButton("Close", null)
                            .show();
                }
            });
        });

        binding.btnClearLogs.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Clear Log History?")
                    .setMessage("Are you sure you want to delete all saved logs?")
                    .setPositiveButton("Clear", (dialog, which) -> {
                        logRepository.clearLogs(() -> {
                            Snackbar.make(binding.getRoot(), "Logs cleared successfully", Snackbar.LENGTH_SHORT).show();
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        binding.btnAboutApp.setOnClickListener(v -> {
            AboutDialogFragment.newInstance().show(getChildFragmentManager(), "AboutDialog");
        });

        binding.btnResetApp.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Reset Application?")
                    .setMessage("This will erase all settings, whitelist contacts, and log history back to factory default.")
                    .setPositiveButton("Reset All", (dialog, which) -> {
                        settingsRepository.resetApplication(() -> {
                            loadCurrentSettings();
                            Snackbar.make(binding.getRoot(), "Application reset to default state", Snackbar.LENGTH_LONG).show();
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void saveSettings() {
        String url = binding.etServerUrl.getText() != null ? binding.etServerUrl.getText().toString().trim() : "";
        String token = binding.etApiToken.getText() != null ? binding.etApiToken.getText().toString().trim() : "";
        String timeoutStr = binding.etTimeout.getText() != null ? binding.etTimeout.getText().toString().trim() : "15";
        String retryStr = binding.etRetry.getText() != null ? binding.etRetry.getText().toString().trim() : "3";

        if (url.isEmpty() || (!url.startsWith("http://") && !url.startsWith("https://"))) {
            binding.etServerUrl.setError("Enter a valid URL starting with http:// or https://");
            return;
        }

        int timeout = 15;
        try {
            timeout = Integer.parseInt(timeoutStr);
        } catch (Exception ignored) {}

        int retry = 3;
        try {
            retry = Integer.parseInt(retryStr);
        } catch (Exception ignored) {}

        prefs.setServerUrl(url);
        prefs.setApiToken(token);
        prefs.setTimeoutSec(timeout);
        prefs.setRetryCount(retry);
        prefs.setAutoStartEnabled(binding.switchAutoStart.isChecked());
        prefs.setBootStartEnabled(binding.switchBootStart.isChecked());

        prefs.setOfflineReplyEnabled(binding.switchFallbackReply.isChecked());
        if (binding.etFallbackText.getText() != null) {
            prefs.setOfflineFallbackReply(binding.etFallbackText.getText().toString().trim());
        }

        Snackbar.make(binding.getRoot(), "Settings saved successfully", Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
