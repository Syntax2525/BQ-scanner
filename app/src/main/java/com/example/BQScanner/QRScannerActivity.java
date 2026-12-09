package com.example.BQScanner;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

public class QRScannerActivity extends AppCompatActivity {

    private static final String TAG = "QRScannerActivity";
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 1001;

    private DecoratedBarcodeView barcodeView;
    private TextView instructionText;
    private FloatingActionButton flashButton;
    private Button cancelButton;
    private MaterialButton galleryButton;
    private MaterialButton scanNowButton;
    private MaterialButton recentButton;
    private ActivityResultLauncher<Intent> galleryLauncher;
    
    private boolean isFlashOn = false;
    private boolean hasFlash = false;
    private boolean isScanning = true;
    private QRCodeManager qrCodeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        initViews();
        setupClickListeners();
        
        if (checkCameraPermission()) {
            startCamera();
        } else {
            requestCameraPermission();
        }
    }

    private void initViews() {
        barcodeView = findViewById(R.id.barcodeView);
        instructionText = findViewById(R.id.instructionText);
        flashButton = findViewById(R.id.flashButton);
        cancelButton = findViewById(R.id.cancelButton);
        galleryButton = findViewById(R.id.galleryButton);
        scanNowButton = findViewById(R.id.scanNowButton);
        recentButton = findViewById(R.id.recentButton);
        qrCodeManager = new QRCodeManager(this);

        hasFlash = getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH);
        flashButton.setVisibility(hasFlash ? View.VISIBLE : View.GONE);
        flashButton.setEnabled(hasFlash);

        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        scanImageFromGallery(imageUri);
                    }
                }
            }
        );
    }

    private void setupClickListeners() {
        flashButton.setOnClickListener(v -> toggleFlash());
        cancelButton.setOnClickListener(v -> finish());
        galleryButton.setOnClickListener(v -> openGalleryPicker());
        scanNowButton.setOnClickListener(v -> resumeScanning());
        recentButton.setOnClickListener(v -> showScanHistory());
    }

    private void openGalleryPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void resumeScanning() {
        if (!isScanning && barcodeView != null) {
            instructionText.setText(getString(R.string.point_camera_at_barcode));
            instructionText.setTextColor(getResources().getColor(R.color.BQScanner_primary, null));
            isScanning = true;
            barcodeView.resume();
        }
    }

    private void showScanHistory() {
        Intent intent = new Intent(this, ScannedHistoryActivity.class);
        startActivity(intent);
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this, 
            new String[]{Manifest.permission.CAMERA}, 
            CAMERA_PERMISSION_REQUEST_CODE);
    }

    private void scanImageFromGallery(Uri imageUri) {
        try (InputStream inputStream = getContentResolver().openInputStream(imageUri)) {
            if (inputStream == null) {
                Toast.makeText(this, getString(R.string.could_not_open_url), Toast.LENGTH_SHORT).show();
                return;
            }

            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            String scannedText = decodeBarcodeFromBitmap(bitmap);

            if (scannedText != null && !scannedText.isEmpty()) {
                handleBarcodeDetected(scannedText, BarcodeFormat.QR_CODE);
            } else {
                Toast.makeText(this, getString(R.string.no_scanned_codes_barcodes), Toast.LENGTH_LONG).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, getString(R.string.could_not_open_url), Toast.LENGTH_LONG).show();
        }
    }

    private String decodeBarcodeFromBitmap(Bitmap bitmap) {
        if (bitmap == null) {
            return null;
        }

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

        LuminanceSource source = new RGBLuminanceSource(width, height, pixels);
        BinaryBitmap binaryBitmap = new BinaryBitmap(new HybridBinarizer(source));

        try {
            Result result = new MultiFormatReader().decode(binaryBitmap);
            return result.getText();
        } catch (NotFoundException e) {
            return null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    private void startCamera() {
        // Configure barcode formats to support both QR codes and barcodes
        List<BarcodeFormat> formats = Arrays.asList(
            BarcodeFormat.QR_CODE,
            BarcodeFormat.CODE_128,
            BarcodeFormat.CODE_39,
            BarcodeFormat.CODE_93,
            BarcodeFormat.CODABAR,
            BarcodeFormat.EAN_13,
            BarcodeFormat.EAN_8,
            BarcodeFormat.UPC_A,
            BarcodeFormat.UPC_E,
            BarcodeFormat.DATA_MATRIX,
            BarcodeFormat.PDF_417,
            BarcodeFormat.AZTEC
        );
        
        barcodeView.getBarcodeView().setDecoderFactory(new com.journeyapps.barcodescanner.DefaultDecoderFactory(formats));
        
        barcodeView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (isScanning) {
                    handleBarcodeDetected(result.getText(), result.getBarcodeFormat());
                }
            }

            @Override
            public void possibleResultPoints(java.util.List<com.google.zxing.ResultPoint> resultPoints) {
                // Optional: Handle possible result points
            }
        });
        
        barcodeView.resume();
    }

    private void handleBarcodeDetected(String barcodeData, BarcodeFormat format) {
        isScanning = false; // Prevent multiple scans
        
        runOnUiThread(() -> {
            // Check if barcode was already scanned
            if (qrCodeManager.isAlreadyScanned(barcodeData)) {
                // Show already scanned message
                instructionText.setText(getString(R.string.barcode_already_scanned));
                instructionText.setTextColor(getResources().getColor(R.color.BQScanner_error, null));
                
                Toast.makeText(this, getString(R.string.barcode_already_scanned_toast), Toast.LENGTH_LONG).show();
                
                // Resume scanning after showing the message
                barcodeView.postDelayed(() -> {
                    isScanning = true;
                    instructionText.setText(getString(R.string.point_camera_at_barcode));
                    instructionText.setTextColor(getResources().getColor(R.color.BQScanner_primary, null));
                }, 2000);
                
            } else {
                // Mark as scanned and proceed normally
                qrCodeManager.markAsScanned(barcodeData);
                
                String formatName = getBarcodeFormatName(format);
                instructionText.setText(getString(R.string.barcode_detected, formatName));
                instructionText.setTextColor(getResources().getColor(R.color.BQScanner_success, null));
                
                // Return result to MainActivity
                Intent resultIntent = new Intent();
                resultIntent.putExtra("qr_result", barcodeData);
                resultIntent.putExtra("barcode_format", format.toString());
                setResult(RESULT_OK, resultIntent);
                
                // Show success feedback
                Toast.makeText(this, getString(R.string.barcode_scanned_successfully, formatName), Toast.LENGTH_SHORT).show();
                
                // Close activity after a short delay
                barcodeView.postDelayed(() -> finish(), 1000);
            }
        });
    }
    
    private String getBarcodeFormatName(BarcodeFormat format) {
        switch (format) {
            case QR_CODE:
                return "QR Code";
            case CODE_128:
                return "Code 128";
            case CODE_39:
                return "Code 39";
            case CODE_93:
                return "Code 93";
            case CODABAR:
                return "Codabar";
            case EAN_13:
                return "EAN-13";
            case EAN_8:
                return "EAN-8";
            case UPC_A:
                return "UPC-A";
            case UPC_E:
                return "UPC-E";
            case DATA_MATRIX:
                return "Data Matrix";
            case PDF_417:
                return "PDF417";
            case AZTEC:
                return "Aztec";
            default:
                return "Barcode";
        }
    }

    private void toggleFlash() {
        if (!hasFlash) {
            Toast.makeText(this, getString(R.string.flash_not_supported), Toast.LENGTH_SHORT).show();
            return;
        }

        if (barcodeView != null) {
            if (isFlashOn) {
                barcodeView.setTorchOff();
                flashButton.setImageResource(R.drawable.ic_flash_off);
                isFlashOn = false;
            } else {
                barcodeView.setTorchOn();
                flashButton.setImageResource(R.drawable.ic_flash_on);
                isFlashOn = true;
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (barcodeView != null) {
            barcodeView.resume();
            if (isFlashOn && hasFlash) {
                barcodeView.setTorchOn();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (barcodeView != null) {
            barcodeView.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (barcodeView != null) {
            barcodeView.setTorchOff();
        }
    }
}

