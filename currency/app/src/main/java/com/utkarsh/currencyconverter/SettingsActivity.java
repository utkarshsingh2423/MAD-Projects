package com.utkarsh.currencyconverter;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.materialswitch.MaterialSwitch;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "app_preferences";
    private static final String KEY_DARK_THEME = "dark_theme";

    private MaterialSwitch darkThemeSwitch;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        setupToolbar();
        setupThemeSwitch();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupThemeSwitch() {
        darkThemeSwitch = findViewById(R.id.switch_dark_theme);

        boolean isDarkTheme = sharedPreferences.getBoolean(KEY_DARK_THEME, false);
        darkThemeSwitch.setChecked(isDarkTheme);

        darkThemeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Prevent triggering during initialization
            if (!buttonView.isPressed()) {
                return;
            }

            sharedPreferences.edit().putBoolean(KEY_DARK_THEME, isChecked).apply();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            // Note: setDefaultNightMode() automatically recreates all activities
        });
    }

    public static boolean isDarkThemeEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_DARK_THEME, false);
    }

    public static void applyTheme(Context context) {
        boolean isDarkTheme = isDarkThemeEnabled(context);
        if (isDarkTheme) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
