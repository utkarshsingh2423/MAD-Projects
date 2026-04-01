package com.utkarsh.mediaplayer;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

// Media3 imports

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

/**
 * MainActivity for Media Player application.
 * Handles audio playback from local files using MediaPlayer
 * and video streaming from URLs using ExoPlayer.
 */
@OptIn(markerClass = UnstableApi.class)
public class MainActivity extends AppCompatActivity {

    // UI Components - Audio
    private TextView tvAudioFileName;
    private ProgressBar audioProgress;
    private MaterialButton btnOpenFile;
    private MaterialButton btnAudioPlay;
    private MaterialButton btnAudioPause;
    private MaterialButton btnAudioStop;
    private MaterialButton btnAudioRestart;

    // UI Components - Video
    private TextInputEditText etVideoUrl;
    private MaterialButton btnOpenUrl;
    private PlayerView videoPlayerView;
    private MaterialButton btnVideoPlay;
    private MaterialButton btnVideoPause;
    private MaterialButton btnVideoStop;
    private MaterialButton btnVideoRestart;

    // Media Players
    private MediaPlayer audioMediaPlayer;
    private ExoPlayer videoExoPlayer;

    // State
    private Uri selectedAudioUri;
    private String selectedAudioFileName;
    private boolean isAudioPrepared = false;
    private Uri currentVideoUri;

    // Handler for audio progress updates
    private final Handler progressHandler = new Handler(Looper.getMainLooper());
    private Runnable progressRunnable;

    // Activity Result Launcher for file picker
    private ActivityResultLauncher<Intent> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Set up toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Initialize file picker launcher
        setupFilePicker();

        // Initialize UI components
        initViews();

        // Set up click listeners
        setupClickListeners();

