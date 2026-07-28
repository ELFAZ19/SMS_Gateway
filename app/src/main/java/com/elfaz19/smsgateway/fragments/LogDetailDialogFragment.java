package com.elfaz19.smsgateway.fragments;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.elfaz19.smsgateway.database.entities.LogEntity;
import com.elfaz19.smsgateway.databinding.DialogLogDetailBinding;
import com.elfaz19.smsgateway.utils.DateTimeUtils;

import org.json.JSONObject;

public class LogDetailDialogFragment extends DialogFragment {

    private static final String ARG_SENDER = "sender";
    private static final String ARG_MSG = "msg";
    private static final String ARG_DIRECTION = "direction";
    private static final String ARG_STATUS = "status";
    private static final String ARG_SERVER_STATUS = "server_status";
    private static final String ARG_TIME = "time";
    private static final String ARG_DETAILS = "details";

    private DialogLogDetailBinding binding;

    public static LogDetailDialogFragment newInstance(LogEntity log) {
        LogDetailDialogFragment fragment = new LogDetailDialogFragment();
        Bundle args = new Bundle();
        if (log != null) {
            args.putString(ARG_SENDER, log.getSender());
            args.putString(ARG_MSG, log.getMessage());
            args.putString(ARG_DIRECTION, log.getDirection());
            args.putString(ARG_STATUS, log.getStatus());
            args.putString(ARG_SERVER_STATUS, log.getServerStatus());
            args.putLong(ARG_TIME, log.getTimestamp());
            args.putString(ARG_DETAILS, log.getDetails());
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, com.google.android.material.R.style.ThemeOverlay_Material3_Dialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogLogDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.svDetailJsonCode.setOnTouchListener((v, event) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            return false;
        });

        Bundle args = getArguments();
        if (args != null) {
            String sender = args.getString(ARG_SENDER, "N/A");
            String msg = args.getString(ARG_MSG, "");
            String direction = args.getString(ARG_DIRECTION, "INCOMING");
            String status = args.getString(ARG_STATUS, "RECEIVED");
            String serverStatus = args.getString(ARG_SERVER_STATUS, "N/A");
            long time = args.getLong(ARG_TIME, System.currentTimeMillis());
            String details = args.getString(ARG_DETAILS, "");

            binding.tvDetailSender.setText(sender);
            binding.tvDetailDirection.setText(direction);
            binding.tvDetailStatusChip.setText(status);
            binding.tvDetailTime.setText(DateTimeUtils.formatDisplay(time));
            binding.tvDetailServerStatus.setText(serverStatus);

            try {
                JSONObject json = new JSONObject();
                json.put("sender", sender);
                json.put("message", msg);
                json.put("direction", direction);
                json.put("status", status);
                json.put("serverStatus", serverStatus);
                json.put("timestamp", DateTimeUtils.formatIso(time));
                json.put("details", details);

                binding.tvDetailJsonCode.setText(json.toString(2));
            } catch (Exception e) {
                binding.tvDetailJsonCode.setText(msg);
            }

            binding.btnCopyPayload.setOnClickListener(v -> {
                ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("SMS Gateway Log", binding.tvDetailJsonCode.getText().toString());
                if (clipboard != null) {
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(requireContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show();
                }
            });
        }

        binding.btnCloseDetail.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
