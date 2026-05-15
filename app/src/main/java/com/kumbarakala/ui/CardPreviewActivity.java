package com.kumbarakala.ui;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.kumbarakala.BuildConfig;
import com.kumbarakala.R;
import com.kumbarakala.databinding.ActivityCardPreviewBinding;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;

public class CardPreviewActivity extends AppCompatActivity {

    // Intent extras
    public static final String EXTRA_PRODUCT_NAME  = "extra_product_name";
    public static final String EXTRA_ARTISAN_NAME  = "extra_artisan_name";
    public static final String EXTRA_ARTISAN_PHONE = "extra_artisan_phone";

    // Static delivery channel: CardGenerator → this Activity (no coupling)
    private static volatile String pendingCardPath = null;
    private static volatile CardPreviewActivity liveInstance = null;

    private ActivityCardPreviewBinding binding;
    private String productName;
    private String artisanName;
    private String artisanPhone;
    private File currentCardFile;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // ── Static delivery (called from CatalogFragment's background thread) ────

    public static void deliverCardFile(String absolutePath) {
        pendingCardPath = absolutePath;
        CardPreviewActivity inst = liveInstance;
        if (inst != null) {
            inst.mainHandler.post(() -> inst.showCard(new File(absolutePath)));
        }
    }

    // ── Lifecycle ────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCardPreviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        liveInstance = this;

        productName  = getIntent().getStringExtra(EXTRA_PRODUCT_NAME);
        artisanName  = getIntent().getStringExtra(EXTRA_ARTISAN_NAME);
        artisanPhone = getIntent().getStringExtra(EXTRA_ARTISAN_PHONE);

        setupToolbar();
        setupButtons();
        showLoadingState();

        // If card was already generated before this Activity finished creating
        String pending = pendingCardPath;
        if (pending != null) {
            pendingCardPath = null;
            showCard(new File(pending));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (liveInstance == this) liveInstance = null;
    }

    // ── UI Setup ─────────────────────────────────────────────────────────────

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupButtons() {
        binding.btnShareWhatsapp.setOnClickListener(v -> shareOnWhatsApp());
        binding.btnSaveGallery.setOnClickListener(v -> saveToGallery());
        binding.btnBackCatalog.setOnClickListener(v -> finish());
    }

    // ── State management ──────────────────────────────────────────────────────

    private void showLoadingState() {
        binding.loadingOverlay.setVisibility(View.VISIBLE);
        binding.ivCardPreview.setVisibility(View.GONE);
        binding.emptyState.setVisibility(View.GONE);
    }

    private void showCard(File file) {
        currentCardFile = file;
        Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
        if (bmp != null) {
            binding.ivCardPreview.setImageBitmap(bmp);
            binding.ivCardPreview.setVisibility(View.VISIBLE);
            binding.emptyState.setVisibility(View.GONE);
        } else {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.ivCardPreview.setVisibility(View.GONE);
        }
        binding.loadingOverlay.setVisibility(View.GONE);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void shareOnWhatsApp() {
        if (currentCardFile == null || !currentCardFile.exists()) {
            // Text-only fallback while card is being generated
            shareTextOnWhatsApp();
            return;
        }

        Uri imageUri = FileProvider.getUriForFile(
            this,
            BuildConfig.APPLICATION_ID + ".fileprovider",
            currentCardFile
        );

        String text = getString(R.string.whatsapp_text, productName, artisanName, artisanPhone);

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("image/*");
        shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
        shareIntent.putExtra(Intent.EXTRA_TEXT, text);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // Try WhatsApp directly
        shareIntent.setPackage("com.whatsapp");
        try {
            startActivity(shareIntent);
        } catch (Exception e) {
            // Fallback to chooser if WhatsApp not installed
            shareIntent.setPackage(null);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        }
    }

    private void shareTextOnWhatsApp() {
        String text = getString(R.string.whatsapp_text, productName, artisanName, artisanPhone);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        intent.setPackage("com.whatsapp");
        try {
            startActivity(intent);
        } catch (Exception e) {
            intent.setPackage(null);
            startActivity(Intent.createChooser(intent, "Share via"));
        }
    }

    private void saveToGallery() {
        if (currentCardFile == null || !currentCardFile.exists()) {
            Toast.makeText(this, "Card not ready yet", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Bitmap bmp = BitmapFactory.decodeFile(currentCardFile.getAbsolutePath());
            if (bmp == null) return;

            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME,
                "KumbaraKala_" + System.currentTimeMillis() + ".png");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/KumbaraKala");

            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri != null) {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
                }
                Toast.makeText(this, getString(R.string.card_saved), Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, getString(R.string.error_card_save), Toast.LENGTH_SHORT).show();
        }
    }
}
