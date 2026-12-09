package com.example.BQScanner;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class DocumentScanActivity extends AppCompatActivity {

    public static final String EXTRA_MODE = "scan_mode";
    private static final String MODE_ID = "id";

    private String mode = "document";
    private Uri photoUri;
    private File photoFile;
    private File processedFile;

    private ImageView previewImage;
    private TextView titleText;
    private TextView hintText;
    private TextView statusText;
    private View placeholderContainer;
    private MaterialButton captureButton;
    private MaterialButton retakeButton;
    private MaterialButton saveButton;
    private MaterialButton shareButton;

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success) {
                    processAndShowImage();
                } else if (photoFile != null && photoFile.exists() && photoFile.length() > 0) {
                    processAndShowImage();
                } else {
                    statusText.setText(R.string.scan_ready);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_document_scan);

        View root = findViewById(R.id.documentScanRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mode = getIntent().getStringExtra(EXTRA_MODE);
        if (mode == null) mode = "document";
        if (savedInstanceState != null) {
            String savedMode = savedInstanceState.getString(EXTRA_MODE);
            if (savedMode != null) mode = savedMode;
            String photoUriStr = savedInstanceState.getString("photo_uri");
            String photoPath = savedInstanceState.getString("photo_path");
            String processedPath = savedInstanceState.getString("processed_path");
            if (photoUriStr != null) photoUri = Uri.parse(photoUriStr);
            if (photoPath != null) photoFile = new File(photoPath);
            if (processedPath != null) processedFile = new File(processedPath);
        }

        bindViews();
        configureForMode();
        setupActions();

        if (processedFile != null && processedFile.exists()) {
            Bitmap bmp = decodeSampledBitmap(processedFile.getAbsolutePath(), 1600, 1600);
            if (bmp != null) {
                previewImage.setImageBitmap(bmp);
                placeholderContainer.setVisibility(View.GONE);
                previewImage.setVisibility(View.VISIBLE);
                statusText.setText(getString(MODE_ID.equals(mode) ? R.string.id_scan_title : R.string.document_scan_title) + " ready");
                updateActionState(true);
                return;
            }
        }
        updateActionState(false);
        if (savedInstanceState == null) {
            previewImage.post(this::launchCamera);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(EXTRA_MODE, mode);
        if (photoUri != null) outState.putString("photo_uri", photoUri.toString());
        if (photoFile != null) outState.putString("photo_path", photoFile.getAbsolutePath());
        if (processedFile != null) outState.putString("processed_path", processedFile.getAbsolutePath());
    }

    private void bindViews() {
        previewImage = findViewById(R.id.previewImage);
        titleText = findViewById(R.id.titleText);
        hintText = findViewById(R.id.hintText);
        statusText = findViewById(R.id.statusText);
        placeholderContainer = findViewById(R.id.placeholderContainer);
        captureButton = findViewById(R.id.captureButton);
        retakeButton = findViewById(R.id.retakeButton);
        saveButton = findViewById(R.id.saveButton);
        shareButton = findViewById(R.id.shareButton);
    }

    private void configureForMode() {
        boolean isId = MODE_ID.equals(mode);
        titleText.setText(isId ? R.string.id_scan_title : R.string.document_scan_title);
        hintText.setText(isId ? R.string.id_scan_hint : R.string.document_scan_hint);
        statusText.setText(R.string.scan_ready);
    }

    private void setupActions() {
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        captureButton.setOnClickListener(v -> launchCamera());
        retakeButton.setOnClickListener(v -> launchCamera());
        saveButton.setOnClickListener(v -> saveProcessedImage());
        shareButton.setOnClickListener(v -> shareProcessedImage());
    }

    private void launchCamera() {
        try {
            photoUri = createCaptureUri();
            if (photoUri == null) {
                Toast.makeText(this, "Could not create image file.", Toast.LENGTH_LONG).show();
                return;
            }

            Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            cameraIntent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, photoUri);
            cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            cameraIntent.setClipData(android.content.ClipData.newRawUri("photo", photoUri));

            java.util.List<android.content.pm.ResolveInfo> cameraApps =
                    getPackageManager().queryIntentActivities(cameraIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
            for (android.content.pm.ResolveInfo info : cameraApps) {
                grantUriPermission(info.activityInfo.packageName, photoUri,
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }

            try {
                startActivityForResult(cameraIntent, 2001);
            } catch (SecurityException se) {
                // Fallback to in-app camera-less capture not available; try without explicit output URI
                launchCameraWithoutOutput();
            } catch (Exception e) {
                if (cameraApps.isEmpty()) {
                    Toast.makeText(this, "No camera app found on this device.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Could not open camera: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not open camera: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private Uri createCaptureUri() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, "scan_" + System.currentTimeMillis() + ".jpg");
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/BQScanner/Captures");
                return getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            } else {
                File dir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "captures");
                if (!dir.exists()) dir.mkdirs();
                photoFile = new File(dir, "capture_" + System.currentTimeMillis() + ".jpg");
                return FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            }
        } catch (Exception e) {
            try {
                File dir = new File(getCacheDir(), "scans");
                if (!dir.exists()) dir.mkdirs();
                photoFile = new File(dir, "capture_" + System.currentTimeMillis() + ".jpg");
                return FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            } catch (Exception ex) {
                return null;
            }
        }
    }

    private void launchCameraWithoutOutput() {
        try {
            Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(cameraIntent, 2002);
        } catch (Exception e) {
            Toast.makeText(this, "Could not open camera: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 2001) {
            if (resultCode == RESULT_OK) {
                processAndShowImage();
            } else if (photoUri != null) {
                // Some camera apps return non-OK but still save the image
                processAndShowImage();
            } else {
                statusText.setText(R.string.scan_ready);
                updateActionState(false);
            }
        } else if (requestCode == 2002) {
            if (resultCode == RESULT_OK && data != null && data.getExtras() != null) {
                Object extra = data.getExtras().get("data");
                if (extra instanceof Bitmap) {
                    handleThumbnailResult((Bitmap) extra);
                    return;
                }
            }
            statusText.setText(R.string.scan_ready);
            updateActionState(false);
        }
    }

    private void handleThumbnailResult(Bitmap source) {
        statusText.setText(R.string.processing_image);
        Bitmap processed = enhanceBitmap(source);
        if (processed != source) {
            source.recycle();
        }
        try {
            File dir = new File(getCacheDir(), "scans");
            if (!dir.exists()) dir.mkdirs();
            processedFile = new File(dir, (MODE_ID.equals(mode) ? "id_" : "doc_") + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream out = new FileOutputStream(processedFile)) {
                processed.compress(Bitmap.CompressFormat.JPEG, 92, out);
            }
            previewImage.setImageBitmap(processed);
            placeholderContainer.setVisibility(View.GONE);
            previewImage.setVisibility(View.VISIBLE);
            statusText.setText(getString(MODE_ID.equals(mode) ? R.string.id_scan_title : R.string.document_scan_title) + " ready");
            updateActionState(true);
        } catch (IOException e) {
            Toast.makeText(this, R.string.image_save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressLint("ThreadConstraint")
    private void processAndShowImage() {
        statusText.setText(R.string.processing_image);
        Bitmap source = decodeBitmapFromCapture();
        if (source == null) {
            Toast.makeText(this, R.string.image_save_failed, Toast.LENGTH_SHORT).show();
            updateActionState(false);
            return;
        }

        Bitmap processed = enhanceBitmap(source);
        if (processed != source) {
            source.recycle();
        }

        try {
            File dir = new File(getCacheDir(), "scans");
            if (!dir.exists()) dir.mkdirs();
            processedFile = new File(dir, (MODE_ID.equals(mode) ? "id_" : "doc_") + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream out = new FileOutputStream(processedFile)) {
                processed.compress(Bitmap.CompressFormat.JPEG, 92, out);
            }
            previewImage.setImageBitmap(processed);
            placeholderContainer.setVisibility(View.GONE);
            previewImage.setVisibility(View.VISIBLE);
            statusText.setText(getString(MODE_ID.equals(mode) ? R.string.id_scan_title : R.string.document_scan_title) + " ready");
            updateActionState(true);
        } catch (IOException e) {
            Toast.makeText(this, R.string.image_save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap decodeBitmapFromCapture() {
        if (photoUri != null) {
            try (java.io.InputStream in = getContentResolver().openInputStream(photoUri)) {
                if (in != null) {
                    BitmapFactory.Options bounds = new BitmapFactory.Options();
                    bounds.inJustDecodeBounds = true;
                    // decode bounds from a new stream
                }
            } catch (Exception ignored) {
            }
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                try (java.io.InputStream in = getContentResolver().openInputStream(photoUri)) {
                    BitmapFactory.decodeStream(in, null, options);
                }
                options.inSampleSize = calculateInSampleSize(options, 1600, 1600);
                options.inJustDecodeBounds = false;
                options.inPreferredConfig = Bitmap.Config.ARGB_8888;
                try (java.io.InputStream in = getContentResolver().openInputStream(photoUri)) {
                    Bitmap bmp = BitmapFactory.decodeStream(in, null, options);
                    if (bmp != null) return bmp;
                }
            } catch (Exception ignored) {
            }
        }

        if (photoFile != null && photoFile.exists()) {
            return decodeSampledBitmap(photoFile.getAbsolutePath(), 1600, 1600);
        }
        return null;
    }

    private Bitmap enhanceBitmap(Bitmap source) {
        Bitmap cropped = MODE_ID.equals(mode) ? cropForId(source) : cropDocumentMargins(source);

        Bitmap enhanced = Bitmap.createBitmap(cropped.getWidth(), cropped.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(enhanced);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        ColorMatrix saturation = new ColorMatrix();
        saturation.setSaturation(0f);

        ColorMatrix contrast = new ColorMatrix(new float[]{
                1.25f, 0, 0, 0, -20,
                0, 1.25f, 0, 0, -20,
                0, 0, 1.25f, 0, -20,
                0, 0, 0, 1, 0
        });
        saturation.postConcat(contrast);
        paint.setColorFilter(new ColorMatrixColorFilter(saturation));
        canvas.drawBitmap(cropped, 0, 0, paint);

        if (cropped != source) {
            cropped.recycle();
        }
        return enhanced;
    }

    private Bitmap cropDocumentMargins(Bitmap source) {
        // Light margin crop to remove obvious borders while staying safe.
        int w = source.getWidth();
        int h = source.getHeight();
        int insetX = Math.round(w * 0.03f);
        int insetY = Math.round(h * 0.03f);
        Rect rect = new Rect(insetX, insetY, w - insetX, h - insetY);
        if (rect.width() <= 0 || rect.height() <= 0) return source;
        return Bitmap.createBitmap(source, rect.left, rect.top, rect.width(), rect.height());
    }

    private Bitmap cropForId(Bitmap source) {
        int w = source.getWidth();
        int h = source.getHeight();
        // ID cards are roughly 1.586 aspect ratio; crop a centered region.
        float target = 1.586f;
        int cropW = w;
        int cropH = Math.round(cropW / target);
        if (cropH > h) {
            cropH = h;
            cropW = Math.round(cropH * target);
        }
        // Keep a small margin
        cropW = Math.round(cropW * 0.92f);
        cropH = Math.round(cropH * 0.92f);
        int left = (w - cropW) / 2;
        int top = (h - cropH) / 2;
        return Bitmap.createBitmap(source, Math.max(0, left), Math.max(0, top), cropW, cropH);
    }

    private void saveProcessedImage() {
        if (processedFile == null || !processedFile.exists()) {
            Toast.makeText(this, R.string.no_image_to_save, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String name = (MODE_ID.equals(mode) ? "ID_" : "DOC_") + System.currentTimeMillis() + ".jpg";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/BQScanner");
                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new IOException("No media URI");
                try (OutputStream out = getContentResolver().openOutputStream(uri);
                     java.io.FileInputStream in = new java.io.FileInputStream(processedFile)) {
                    copyStream(in, out);
                }
            } else {
                File dir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "BQScanner");
                if (!dir.exists()) dir.mkdirs();
                File outFile = new File(dir, name);
                try (java.io.FileInputStream in = new java.io.FileInputStream(processedFile);
                     FileOutputStream out = new FileOutputStream(outFile)) {
                    copyStream(in, out);
                }
            }
            Toast.makeText(this, R.string.image_saved, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, R.string.image_save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void copyStream(java.io.InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[8192];
        int len;
        while ((len = in.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }
        out.flush();
    }

    private void shareProcessedImage() {
        if (processedFile == null || !processedFile.exists()) {
            Toast.makeText(this, R.string.no_image_to_save, Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", processedFile);
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("image/jpeg");
        share.putExtra(Intent.EXTRA_STREAM, uri);
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(share, getString(R.string.share_image)));
    }

    private void updateActionState(boolean hasImage) {
        captureButton.setVisibility(hasImage ? View.GONE : View.VISIBLE);
        retakeButton.setVisibility(hasImage ? View.VISIBLE : View.GONE);
        saveButton.setEnabled(hasImage);
        shareButton.setEnabled(hasImage);
        saveButton.setAlpha(hasImage ? 1f : 0.5f);
        shareButton.setAlpha(hasImage ? 1f : 0.5f);
    }

    private Bitmap decodeSampledBitmap(String path, int reqWidth, int reqHeight) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, options);

        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
        options.inJustDecodeBounds = false;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        return BitmapFactory.decodeFile(path, options);
    }

    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;
        while ((height / inSampleSize) > reqHeight || (width / inSampleSize) > reqWidth) {
            inSampleSize *= 2;
        }
        return Math.max(1, inSampleSize);
    }
}
