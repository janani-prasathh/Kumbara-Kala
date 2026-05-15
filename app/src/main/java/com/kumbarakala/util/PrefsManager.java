package com.kumbarakala.util;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {
    private static final String PREFS_NAME = "kumbara_kala_prefs";
    private static final String KEY_ARTISAN_NAME  = "artisan_name";
    private static final String KEY_ARTISAN_PHONE = "artisan_phone";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getArtisanName(String defaultValue) {
        return prefs.getString(KEY_ARTISAN_NAME, defaultValue);
    }

    public String getArtisanPhone(String defaultValue) {
        return prefs.getString(KEY_ARTISAN_PHONE, defaultValue);
    }

    public void saveArtisanName(String name) {
        prefs.edit().putString(KEY_ARTISAN_NAME, name).apply();
    }

    public void saveArtisanPhone(String phone) {
        prefs.edit().putString(KEY_ARTISAN_PHONE, phone).apply();
    }
}
