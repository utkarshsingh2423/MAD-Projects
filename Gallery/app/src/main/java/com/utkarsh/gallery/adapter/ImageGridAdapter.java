package com.utkarsh.gallery.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.utkarsh.gallery.R;
import com.utkarsh.gallery.model.ImageItem;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageGridAdapter extends RecyclerView.Adapter<ImageGridAdapter.ImageViewHolder> {

    private final List<ImageItem> images = new ArrayList<>();
    private final OnImageClickListener listener;
    private final ExecutorService executorService;
    private final Context context;

    public interface OnImageClickListener {
        void onImageClick(ImageItem imageItem);
    }

    public ImageGridAdapter(Context context, OnImageClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.executorService = Executors.newFixedThreadPool(4);
    }

    public void setImages(List<ImageItem> newImages) {
        images.clear();
        if (newImages != null) {
            images.addAll(newImages);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_image_grid, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        ImageItem imageItem = images.get(position);
        holder.bind(imageItem, listener);
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    public void shutdown() {
        executorService.shutdown();
    }

    class ImageViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;

        ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.image_thumbnail);
        }

        void bind(ImageItem imageItem, OnImageClickListener listener) {
            imageView.setImageBitmap(null);
            executorService.execute(() -> {
                try {
                    InputStream inputStream = context.getContentResolver().openInputStream(imageItem.getUri());
                    if (inputStream != null) {
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inSampleSize = calculateInSampleSize(inputStream, 200, 200);
                        inputStream.close();

                        inputStream = context.getContentResolver().openInputStream(imageItem.getUri());
                        if (inputStream != null) {
                            Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);
                            inputStream.close();
                            imageView.post(() -> imageView.setImageBitmap(bitmap));
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            itemView.setOnClickListener(v -> listener.onImageClick(imageItem));
        }
    }

    private int calculateInSampleSize(InputStream inputStream, int reqWidth, int reqHeight) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeStream(inputStream, null, options);

        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }

        return inSampleSize;
    }
}
