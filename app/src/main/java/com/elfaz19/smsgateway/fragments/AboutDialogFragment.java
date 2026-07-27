package com.elfaz19.smsgateway.fragments;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class AboutDialogFragment extends DialogFragment {

    public static AboutDialogFragment newInstance() {
        return new AboutDialogFragment();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return new MaterialAlertDialogBuilder(requireContext())
                .setTitle("About SMS Gateway")
                .setMessage("SMS Gateway v1.0.0\n\nProduction-quality Java Android application targeting Android SDK 35.\n\nFeatures:\n- Automatic SMS forwarding to remote server\n- Automatic reply dispatching\n- 24/7 background operation via Foreground Service\n- Room database persistence & offline retry\n- Material Design 3 user interface\n\nBuilt with AndroidX, Room, Retrofit2, Gson, OkHttp & WorkManager.")
                .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                .create();
    }
}
