package com.appsilencer.app.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.appsilencer.app.R;
import com.appsilencer.app.databinding.ActivityMainBinding;
import com.appsilencer.app.service.CallMonitorService;
import com.appsilencer.app.service.SilencedNumbersManager;
import com.appsilencer.app.utils.PreferencesManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private ActivityMainBinding binding;
    private PreferencesManager prefs;
    private SilencedNumbersManager silencedNumbers;
    private SilencedNumberAdapter adapter;

    private static final String[] REQUIRED_PERMISSIONS = {
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CONTACTS
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = PreferencesManager.getInstance(this);
        silencedNumbers = SilencedNumbersManager.getInstance(this);

        setupUI();
        checkPermissions();
    }

    private void setupUI() {
        setSupportActionBar(binding.toolbar);

        // Service toggle switch
        binding.switchService.setChecked(prefs.isServiceEnabled());
        binding.switchService.setOnCheckedChangeListener((btn, checked) -> {
            prefs.setServiceEnabled(checked);
            if (checked) {
                CallMonitorService.startService(this);
                binding.statusCard.setCardBackgroundColor(getColor(R.color.status_active));
                binding.tvStatus.setText(R.string.status_active);
            } else {
                CallMonitorService.stopService(this);
                binding.statusCard.setCardBackgroundColor(getColor(R.color.status_inactive));
                binding.tvStatus.setText(R.string.status_inactive);
            }
        });

        // Status card appearance
        if (prefs.isServiceEnabled()) {
            binding.statusCard.setCardBackgroundColor(getColor(R.color.status_active));
            binding.tvStatus.setText(R.string.status_active);
        } else {
            binding.statusCard.setCardBackgroundColor(getColor(R.color.status_inactive));
            binding.tvStatus.setText(R.string.status_inactive);
        }

        // Unknown callers toggle
        binding.switchUnknown.setChecked(prefs.isSilentUnknown());
        binding.switchUnknown.setOnCheckedChangeListener((btn, checked) -> {
            prefs.setSilentUnknown(checked);
        });

        // Silenced numbers RecyclerView
        adapter = new SilencedNumberAdapter(new ArrayList<>(), number -> {
            showRemoveNumberDialog(number);
        });
        binding.recyclerSilencedNumbers.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerSilencedNumbers.setAdapter(adapter);

        // Add number button
        binding.btnAddNumber.setOnClickListener(v -> showAddNumberDialog());

        // Manage apps button
        binding.btnManageApps.setOnClickListener(v -> {
            startActivity(new Intent(this, AppPickerActivity.class));
        });

        refreshNumberList();
    }

    private void refreshNumberList() {
        Set<String> numbers = silencedNumbers.getSilencedNumbers();
        List<String> list = new ArrayList<>(numbers);
        adapter.updateList(list);

        if (list.isEmpty()) {
            binding.tvEmptyNumbers.setVisibility(View.VISIBLE);
            binding.recyclerSilencedNumbers.setVisibility(View.GONE);
        } else {
            binding.tvEmptyNumbers.setVisibility(View.GONE);
            binding.recyclerSilencedNumbers.setVisibility(View.VISIBLE);
        }
    }

    private void showAddNumberDialog() {
        AddNumberDialog dialog = new AddNumberDialog(this, number -> {
            if (number != null && !number.isEmpty()) {
                silencedNumbers.addNumber(number);
                refreshNumberList();
                Toast.makeText(this, getString(R.string.number_added), Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show();
    }

    private void showRemoveNumberDialog(String number) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.remove_number)
                .setMessage(getString(R.string.remove_number_confirm, number))
                .setPositiveButton(R.string.remove, (d, w) -> {
                    silencedNumbers.removeNumber(number);
                    refreshNumberList();
                    Toast.makeText(this, getString(R.string.number_removed), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void checkPermissions() {
        List<String> missing = new ArrayList<>();
        for (String perm : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
                missing.add(perm);
            }
        }

        if (!missing.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    missing.toArray(new String[0]), PERMISSION_REQUEST_CODE);
        } else {
            startServiceIfNeeded();
        }
    }

    private void startServiceIfNeeded() {
        if (prefs.isServiceEnabled()) {
            CallMonitorService.startService(this);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                startServiceIfNeeded();
            } else {
                new AlertDialog.Builder(this)
                        .setTitle(R.string.permissions_required)
                        .setMessage(R.string.permissions_explanation)
                        .setPositiveButton(R.string.grant, (d, w) -> checkPermissions())
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshNumberList();
    }
}
