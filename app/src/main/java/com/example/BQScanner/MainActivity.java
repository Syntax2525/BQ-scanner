package com.example.BQScanner;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private ActivityResultLauncher<Intent> qrScannerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupViews();
        setupQRScannerLauncher();
    }

    private void setupViews() {
        Button btnScanQR = findViewById(R.id.btnScanQR);
        Button btnViewHistory = findViewById(R.id.btnViewHistory);
        Button btnScanDocument = findViewById(R.id.btnScanDocument);
        Button btnScanId = findViewById(R.id.btnScanId);

        btnScanQR.setOnClickListener(v -> startBarcodeScanner());
        btnViewHistory.setOnClickListener(v -> showScanHistory());
        btnScanDocument.setOnClickListener(v -> startDocumentScan("document"));
        btnScanId.setOnClickListener(v -> startDocumentScan("id"));
    }

    private void setupQRScannerLauncher() {
        qrScannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String qrResult = result.getData().getStringExtra("qr_result");
                    if (qrResult != null && !qrResult.isEmpty()) {
                        handleQRResult(qrResult);
                    }
                }
            }
        );
    }

    private void startBarcodeScanner() {
        // Check camera permission first
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(this, QRScannerActivity.class);
            qrScannerLauncher.launch(intent);
        } else {
            // Request camera permission
            ActivityCompat.requestPermissions(this,
                new String[]{android.Manifest.permission.CAMERA},
                1001);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Intent intent = new Intent(this, QRScannerActivity.class);
                qrScannerLauncher.launch(intent);
            } else {
                Toast.makeText(this, getString(R.string.camera_permission_required), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void handleQRResult(String barcodeResult) {
        // Handle the barcode result
        if (isValidUrl(barcodeResult)) {
            // Open the URL directly in browser
            openUrlInBrowser(barcodeResult);
        } else {
            // Show result in a dialog for non-URL content
            showQRResultDialog(barcodeResult);
        }
    }

    private boolean isValidUrl(String url) {
        try {
            android.net.Uri.parse(url);
            return url.startsWith("http://") || url.startsWith("https://");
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
            
            Toast.makeText(this, getString(R.string.opening_url_browser), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.could_not_open_url) + ": " + url, Toast.LENGTH_LONG).show();
        }
    }

    private void showQRResultDialog(String qrResult) {
        QRResultDialog dialog = QRResultDialog.newInstance(qrResult);
        dialog.setOnDialogActionListener(new QRResultDialog.OnDialogActionListener() {
            @Override
            public void onOpenClicked(String content) {
                // Handle open action
                Toast.makeText(MainActivity.this, getString(R.string.opening_content), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCopyClicked(String content) {
                // Handle copy action - already handled in dialog
            }
        });
        dialog.show(getSupportFragmentManager(), "qr_result_dialog");
    }

    private void showScanHistory() {
        Intent intent = new Intent(this, ScannedHistoryActivity.class);
        startActivity(intent);
    }

    private void startDocumentScan(String mode) {
        Intent intent = new Intent(this, DocumentScanActivity.class);
        intent.putExtra(DocumentScanActivity.EXTRA_MODE, mode);
        startActivity(intent);
    }
}
