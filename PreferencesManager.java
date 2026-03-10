package com.appsilencer.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

public class PreferencesManager {

    private static final String PREF_NAME = "AppSilencerPrefs";
    private static final String KEY_SILENCED_PACKAGES = "silenced_packages";
    private static final String KEY_SERVICE_ENABLED = "service_enabled";
    private static final String KEY_SILENT_UNKNOWN = "silent_unknown";

    private final SharedPreferences prefs;
    private final Gson gson;

    private static PreferencesManager instance;

    public static PreferencesManager getInstance(Context context) {
        if (instance == null) {
            instance = new PreferencesManager(context.getApplicationContext());
        }
        return instance;
    }

    private PreferencesManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // --- Silenced App Packages ---

    public Set<String> getSilencedPackages() {
        String json = prefs.getString(KEY_SILENCED_PACKAGES, null);
        if (json == null) return new HashSet<>();
        Type type = new TypeToken<Set<String>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void setSilencedPackages(Set<String> packages) {
        prefs.edit().putString(KEY_SILENCED_PACKAGES, gson.toJson(packages)).apply();
    }

    public void addSilencedPackage(String packageName) {
        Set<String> packages = getSilencedPackages();
        packages.add(packageName);
        setSilencedPackages(packages);
    }

    public void removeSilencedPackage(String packageName) {
        Set<String> packages = getSilencedPackages();
        packages.remove(packageName);
        setSilencedPackages(packages);
    }

    public boolean isPackageSilenced(String packageName) {
        return getSilencedPackages().contains(packageName);
    }

    // --- Service Toggle ---

    public boolean isServiceEnabled() {
        return prefs.getBoolean(KEY_SERVICE_ENABLED, true);
    }

    public void setServiceEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SERVICE_ENABLED, enabled).apply();
    }

    // --- Silence Unknown Callers ---

    public boolean isSilentUnknown() {
        return prefs.getBoolean(KEY_SILENT_UNKNOWN, false);
    }

    public void setSilentUnknown(boolean silent) {
        prefs.edit().putBoolean(KEY_SILENT_UNKNOWN, silent).apply();
    }
}
