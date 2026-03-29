package com.utkarsh.gallery;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.utkarsh.gallery.adapter.ImageGridAdapter;
import com.utkarsh.gallery.model.ImageItem;
import com.utkarsh.gallery.util.PermissionHelper;
import com.utkarsh.gallery.util.PreferencesManager;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements ImageGridAdapter.OnImageClickListener {

    private static final int REQUEST_SETTINGS = 100;
    private static final int SPAN_COUNT = 3;

    private RecyclerView recyclerView;
    private ImageGridAdapter adapter;
    private TextView emptyView;
    private PreferencesManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefsManager = PreferencesManager.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.recycler_view);
        emptyView = findViewById(R.id.empty_view);
        FloatingActionButton fabCamera = findViewById(R.id.fab_camera);

        recyclerView.setLayoutManager(new GridLayoutManager(this, SPAN_COUNT));
        adapter = new ImageGridAdapter(this, this);
        recyclerView.setAdapter(adapter);

        fabCamera.setOnClickListener(v -> openCamera());

        checkAndRequestPermissions();
    }

    private void checkAndRequestPermissions() {
        if (!PermissionHelper.hasStoragePermission(this)) {
            PermissionHelper.requestStoragePermission(this);
        } else {
            loadImages();
        }
    }

    private void loadImages() {
        if (!prefsManager.hasSelectedFolder()) {
            showNoFolderSelected();
            return;
        }

        List<ImageItem> images = getImagesFromFolder();
        if (images.isEmpty()) {
            showNoImages();
        } else {
            showImages(images);
        }
    }

    private List<ImageItem> getImagesFromFolder() {
        List<ImageItem> images = new ArrayList<>();
        String folderName = prefsManager.getSelectedFolderPath();

        String[] projection = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATA,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Images.Media.WIDTH,
                MediaStore.Images.Media.HEIGHT,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME
        };

        String selection = null;
        String[] selectionArgs = null;

        if (folderName != null && !folderName.isEmpty()) {
            selection = MediaStore.Images.Media.BUCKET_DISPLAY_NAME + " = ?";
            selectionArgs = new String[]{folderName};
        }

        String sortOrder = MediaStore.Images.Media.DATE_TAKEN + " DESC";

        try {
            Cursor cursor = getContentResolver().query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    selectionArgs,
                    sortOrder
            );

            if (cursor != null) {
                int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                int nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
                int pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                int sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE);
                int dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN);
                int widthColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH);
                int heightColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT);

                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idColumn);
                    String name = cursor.getString(nameColumn);
                    String path = cursor.getString(pathColumn);
                    long size = cursor.getLong(sizeColumn);
                    long dateTaken = cursor.getLong(dateColumn);
                    int width = cursor.getInt(widthColumn);
                    int height = cursor.getInt(heightColumn);

                    Uri contentUri = Uri.withAppendedPath(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            String.valueOf(id)
                    );

                    images.add(new ImageItem(contentUri, name, path, size, dateTaken, width, height));
                }

                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading images", Toast.LENGTH_SHORT).show();
        }

        return images;
    }

    private void showNoFolderSelected() {
        recyclerView.setVisibility(View.GONE);
        emptyView.setVisibility(View.VISIBLE);
        emptyView.setText(R.string.no_folder_selected);
    }

    private void showNoImages() {
        recyclerView.setVisibility(View.GONE);
        emptyView.setVisibility(View.VISIBLE);
        emptyView.setText(R.string.no_images);
    }

    private void showImages(List<ImageItem> images) {
        recyclerView.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);
        adapter.setImages(images);
    }

    private void openCamera() {
        if (!PermissionHelper.hasCameraPermission(this)) {
            PermissionHelper.requestCameraPermission(this);
        } else {
            Intent intent = new Intent(this, CameraActivity.class);
            startActivityForResult(intent, REQUEST_SETTINGS);
        }
    }

    private void openSettings() {
        Intent intent = new Intent(this, SettingsActivity.class);
        startActivityForResult(intent, REQUEST_SETTINGS);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            openSettings();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onImageClick(ImageItem imageItem) {
        Intent intent = new Intent(this, ImageDetailActivity.class);
        intent.putExtra(ImageDetailActivity.EXTRA_IMAGE_URI, imageItem.getUri());
        intent.putExtra(ImageDetailActivity.EXTRA_IMAGE_NAME, imageItem.getName());
        intent.putExtra(ImageDetailActivity.EXTRA_IMAGE_PATH, imageItem.getPath());
        intent.putExtra(ImageDetailActivity.EXTRA_IMAGE_SIZE, imageItem.getSize());
        intent.putExtra(ImageDetailActivity.EXTRA_IMAGE_DATE, imageItem.getDateTaken());
        intent.putExtra(ImageDetailActivity.EXTRA_IMAGE_WIDTH, imageItem.getWidth());
        intent.putExtra(ImageDetailActivity.EXTRA_IMAGE_HEIGHT, imageItem.getHeight());
        startActivityForResult(intent, REQUEST_SETTINGS);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SETTINGS && resultCode == RESULT_OK) {
            loadImages();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PermissionHelper.REQUEST_STORAGE_PERMISSION ||
                requestCode == PermissionHelper.REQUEST_CAMERA_AND_STORAGE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                loadImages();
            } else {
                Toast.makeText(this, "Storage permission is required", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (PermissionHelper.hasStoragePermission(this)) {
            loadImages();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (adapter != null) {
            adapter.shutdown();
        }
    }
}
