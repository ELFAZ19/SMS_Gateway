package com.elfaz19.smsgateway.activities;

import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.elfaz19.smsgateway.R;
import com.elfaz19.smsgateway.databinding.ActivityMainBinding;
import com.elfaz19.smsgateway.fragments.DashboardFragment;
import com.elfaz19.smsgateway.fragments.SandboxFragment;
import com.elfaz19.smsgateway.fragments.SettingsFragment;
import com.elfaz19.smsgateway.fragments.WhitelistFragment;
import com.elfaz19.smsgateway.utils.PermissionUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 101;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupNavigation();
        checkAndRequestPermissions();

        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }
    }

    private int currentTabPosition = 0;

    private void setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            int newPosition = 0;
            Fragment fragment = null;

            if (itemId == R.id.nav_dashboard) {
                newPosition = 0;
                fragment = new DashboardFragment();
            } else if (itemId == R.id.nav_whitelist) {
                newPosition = 1;
                fragment = new WhitelistFragment();
            } else if (itemId == R.id.nav_sandbox) {
                newPosition = 2;
                fragment = new SandboxFragment();
            } else if (itemId == R.id.nav_settings) {
                newPosition = 3;
                fragment = new SettingsFragment();
            }

            if (fragment != null && newPosition != currentTabPosition) {
                loadFragment(fragment, newPosition > currentTabPosition);
                currentTabPosition = newPosition;
                return true;
            }
            return fragment != null;
        });
    }

    private void loadFragment(Fragment fragment) {
        loadFragment(fragment, true);
    }

    private void loadFragment(Fragment fragment, boolean slideRight) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(
                        slideRight ? R.anim.slide_in_right : R.anim.slide_in_left,
                        slideRight ? R.anim.slide_out_left : R.anim.slide_out_right
                )
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void checkAndRequestPermissions() {
        if (!PermissionUtils.hasAllPermissions(this)) {
            String[] missing = PermissionUtils.getMissingPermissions(this).toArray(new String[0]);
            ActivityCompat.requestPermissions(this, missing, PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (!allGranted) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Permissions Required")
                        .setMessage("SMS Gateway requires RECEIVE_SMS, SEND_SMS, and READ_SMS permissions to function properly. Please grant them to ensure background gateway operation.")
                        .setPositiveButton("Grant Permissions", (dialog, which) -> checkAndRequestPermissions())
                        .setNegativeButton("Ignore", null)
                        .show();
            } else {
                Toast.makeText(this, "All permissions granted", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
