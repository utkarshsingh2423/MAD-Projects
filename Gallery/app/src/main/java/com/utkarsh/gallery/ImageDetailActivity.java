package com.utkarsh.gallery;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.utkarsh.gallery.model.ImageItem;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageDetailActivity extends AppCompatActivity {

    public static final String EXTRA_IMAGE_URI = "image_uri";
    public static final String EXTRA_IMAGE_NAME = "image_name";
    public static final String EXTRA_IMAGE_PATH = "image_path";
    public static final String EXTRA_IMAGE_SIZE = "image_size";
    public static final String EXTRA_IMAGE_DATE = "image_date";
    public static final String EXTRA_IMAGE_WIDTH = "image_width";
    public static final String EXTRA_IMAGE_HEIGHT = "image_height";

    private Uri imageUri;
    private ImageView imageView;
    private TextView tvName, tvPath, tvSize, tvDateTaken;
    private ExecutorService executorService;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_detail);

        executorService = Executors.newSingleThreadExecutor();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        imageView = findViewById(R.id.image_view);
        tvName = findViewById(R.id.tv_name);
        tvPath = findViewById(R.id.tv_path);
        tvSize = findViewById(R.id.tv_size);
        tvDateTaken = findViewById(R.id.tv_date_taken);
        Button btnDelete = findViewById(R.id.btn_delete);

        Intent intent = getIntent();
        imageUri = intent.getParcelableExtra(EXTRA_IMAGE_URI);
        String name = intent.getStringExtra(EXTRA_IMAGE_NAME);
        String path = intent.getStringExtra(EXTRA_IMAGE_PATH);
        long size = intent.getLongExtra(EXTRA_IMAGE_SIZE, 0);
        long date = intent.getLongExtra(EXTRA_IMAGE_DATE, 0);

        if (imageUri == null) {
            Toast.makeText(this, "Image not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load image and set details
        loadImage(imageUri);
        tvName.setText(name != null ? name : "Unknown");
        tvPath.setText(path != null ? path : imageUri.toString());
        tvSize.setText(formatSize(size));
        tvDateTaken.setText(formatDate(date));

        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void loadImage(Uri uri) {
        executorService.execute(() -> {
            try {
                InputStream inputStream = getContentResolver().openInputStream(uri);
                if (inputStream != null) {
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    inputStream.close();
                    runOnUiThread(() -> imageView.setImageBitmap(bitmap));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void showDeleteConfirmation() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete)
                .setMessage(R.string.delete_confirmation)
                .setPositiveButton(R.string.yes, (dialog, which) -> deleteImage())
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void deleteImage() {
        if (imageUri == null) return;

        try {
            int rowsDeleted = getContentResolver().delete(imageUri, null, null);
            if (rowsDeleted > 0) {
                Toast.makeText(this, "Image deleted successfully", Toast.LENGTH_SHORT).show();
                setResult(Activity.RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Failed to delete image", Toast.LENGTH_SHORT).show();
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied. Cannot delete image.", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format(Locale.getDefault(), "%.2f KB", size / 1024.0);
        } else {
            return String.format(Locale.getDefault(), "%.2f MB", size / (1024.0 * 1024.0));
        }
    }

    private String formatDate(long dateMillis) {
        if (dateMillis == 0) return "Unknown";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
        return sdf.format(new Date(dateMillis));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
