package com.appsilencer.app.service;

import android.content.Context;
import android.content.SharedPreferences;

import com.appsilencer.app.utils.AppUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

/**
 * Manages the set of phone numbers that should be silenced.
 * Users add numbers manually and tag them with a source app.
 */
public class SilencedNumbersManager {

    private static final String PREF_NAME = "SilencedNumbers";
    private static final String KEY_NUMBERS = "numbers_json";

    private static SilencedNumbersManager instance;
    private final SharedPreferences prefs;
    private final Gson gson;

    public static SilencedNumbersManager getInstance(Context context) {
        if (instance == null) {
            instance = new SilencedNumbersManager(context.getApplicationContext());
        }
        return instance;
    }

    private SilencedNumbersManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public Set<String> getSilencedNumbers() {
        String json = prefs.getString(KEY_NUMBERS, null);
        if (json == null) return new HashSet<>();
        Type type = new TypeToken<Set<String>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void setSilencedNumbers(Set<String> numbers) {
        prefs.edit().putString(KEY_NUMBERS, gson.toJson(numbers)).apply();
    }

    public void addNumber(String number) {
        Set<String> numbers = getSilencedNumbers();
        numbers.add(AppUtils.normalizeNumber(number));
        setSilencedNumbers(numbers);
    }

    public void removeNumber(String number) {
        Set<String> numbers = getSilencedNumbers();
        numbers.remove(AppUtils.normalizeNumber(number));
        setSilencedNumbers(numbers);
    }

    public boolean isSilenced(String number) {
        String normalized = AppUtils.normalizeNumber(number);
        for (String silenced : getSilencedNumbers()) {
            if (silenced.equals(normalized)) return true;
        }
        return false;
    }
}