        // Initialize ExoPlayer for video
        initVideoPlayer();
    }

    /**
     * Sets up the file picker ActivityResultLauncher
     */
    private void setupFilePicker() {
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            selectedAudioUri = uri;
                            selectedAudioFileName = getFileNameFromUri(uri);
                            tvAudioFileName.setText(getString(R.string.file_selected, selectedAudioFileName));
                            prepareAudioPlayer();
                        }
                    }
                }
        );
    }

    /**
     * Initializes all UI component references
     */
    private void initViews() {
        // Audio components
        tvAudioFileName = findViewById(R.id.audioFileName);
        audioProgress = findViewById(R.id.audioProgress);
        btnOpenFile = findViewById(R.id.btnOpenFile);
        btnAudioPlay = findViewById(R.id.btnAudioPlay);
        btnAudioPause = findViewById(R.id.btnAudioPause);
        btnAudioStop = findViewById(R.id.btnAudioStop);
        btnAudioRestart = findViewById(R.id.btnAudioRestart);

        // Video components
        etVideoUrl = findViewById(R.id.etVideoUrl);
        btnOpenUrl = findViewById(R.id.btnOpenUrl);
        videoPlayerView = findViewById(R.id.videoPlayerView);
        btnVideoPlay = findViewById(R.id.btnVideoPlay);
        btnVideoPause = findViewById(R.id.btnVideoPause);
        btnVideoStop = findViewById(R.id.btnVideoStop);
        btnVideoRestart = findViewById(R.id.btnVideoRestart);
    }

    /**
     * Sets up all button click listeners
     */
    private void setupClickListeners() {
        // Audio buttons
        btnOpenFile.setOnClickListener(v -> openFilePicker());
        btnAudioPlay.setOnClickListener(v -> playAudio());
        btnAudioPause.setOnClickListener(v -> pauseAudio());
        btnAudioStop.setOnClickListener(v -> stopAudio());
        btnAudioRestart.setOnClickListener(v -> restartAudio());

        // Video buttons
        btnOpenUrl.setOnClickListener(v -> loadVideoFromUrl());
        btnVideoPlay.setOnClickListener(v -> playVideo());
        btnVideoPause.setOnClickListener(v -> pauseVideo());
        btnVideoStop.setOnClickListener(v -> stopVideo());
        btnVideoRestart.setOnClickListener(v -> restartVideo());
    }

    /**
     * Initializes the ExoPlayer for video playback
     */
    private void initVideoPlayer() {
        videoExoPlayer = new ExoPlayer.Builder(this).build();
        videoPlayerView.setPlayer(videoExoPlayer);
    }

    /**
     * Opens the file picker for selecting audio files
     */
    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("audio/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        filePickerLauncher.launch(Intent.createChooser(intent, "Select Audio File"));
    }

    /**
     * Extracts file name from URI
     */
    private String getFileNameFromUri(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (android.database.Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                    if (index >= 0) {
                        result = cursor.getString(index);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result != null ? result : "Unknown File";
    }

    /**
     * Prepares the MediaPlayer with the selected audio file
     */
    private void prepareAudioPlayer() {
        releaseAudioPlayer();

        if (selectedAudioUri == null) {
            Toast.makeText(this, R.string.error_no_file, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            audioMediaPlayer = new MediaPlayer();
            audioMediaPlayer.setDataSource(this, selectedAudioUri);
            audioMediaPlayer.setOnPreparedListener(mp -> {
                isAudioPrepared = true;
                audioProgress.setMax(mp.getDuration());
                startAudioProgressUpdates();
            });
            audioMediaPlayer.setOnCompletionListener(mp -> {
                stopAudioProgressUpdates();
                audioProgress.setProgress(0);
            });
            audioMediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(this, R.string.error_playback, Toast.LENGTH_SHORT).show();
                return true;
            });
            audioMediaPlayer.prepareAsync();
        } catch (IOException e) {
            Toast.makeText(this, R.string.error_playback, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Starts audio playback
     */
    private void playAudio() {
        if (audioMediaPlayer == null) {
            prepareAudioPlayer();
            return;
        }

        if (!audioMediaPlayer.isPlaying()) {
            audioMediaPlayer.start();
            startAudioProgressUpdates();
        }
    }

    /**
     * Pauses audio playback
     */
    private void pauseAudio() {
        if (audioMediaPlayer != null && audioMediaPlayer.isPlaying()) {
            audioMediaPlayer.pause();
            stopAudioProgressUpdates();
        }
    }

    /**
     * Stops audio playback
     */
    private void stopAudio() {
        if (audioMediaPlayer != null) {
            audioMediaPlayer.stop();
            releaseAudioPlayer();
            audioProgress.setProgress(0);
            stopAudioProgressUpdates();
            isAudioPrepared = false;
        }
    }

    /**
     * Restarts audio playback from beginning
     */
    private void restartAudio() {
        if (audioMediaPlayer != null) {
            audioMediaPlayer.seekTo(0);
            if (!audioMediaPlayer.isPlaying()) {
                audioMediaPlayer.start();
            }
            startAudioProgressUpdates();
        } else if (selectedAudioUri != null) {
            prepareAudioPlayer();
        }
    }

    /**
     * Starts the progress update runnable
     */
    private void startAudioProgressUpdates() {
        stopAudioProgressUpdates();
        progressRunnable = new Runnable() {
            @Override
            public void run() {
                if (audioMediaPlayer != null && audioMediaPlayer.isPlaying()) {
                    int currentPosition = audioMediaPlayer.getCurrentPosition();
                    audioProgress.setProgress(currentPosition);
                    progressHandler.postDelayed(this, 100);
                }
            }
        };
        progressHandler.post(progressRunnable);
    }

    /**
     * Stops the progress update runnable
     */
    private void stopAudioProgressUpdates() {
        if (progressRunnable != null) {
            progressHandler.removeCallbacks(progressRunnable);
        }
    }

    /**
     * Releases the audio MediaPlayer
     */
    private void releaseAudioPlayer() {
        if (audioMediaPlayer != null) {
            audioMediaPlayer.release();
            audioMediaPlayer = null;
            isAudioPrepared = false;
        }
    }

    /**
     * Loads video from the entered URL
     */
    private void loadVideoFromUrl() {
        String url = etVideoUrl.getText() != null ? etVideoUrl.getText().toString().trim() : "";

        if (url.isEmpty()) {
            Toast.makeText(this, R.string.error_no_url, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }

        currentVideoUri = Uri.parse(url);

        // Prepare ExoPlayer with the URL
        MediaItem mediaItem = MediaItem.fromUri(currentVideoUri);
        videoExoPlayer.setMediaItem(mediaItem);
        videoExoPlayer.prepare();
    }

    /**
     * Starts video playback
     */
    private void playVideo() {
        if (videoExoPlayer != null) {
            videoExoPlayer.play();
        }
    }

    /**
     * Pauses video playback
     */
    private void pauseVideo() {
        if (videoExoPlayer != null) {
            videoExoPlayer.pause();
        }
    }

    /**
     * Stops video playback
     */
    private void stopVideo() {
        if (videoExoPlayer != null) {
            videoExoPlayer.stop();
        }
    }

    /**
     * Restarts video playback from beginning
     */
    private void restartVideo() {
        if (videoExoPlayer != null) {
            videoExoPlayer.seekTo(0);
            videoExoPlayer.play();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up resources
        stopAudioProgressUpdates();
        releaseAudioPlayer();

        if (videoExoPlayer != null) {
            videoExoPlayer.release();
            videoExoPlayer = null;
        }
    }
}