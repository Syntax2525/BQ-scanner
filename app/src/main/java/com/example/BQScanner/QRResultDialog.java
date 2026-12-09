package com.example.BQScanner;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;

public class QRResultDialog extends DialogFragment {

    private String qrContent;
    private OnDialogActionListener listener;

    public interface OnDialogActionListener {
        void onOpenClicked(String content);
        void onCopyClicked(String content);
    }

    public static QRResultDialog newInstance(String qrContent) {
        QRResultDialog dialog = new QRResultDialog();
        Bundle args = new Bundle();
        args.putString("qr_content", qrContent);
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            qrContent = getArguments().getString("qr_content", "");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, 
                           @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_qr_result, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvQrContent = view.findViewById(R.id.tvQrContent);
        MaterialButton btnCopy = view.findViewById(R.id.btnCopy);
        MaterialButton btnOpen = view.findViewById(R.id.btnOpen);
        MaterialButton btnShare = view.findViewById(R.id.btnShare);
        View btnClose = view.findViewById(R.id.btnClose);

        tvQrContent.setText(qrContent);

        boolean isUrl = isValidUrl(qrContent);
        btnOpen.setVisibility(isUrl ? View.VISIBLE : View.GONE);

        btnCopy.setOnClickListener(v -> {
            copyToClipboard();
            if (listener != null) {
                listener.onCopyClicked(qrContent);
            }
        });

        btnOpen.setOnClickListener(v -> {
            openContent();
            if (listener != null) {
                listener.onOpenClicked(qrContent);
            }
        });

        btnShare.setOnClickListener(v -> shareContent());

        btnClose.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, 
                                       ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void copyToClipboard() {
        ClipboardManager clipboard = (ClipboardManager) requireContext()
            .getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("QR Code", qrContent);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(getContext(), getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show();
    }

    private void openContent() {
        if (isValidUrl(qrContent)) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(qrContent));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);

                String message = isBQScannerQRCode(qrContent) ?
                    getString(R.string.opening_BQScanner_event) :
                    getString(R.string.opening_url_browser);
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                dismiss();
            } catch (Exception e) {
                Toast.makeText(getContext(), getString(R.string.could_not_open_url), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getContext(), getString(R.string.not_valid_url), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareContent() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, qrContent);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share)));
    }

    private boolean isBQScannerQRCode(String content) {
        return content.contains("BQScanner") || 
               content.contains("event-nest") || 
               content.startsWith("https://BQScanner") ||
               content.startsWith("BQScanner://");
    }

    private boolean isValidUrl(String url) {
        try {
            Uri.parse(url);
            return url.startsWith("http://") || url.startsWith("https://");
        } catch (Exception e) {
            return false;
        }
    }

    public void setOnDialogActionListener(OnDialogActionListener listener) {
        this.listener = listener;
    }
}

