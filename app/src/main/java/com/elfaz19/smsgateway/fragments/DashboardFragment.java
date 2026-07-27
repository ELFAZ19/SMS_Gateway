package com.elfaz19.smsgateway.fragments;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.elfaz19.smsgateway.R;
import com.elfaz19.smsgateway.database.entities.StatsEntity;
import com.elfaz19.smsgateway.databinding.FragmentDashboardBinding;
import com.elfaz19.smsgateway.repository.GatewayRepository;
import com.elfaz19.smsgateway.repository.WhitelistRepository;
import com.elfaz19.smsgateway.services.SmsGatewayForegroundService;
import com.elfaz19.smsgateway.storage.PreferencesManager;
import com.elfaz19.smsgateway.utils.DateTimeUtils;
import com.google.android.material.snackbar.Snackbar;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private GatewayRepository gatewayRepository;
    private WhitelistRepository whitelistRepository;
    private PreferencesManager prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        gatewayRepository = new GatewayRepository(requireContext());
        whitelistRepository = new WhitelistRepository(requireContext());
        prefs = PreferencesManager.getInstance(requireContext());

        setupListeners();
        observeData();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateServiceStateUI();
    }

    private void setupListeners() {
        binding.btnToggleGateway.setOnClickListener(v -> {
            boolean isRunning = prefs.isGatewayRunning();
            if (isRunning) {
                SmsGatewayForegroundService.stopGateway(requireContext());
                Snackbar.make(binding.getRoot(), "Gateway service stopped", Snackbar.LENGTH_SHORT).show();
            } else {
                SmsGatewayForegroundService.startGateway(requireContext());
                Snackbar.make(binding.getRoot(), "Gateway service started", Snackbar.LENGTH_SHORT).show();
            }
            updateServiceStateUI();
        });

        binding.btnTestServer.setOnClickListener(v -> {
            Snackbar.make(binding.getRoot(), "Testing server connection...", Snackbar.LENGTH_SHORT).show();
            gatewayRepository.testServerConnection((success, message) -> {
                if (isAdded()) {
                    Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
                }
            });
        });

        binding.btnViewLogs.setOnClickListener(v -> {
            LogsDialogFragment.newInstance().show(getChildFragmentManager(), "LogsDialog");
        });
    }

    private void observeData() {
        gatewayRepository.getStatsLive().observe(getViewLifecycleOwner(), this::updateStatsUI);
        whitelistRepository.getCountLive().observe(getViewLifecycleOwner(), count -> {
            if (binding != null) {
                binding.tvInfoWhitelistCount.setText((count != null ? count : 0) + " numbers");
            }
        });
    }

    private void updateServiceStateUI() {
        if (binding == null) return;
        boolean isRunning = prefs.isGatewayRunning();

        if (isRunning) {
            binding.layoutStatusBg.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.status_green_bg));
            binding.imgStatusIcon.setImageResource(R.drawable.ic_play);
            binding.imgStatusIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.status_green_icon)));
            binding.tvStatusTitle.setText(R.string.status_gateway_running);
            binding.tvStatusTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_green_text));
            binding.tvStatusSubtitle.setText("Monitoring whitelist and relaying messages");
            binding.tvStatusSubtitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_green_text));

            binding.btnToggleGateway.setText(R.string.btn_stop_gateway);
            binding.btnToggleGateway.setIconResource(R.drawable.ic_stop);
            binding.btnToggleGateway.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.status_red_icon)));

            startPulseAnimation();
        } else {
            binding.imgStatusIcon.animate().cancel();
            binding.imgStatusIcon.setScaleX(1.0f);
            binding.imgStatusIcon.setScaleY(1.0f);

            binding.layoutStatusBg.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.status_red_bg));
            binding.imgStatusIcon.setImageResource(R.drawable.ic_stop);
            binding.imgStatusIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.status_red_icon)));
            binding.tvStatusTitle.setText(R.string.status_gateway_stopped);
            binding.tvStatusTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_red_text));
            binding.tvStatusSubtitle.setText("Tap Start Gateway to begin forwarding SMS");
            binding.tvStatusSubtitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_red_text));

            binding.btnToggleGateway.setText(R.string.btn_start_gateway);
            binding.btnToggleGateway.setIconResource(R.drawable.ic_play);
            binding.btnToggleGateway.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.md_theme_light_primary)));
        }

        binding.tvInfoServerUrl.setText(prefs.getServerUrl());
    }

    private void startPulseAnimation() {
        if (binding == null) return;
        binding.imgStatusIcon.animate()
                .scaleX(1.2f)
                .scaleY(1.2f)
                .setDuration(700)
                .withEndAction(() -> {
                    if (binding != null && prefs.isGatewayRunning()) {
                        binding.imgStatusIcon.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(700)
                                .withEndAction(this::startPulseAnimation)
                                .start();
                    }
                })
                .start();
    }

    private void updateStatsUI(StatsEntity stats) {
        if (binding == null || stats == null) return;
        binding.tvStatTotalReceived.setText(String.valueOf(stats.getTotalReceived()));
        binding.tvStatTotalForwarded.setText(String.valueOf(stats.getTotalForwarded()));
        binding.tvStatRepliesSent.setText(String.valueOf(stats.getRepliesSent()));
        binding.tvStatFailedReplies.setText(String.valueOf(stats.getFailedReplies()));

        long total = stats.getTotalReceived();
        long failed = stats.getFailedReplies();
        if (total > 0) {
            double rate = Math.max(0, ((double) (total - failed) / total) * 100.0);
            binding.tvSuccessRateBadge.setText(String.format(java.util.Locale.US, "%.1f%% Success", rate));
        } else {
            binding.tvSuccessRateBadge.setText("100% Success");
        }

        binding.tvInfoLastIncoming.setText(stats.getLastIncomingTimestamp() > 0 ?
                DateTimeUtils.formatDisplay(stats.getLastIncomingTimestamp()) : "Never");
        binding.tvInfoAvgResponseTime.setText(stats.getAverageResponseTimeMs() + " ms");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
