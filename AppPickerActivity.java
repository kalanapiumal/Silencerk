package com.appsilencer.app.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.appsilencer.app.R;
import com.appsilencer.app.databinding.ActivityAppPickerBinding;
import com.appsilencer.app.model.AppInfo;
import com.appsilencer.app.utils.AppUtils;
import com.appsilencer.app.utils.PreferencesManager;

import java.util.ArrayList;
import java.util.List;

public class AppPickerActivity extends AppCompatActivity {

    private ActivityAppPickerBinding binding;
    private AppPickerAdapter adapter;
    private List<AppInfo> allApps = new ArrayList<>();
    private PreferencesManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAppPickerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = PreferencesManager.getInstance(this);
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.select_apps);
        }

        adapter = new AppPickerAdapter(new ArrayList<>(), (appInfo, isChecked) -> {
            if (isChecked) {
                prefs.addSilencedPackage(appInfo.getPackageName());
                Toast.makeText(this,
                        getString(R.string.app_silenced, appInfo.getAppName()),
                        Toast.LENGTH_SHORT).show();
            } else {
                prefs.removeSilencedPackage(appInfo.getPackageName());
                Toast.makeText(this,
                        getString(R.string.app_unsilenced, appInfo.getAppName()),
                        Toast.LENGTH_SHORT).show();
            }
        });

        binding.recyclerApps.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerApps.setAdapter(adapter);

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterApps(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadApps();
    }

    private void loadApps() {
        new Thread(() -> {
            allApps = AppUtils.getInstalledApps(this);
            runOnUiThread(() -> adapter.updateList(allApps));
        }).start();
    }

    private void filterApps(String query) {
        if (query.isEmpty()) {
            adapter.updateList(allApps);
            return;
        }
        List<AppInfo> filtered = new ArrayList<>();
        String lower = query.toLowerCase();
        for (AppInfo app : allApps) {
            if (app.getAppName().toLowerCase().contains(lower) ||
                    app.getPackageName().toLowerCase().contains(lower)) {
                filtered.add(app);
            }
        }
        adapter.updateList(filtered);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
