package com.example.wifishare;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.net.Uri;
import android.app.DownloadManager;
import android.content.Context;
import android.os.Environment;
import android.widget.*;
import android.graphics.Color;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class MainActivity extends Activity {
    private WebView web;
    private EditText address;
    private static final int PICK = 42;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(14,14,14,6);
        root.setBackgroundColor(Color.rgb(243,245,248));
        address = new EditText(this); address.setSingleLine(true);
        address.setHint("PC address or scan Windows QR code"); address.setText("http://"); root.addView(address);
        LinearLayout buttons = new LinearLayout(this);
        Button scan = new Button(this); scan.setText("Scan PC QR Code"); buttons.addView(scan, new LinearLayout.LayoutParams(0,-2,1));
        Button connect = new Button(this); connect.setText("Connect"); buttons.addView(connect, new LinearLayout.LayoutParams(0,-2,1)); root.addView(buttons);
        web = new WebView(this); WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true); settings.setDomStorageEnabled(true); settings.setAllowFileAccess(false); settings.setAllowContentAccess(true);
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                try { startActivityForResult(params.createIntent(), PICK); return true; }
                catch (Exception e) { callback.onReceiveValue(null); return false; }
            }
        });
        web.setDownloadListener((url, ua, cd, mime, len) -> {
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(url,cd,mime));
            req.setAllowedOverMetered(true); ((DownloadManager)getSystemService(Context.DOWNLOAD_SERVICE)).enqueue(req);
        });
        scan.setOnClickListener(v -> {
            IntentIntegrator i = new IntentIntegrator(this); i.setPrompt("Scan the QR code shown in WiFi Share on Windows");
            i.setBeepEnabled(true); i.setOrientationLocked(false); i.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE); i.initiateScan();
        });
        connect.setOnClickListener(v -> loadAddress(address.getText().toString().trim()));
        root.addView(web, new LinearLayout.LayoutParams(-1,0,1)); setContentView(root);
    }
    private void loadAddress(String value) {
        if (!value.startsWith("http://") && !value.startsWith("https://")) value = "http://" + value;
        if (!(value.startsWith("http://") || value.startsWith("https://"))) { Toast.makeText(this,"Invalid PC address",Toast.LENGTH_SHORT).show(); return; }
        address.setText(value); web.loadUrl(value);
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        IntentResult scan = IntentIntegrator.parseActivityResult(requestCode,resultCode,data);
        if (scan != null) {
            if (scan.getContents() != null) {
                String value = scan.getContents().trim();
                if (value.startsWith("http://") || value.startsWith("https://")) loadAddress(value);
                else Toast.makeText(this,"Not a WiFi Share QR code",Toast.LENGTH_LONG).show();
            }
            return;
        }
        super.onActivityResult(requestCode,resultCode,data);
    }
    @Override public void onBackPressed() { if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed(); }
}
