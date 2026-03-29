package com.utkarsh.gallery;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.storage.StorageManager;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.documentfile.provider.DocumentFile;

import com.google.android.material.appbar.MaterialToolbar;
import com.utkarsh.gallery.util.PreferencesManager;

public class SettingsActivity extends AppCompatActivity {

    private TextView currentFolderText;
    private PreferencesManager prefsManager;

    private final ActivityResultLauncher<Uri> folderPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocumentTree(),
            result -> {
                if (result != null) {
                    // Take persistable permission
                    getContentResolver().takePersistableUriPermission(result,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION |
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

                    // Get folder path
                    String path = getFolderPathFromUri(result);
                    prefsManager.setSelectedFolder(result, path);
                    updateUI();
                    Toast.makeText(this, "Folder selected: " + path, Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                }
            }
    );

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefsManager = PreferencesManager.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        currentFolderText = findViewById(R.id.current_folder_path);
        Button selectFolderButton = findViewById(R.id.btn_select_folder);

        selectFolderButton.setOnClickListener(v -> openFolderPicker());

        updateUI();
    }

    private void openFolderPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Use StorageManager for better UX on Android 10+
            StorageManager storageManager = (StorageManager) getSystemService(STORAGE_SERVICE);
            Intent intent = storageManager.getPrimaryStorageVolume().createOpenDocumentTreeIntent();
            folderPickerLauncher.launch(null);
        } else {
            folderPickerLauncher.launch(null);
        }
    }

    private void updateUI() {
        if (prefsManager.hasSelectedFolder()) {
            String path = prefsManager.getSelectedFolderPath();
            if (path != null && !path.isEmpty()) {
                currentFolderText.setText(path);
            } else {
                Uri uri = prefsManager.getSelectedFolderUri();
                currentFolderText.setText(uri.toString());
            }
        } else {
            currentFolderText.setText(R.string.no_folder_selected);
        }
    }

    private String getFolderPathFromUri(Uri uri) {
        if (uri == null) return "";

        DocumentFile documentFile = DocumentFile.fromTreeUri(this, uri);
        if (documentFile != null) {
            return documentFile.getName();
        }

        // Fallback: extract from URI path
        String path = uri.getPath();
        if (path != null) {
            int colonIndex = path.lastIndexOf(':');
            if (colonIndex != -1) {
                return path.substring(colonIndex + 1);
            }
            return path;
        }

        return uri.toString();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}
