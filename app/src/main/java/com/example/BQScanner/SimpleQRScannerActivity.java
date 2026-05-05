package com.example.BQScanner;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;
import com.google.zxing.BarcodeFormat;
import java.util.Arrays;
import java.util.List;

public class SimpleQRScannerActivity extends AppCompatActivity {

    private DecoratedBarcodeView barcodeView;
    private TextView instructionText;
    private Button cancelButton;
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
        cancelButton = findViewById(R.id.cancelButton);
        qrCodeManager = new QRCodeManager(this);
    }

    private void setupClickListeners() {
        cancelButton.setOnClickListener(v -> finish());
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this, 
            new String[]{Manifest.permission.CAMERA}, 
            1001);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001) {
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
        isScanning = false;
        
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
                
                // Check if it's a valid URL and open it directly
                if (isValidUrl(barcodeData)) {
                    openUrlInBrowser(barcodeData);
                } else {
                    // Return result to MainActivity for non-URL content
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("qr_result", barcodeData);
                    resultIntent.putExtra("barcode_format", format.toString());
                    setResult(RESULT_OK, resultIntent);
                }
                
                Toast.makeText(this, getString(R.string.barcode_scanned_successfully, formatName), Toast.LENGTH_SHORT).show();
                
                barcodeView.postDelayed(() -> finish(), 1500);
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

    private boolean isValidUrl(String url) {
        try {
            android.net.Uri.parse(url);
            return url.startsWith("http://") || url.startsWith("https://") || url.startsWith("BQScanner://");
        } catch (Exception e) {
            return false;
        }
    }

    private void openUrlInBrowser(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(android.net.Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            
            // Show success message
            String message = isBQScannerQRCode(url) ? 
                getString(R.string.opening_BQScanner_event) : 
                getString(R.string.opening_url_browser);
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.could_not_open_url) + ": " + url, Toast.LENGTH_LONG).show();
        }
    }

    private boolean isBQScannerQRCode(String qrResult) {
        return qrResult.contains("BQScanner") || 
               qrResult.contains("event-nest") || 
               qrResult.startsWith("https://BQScanner") ||
               qrResult.startsWith("BQScanner://");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (barcodeView != null) {
            barcodeView.resume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (barcodeView != null) {
            barcodeView.pause();
        }
    }
}

