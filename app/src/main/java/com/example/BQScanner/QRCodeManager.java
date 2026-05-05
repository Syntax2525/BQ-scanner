package com.example.BQScanner;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

/**
 * Manages scanned QR codes to prevent duplicate scanning
 */
public class QRCodeManager {
    
    private static final String PREF_NAME = "scanned_qr_codes";
    private static final String KEY_SCANNED_CODES = "scanned_codes";
    
    private SharedPreferences preferences;
    
    public QRCodeManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    
    /**
     * Check if a QR code has already been scanned
     * @param qrCode The QR code content to check
     * @return true if already scanned, false otherwise
     */
    public boolean isAlreadyScanned(String qrCode) {
        Set<String> scannedCodes = getScannedCodes();
        return scannedCodes.contains(qrCode);
    }
    
    /**
     * Mark a QR code as scanned
     * @param qrCode The QR code content to mark as scanned
     */
    public void markAsScanned(String qrCode) {
        Set<String> scannedCodes = getScannedCodes();
        scannedCodes.add(qrCode);
        saveScannedCodes(scannedCodes);
    }
    
    /**
     * Get all previously scanned QR codes
     * @return Set of scanned QR codes
     */
    public Set<String> getScannedCodes() {
        return preferences.getStringSet(KEY_SCANNED_CODES, new HashSet<>());
    }
    
    /**
     * Clear all scanned QR codes (for testing or reset purposes)
     */
    public void clearScannedCodes() {
        preferences.edit().remove(KEY_SCANNED_CODES).apply();
    }
    
    /**
     * Get the count of scanned QR codes
     * @return Number of scanned QR codes
     */
    public int getScannedCount() {
        return getScannedCodes().size();
    }
    
    /**
     * Remove a specific QR code from scanned list
     * @param qrCode The QR code to remove
     */
    public void removeScannedCode(String qrCode) {
        Set<String> scannedCodes = getScannedCodes();
        scannedCodes.remove(qrCode);
        saveScannedCodes(scannedCodes);
    }
    
    private void saveScannedCodes(Set<String> scannedCodes) {
        preferences.edit()
                .putStringSet(KEY_SCANNED_CODES, scannedCodes)
                .apply();
    }
}


