package com.elfaz19.smsgateway.fragments;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.elfaz19.smsgateway.adapters.LogAdapter;
import com.elfaz19.smsgateway.databinding.DialogLogsBinding;
import com.elfaz19.smsgateway.repository.LogRepository;
import com.google.android.material.snackbar.Snackbar;

public class LogsDialogFragment extends DialogFragment {

    private DialogLogsBinding binding;
    private LogRepository logRepository;
    private LogAdapter adapter;

    public static LogsDialogFragment newInstance() {
        return new LogsDialogFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, com.google.android.material.R.style.ThemeOverlay_Material3_Dialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogLogsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        logRepository = new LogRepository(requireContext());
        adapter = new LogAdapter();
        adapter.setOnLogClickListener(log -> {
            LogDetailDialogFragment.newInstance(log).show(getChildFragmentManager(), "LogDetailDialog");
        });

        binding.rvLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLogs.setAdapter(adapter);

        binding.btnCloseLogs.setOnClickListener(v -> dismiss());

        binding.btnDialogExport.setOnClickListener(v -> {
            logRepository.exportLogsAsString(exportContent -> {
                if (isAdded()) {
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "SMS Gateway Logs");
                    shareIntent.putExtra(Intent.EXTRA_TEXT, exportContent);
                    startActivity(Intent.createChooser(shareIntent, "Export Logs via"));
                }
            });
        });

        logRepository.getAllLive().observe(getViewLifecycleOwner(), list -> {
            if (binding != null && list != null) {
                adapter.setLogs(list);
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
