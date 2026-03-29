package com.utkarsh.gallery.model;

import android.net.Uri;

public class ImageItem {
    private final Uri uri;
    private final String name;
    private final String path;
    private final long size;
    private final long dateTaken;
    private final int width;
    private final int height;

    public ImageItem(Uri uri, String name, String path, long size, long dateTaken, int width, int height) {
        this.uri = uri;
        this.name = name;
        this.path = path;
        this.size = size;
        this.dateTaken = dateTaken;
        this.width = width;
        this.height = height;
    }

    public Uri getUri() {
        return uri;
    }

    public String getName() {
        return name;
    }

    public String getPath() {
        return path;
    }

    public long getSize() {
        return size;
    }

    public long getDateTaken() {
        return dateTaken;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public String getFormattedSize() {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        }
    }
}
