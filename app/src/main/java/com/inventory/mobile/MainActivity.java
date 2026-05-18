package com.inventory.mobile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.inventory.mobile.api.ApiClient;
import com.inventory.mobile.util.ScanHelper;
import com.inventory.mobile.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private SessionManager    sessionManager;
    private BroadcastReceiver pdaScanReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            goToLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText("Welcome, " + sessionManager.getUserName());

        TextView tvRole = findViewById(R.id.tvRole);
        String role = sessionManager.getUserRole();
        tvRole.setText(role != null ? role.substring(0, 1).toUpperCase() + role.substring(1) : "");

        CardView cardScan = findViewById(R.id.cardScanQr);
        cardScan.setOnClickListener(v -> launchScanner());
    }

    private void launchScanner() {
        new IntentIntegrator(this)
                .setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
                .setPrompt(getString(R.string.scan_prompt))
                .setCameraId(0)
                .setBeepEnabled(true)
                .setBarcodeImageEnabled(false)
                .initiateScan();
    }

    // ── PDA hardware scanner support ──────────────────────────────────────────

    @Override
    protected void onResume() {
        super.onResume();
        registerPdaScanner();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterPdaScanner();
    }

    private void registerPdaScanner() {
        pdaScanReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String barcode = ScanHelper.extractBarcode(intent);
                if (barcode != null && !barcode.isEmpty()) {
                    openScanResult(barcode);
                }
            }
        };
        registerReceiver(pdaScanReceiver, ScanHelper.buildScanFilter());
    }

    private void unregisterPdaScanner() {
        if (pdaScanReceiver != null) {
            try { unregisterReceiver(pdaScanReceiver); } catch (Exception ignored) {}
            pdaScanReceiver = null;
        }
    }

    private void openScanResult(String batchNumber) {
        Intent intent = new Intent(this, ScanResultActivity.class);
        intent.putExtra(ScanResultActivity.EXTRA_BATCH_NUMBER, batchNumber);
        startActivity(intent);
    }

    /**
     * Consume PDA trigger key-down events so they never reach the View hierarchy
     * (which would start the ZXing camera).  The actual barcode arrives via
     * the BroadcastReceiver registered in onResume().
     *
     * Known codes:
     *   27  = KEYCODE_CAMERA      (Urovo i2 default trigger mapping)
     *  520  = Urovo left trigger   (device-specific)
     *  521  = Urovo right trigger  (device-specific)
     *  119  = KEYCODE_FUNCTION     (some firmware)
     */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_CAMERA
                || keyCode == KeyEvent.KEYCODE_FUNCTION
                || keyCode == 520
                || keyCode == 521) {
            return true; // consumed — BroadcastReceiver handles the result
        }
        return super.onKeyDown(keyCode, event);
    }

    // ── Camera (ZXing) scanner fallback ──────────────────────────────────────

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            String content = result.getContents();
            if (content != null && !content.isEmpty()) {
                Intent intent = new Intent(this, ScanResultActivity.class);
                intent.putExtra(ScanResultActivity.EXTRA_BATCH_NUMBER, content);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            confirmLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> doLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void doLogout() {
        // Fire-and-forget API logout to revoke the token server-side
        ApiClient.create(this).logout().enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> response) {}
            @Override public void onFailure(Call<Void> call, Throwable t) {}
        });
        sessionManager.clearSession();
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
