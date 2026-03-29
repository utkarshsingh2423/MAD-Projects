package com.utkarsh.gallery.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

public class PreferencesManager {
    private static final String PREFS_NAME = "GalleryPrefs";
    private static final String KEY_FOLDER_URI = "folder_uri";
    private static final String KEY_FOLDER_PATH = "folder_path";
    private static PreferencesManager instance;
    private final SharedPreferences prefs;

    private PreferencesManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized PreferencesManager getInstance(Context context) {
        if (instance == null) {
            instance = new PreferencesManager(context);
        }
        return instance;
    }

    public void setSelectedFolder(Uri uri, String path) {
        SharedPreferences.Editor editor = prefs.edit();
        if (uri != null) {
            editor.putString(KEY_FOLDER_URI, uri.toString());
        } else {
            editor.remove(KEY_FOLDER_URI);
        }
        if (path != null) {
            editor.putString(KEY_FOLDER_PATH, path);
        } else {
            editor.remove(KEY_FOLDER_PATH);
        }
        editor.apply();
    }

    public Uri getSelectedFolderUri() {
        String uriString = prefs.getString(KEY_FOLDER_URI, null);
        if (uriString != null) {
            return Uri.parse(uriString);
        }
        return null;
    }

    public String getSelectedFolderPath() {
        return prefs.getString(KEY_FOLDER_PATH, null);
    }

    public boolean hasSelectedFolder() {
        return prefs.getString(KEY_FOLDER_URI, null) != null;
    }

    public void clearSelectedFolder() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(KEY_FOLDER_URI);
        editor.remove(KEY_FOLDER_PATH);
        editor.apply();
    }
}
