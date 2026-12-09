package com.example.BQScanner;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Set;

public class ScannedHistoryActivity extends AppCompatActivity {

    private LinearLayout qrCodesContainer;
    private Button clearAllButton;
    private Button backButton;
    private Button allButton;
    private Button urlsButton;
    private Button wifiButton;
    private Button productsButton;
    private QRCodeManager qrCodeManager;
    private String currentFilter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scanned_history);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.historyRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        qrCodesContainer = findViewById(R.id.qrCodesContainer);
        clearAllButton = findViewById(R.id.clearAllButton);
        backButton = findViewById(R.id.backButton);
        allButton = findViewById(R.id.allButton);
        urlsButton = findViewById(R.id.urlsButton);
        wifiButton = findViewById(R.id.wifiButton);
        productsButton = findViewById(R.id.productsButton);
        qrCodeManager = new QRCodeManager(this);

        displayScannedCodes();
        updateFilterButtons();

        clearAllButton.setOnClickListener(v -> clearAllScannedCodes());
        backButton.setOnClickListener(v -> finish());
        allButton.setOnClickListener(v -> updateFilter("all"));
        urlsButton.setOnClickListener(v -> updateFilter("urls"));
        wifiButton.setOnClickListener(v -> updateFilter("wifi"));
        productsButton.setOnClickListener(v -> updateFilter("products"));
    }

    private void displayScannedCodes() {
        qrCodesContainer.removeAllViews();

        Set<String> scannedCodes = qrCodeManager.getScannedCodes();
        if (scannedCodes.isEmpty()) {
            TextView emptyTextView = new TextView(this);
            emptyTextView.setText(R.string.no_scanned_codes_barcodes);
            emptyTextView.setTextSize(16);
            emptyTextView.setTextColor(getResources().getColor(R.color.BQScanner_text_secondary, null));
            emptyTextView.setPadding(16, 16, 16, 16);
            emptyTextView.setGravity(Gravity.CENTER);
            qrCodesContainer.addView(emptyTextView);
            return;
        }

        for (String code : scannedCodes) {
            if (!matchesCurrentFilter(code)) {
                continue;
            }

            TextView codeTextView = new TextView(this);
            codeTextView.setText(code);
            codeTextView.setTextSize(14);
            codeTextView.setTextColor(getResources().getColor(R.color.BQScanner_text, null));
            codeTextView.setPadding(16, 16, 16, 16);
            codeTextView.setBackgroundResource(R.drawable.text_background);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 8);
            codeTextView.setLayoutParams(params);

            codeTextView.setOnClickListener(v -> handleScannedCodeClick(code));
            qrCodesContainer.addView(codeTextView);
        }
    }

    private boolean matchesCurrentFilter(String code) {
        switch (currentFilter) {
            case "urls":
                return isUrl(code);
            case "wifi":
                return isWifiCode(code);
            case "products":
                return isProductCode(code);
            default:
                return true;
        }
    }

    private void handleScannedCodeClick(String code) {
        if (isUrl(code)) {
            openUrl(code);
        } else if (isWifiCode(code)) {
            handleWifiCode(code);
        } else {
            searchProductCode(code);
        }
    }

    private void updateFilter(String filter) {
        currentFilter = filter;
        updateFilterButtons();
        displayScannedCodes();
    }

    private void updateFilterButtons() {
        styleFilterButton(allButton, "all".equals(currentFilter));
        styleFilterButton(urlsButton, "urls".equals(currentFilter));
        styleFilterButton(wifiButton, "wifi".equals(currentFilter));
        styleFilterButton(productsButton, "products".equals(currentFilter));
    }

    private void styleFilterButton(Button button, boolean selected) {
        if (selected) {
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.BQScanner_primary, null)));
            button.setTextColor(getResources().getColor(R.color.white, null));
        } else {
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.BQScanner_surface, null)));
            button.setTextColor(getResources().getColor(R.color.BQScanner_text, null));
        }
    }

    private boolean isUrl(String code) {
        return code.startsWith("http://") || code.startsWith("https://");
    }

    private boolean isWifiCode(String code) {
        return code.toUpperCase().startsWith("WIFI:");
    }

    private boolean isProductCode(String code) {
        return !isUrl(code) && !isWifiCode(code);
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.could_not_open_url), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleWifiCode(String code) {
        String ssid = "";
        String password = "";
        String encryption = "";

        String[] parts = code.substring(5).split(";");
        for (String part : parts) {
            if (part.startsWith("S:")) {
                ssid = part.substring(2);
            } else if (part.startsWith("P:")) {
                password = part.substring(2);
            } else if (part.startsWith("T:")) {
                encryption = part.substring(2);
            }
        }

        String message = getString(R.string.wifi) + ": " + ssid;
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WiFi Credentials", "SSID: " + ssid + "\nPassword: " + password);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
        }

        Toast.makeText(this, getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show();
        startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
    }

    private void searchProductCode(String code) {
        try {
            String query = Uri.encode(code);
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + query));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.could_not_open_url), Toast.LENGTH_SHORT).show();
        }
    }

    private void clearAllScannedCodes() {
        qrCodeManager.clearScannedCodes();
        displayScannedCodes();
        Toast.makeText(this, R.string.scanned_codes_cleared, Toast.LENGTH_SHORT).show();
    }
}
