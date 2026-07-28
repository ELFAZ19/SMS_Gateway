package com.elfaz19.smsgateway.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.elfaz19.smsgateway.databinding.FragmentSandboxBinding;
import com.elfaz19.smsgateway.models.IncomingSmsRequest;
import com.elfaz19.smsgateway.models.IncomingSmsResponse;
import com.elfaz19.smsgateway.network.ApiClient;
import com.elfaz19.smsgateway.network.ApiService;
import com.elfaz19.smsgateway.repository.GatewayRepository;
import com.elfaz19.smsgateway.storage.PreferencesManager;
import com.elfaz19.smsgateway.utils.AppExecutors;
import com.elfaz19.smsgateway.utils.DateTimeUtils;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONObject;

import retrofit2.Response;

public class SandboxFragment extends Fragment {

    private FragmentSandboxBinding binding;
    private GatewayRepository gatewayRepository;
    private PreferencesManager prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSandboxBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        gatewayRepository = new GatewayRepository(requireContext());
        prefs = PreferencesManager.getInstance(requireContext());

        // Allow touch scrolling inside diagnostic console without parent NestedScrollView intercepting
        if (binding.svSimConsole != null) {
            binding.svSimConsole.setNestedScrollingEnabled(true);
            binding.svSimConsole.setOnTouchListener((v, event) -> {
                if (v != null && v.getParent() != null) {
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                }
                return false;
            });
        }
        if (binding.tvSimConsole != null) {
            binding.tvSimConsole.setMovementMethod(new android.text.method.ScrollingMovementMethod());
        }

        binding.btnRunSim.setOnClickListener(v -> runSimulation());
        binding.btnPingServer.setOnClickListener(v -> pingServer());
    }

    private void appendConsole(String line) {
        if (binding == null) return;
        AppExecutors.getInstance().mainThread().execute(() -> {
            if (binding != null && binding.tvSimConsole != null) {
                String current = binding.tvSimConsole.getText().toString();
                if (current.startsWith("//")) {
                    current = "";
                }
                binding.tvSimConsole.setText(current + line + "\n");
                if (binding.svSimConsole != null) {
                    binding.svSimConsole.post(() -> {
                        if (binding != null && binding.svSimConsole != null) {
                            binding.svSimConsole.fullScroll(View.FOCUS_DOWN);
                        }
                    });
                }
            }
        });
    }

    private void runSimulation() {
        String sender = binding.etSimSender.getText() != null ? binding.etSimSender.getText().toString().trim() : "";
        String body = binding.etSimBody.getText() != null ? binding.etSimBody.getText().toString().trim() : "";

        if (sender.isEmpty() || body.isEmpty()) {
            Snackbar.make(binding.getRoot(), "Please enter a test sender and message body", Snackbar.LENGTH_SHORT).show();
            return;
        }

        binding.tvSimConsole.setText("// SIMULATION STARTED...\n");
        appendConsole("-> Target Server URL: " + prefs.getServerUrl());
        appendConsole("-> Test Sender: " + sender);
        appendConsole("-> Test Payload Body: " + body);

        long startMs = SystemClock.elapsedRealtime();

        AppExecutors.getInstance().networkIO().execute(() -> {
            try {
                String deviceId = Settings.Secure.getString(requireContext().getContentResolver(), Settings.Secure.ANDROID_ID);
                String isoTime = DateTimeUtils.formatIso(System.currentTimeMillis());
                IncomingSmsRequest req = new IncomingSmsRequest(sender, body, isoTime, deviceId, 1);

                JSONObject jsonReq = new JSONObject();
                jsonReq.put("sender", sender);
                jsonReq.put("message", body);
                jsonReq.put("timestamp", isoTime);
                jsonReq.put("deviceId", deviceId);
                jsonReq.put("simSlot", 1);

                appendConsole("\n[REQUEST PAYLOAD POST /api/sms/incoming]:");
                appendConsole(jsonReq.toString(2));

                ApiService service = ApiClient.getInstance(requireContext()).getApiService(requireContext());
                Response<IncomingSmsResponse> response = service.postIncomingSms(req).execute();

                long elapsed = SystemClock.elapsedRealtime() - startMs;

                AppExecutors.getInstance().mainThread().execute(() -> {
                    if (binding != null) {
                        binding.tvSimLatency.setText("Latency: " + elapsed + " ms");
                    }
                });

                appendConsole("\n[HTTP STATUS CODE]: " + response.code() + " (" + elapsed + " ms)");

                if (response.isSuccessful() && response.body() != null) {
                    IncomingSmsResponse resBody = response.body();
                    appendConsole("✓ SUCCESS! Server accepted payload.");
                    appendConsole("-> Server Reply Action: " + (resBody.getReply() != null ? resBody.getReply() : "No reply requested"));
                } else {
                    appendConsole("✗ SERVER ERROR: HTTP " + response.code());
                    if (response.errorBody() != null) {
                        appendConsole("-> Error Body: " + response.errorBody().string());
                    }
                }

            } catch (Exception e) {
                long elapsed = SystemClock.elapsedRealtime() - startMs;
                AppExecutors.getInstance().mainThread().execute(() -> {
                    if (binding != null) {
                        binding.tvSimLatency.setText("Error (" + elapsed + " ms)");
                    }
                });
                appendConsole("\n✗ NETWORK EXCEPTION: " + e.getMessage());
                appendConsole("-> Verify your server URL in Settings.");
            }
        });
    }

    private void pingServer() {
        binding.tvSimConsole.setText("// TESTING SERVER PING & LATENCY...\n");
        appendConsole("-> Pinging Base URL: " + prefs.getServerUrl());

        long start = SystemClock.elapsedRealtime();

        gatewayRepository.testServerConnection((success, message) -> {
            long elapsed = SystemClock.elapsedRealtime() - start;
            if (binding != null) {
                binding.tvSimLatency.setText(elapsed + " ms");
                appendConsole("[RESULT]: " + message + " (" + elapsed + " ms)");
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
