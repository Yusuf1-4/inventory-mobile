package com.inventory.mobile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.KeyEvent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.inventory.mobile.api.ApiClient;
import com.inventory.mobile.api.ApiService;
import com.inventory.mobile.model.StockBatchModel;
import com.inventory.mobile.model.TunnelRequest;
import com.inventory.mobile.model.TunnelResponse;
import com.inventory.mobile.util.ScanHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScanResultActivity extends AppCompatActivity {

    public static final String EXTRA_BATCH_NUMBER = "batch_number";

    private TextView    tvBatchNumber, tvItemName, tvItemCode;
    private TextView    tvLotNumber, tvExpiryDate, tvStatus, tvCurrentTunnel;
    private Button      btnTunnelA, btnTunnelB, btnTunnelC, btnTunnelClear;
    private Button      btnSave, btnScanAnother;
    private ProgressBar progressBar;
    private CardView    layoutContent;

    private ApiService        apiService;
    private StockBatchModel   currentBatch;
    private String            selectedTunnel; // "A", "B", "C", or null
    private BroadcastReceiver pdaScanReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_result);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Batch Details");
        }

        initViews();

        apiService = ApiClient.create(this);

        String batchNumber = getIntent().getStringExtra(EXTRA_BATCH_NUMBER);
        if (batchNumber != null) {
            loadBatch(batchNumber);
        } else {
            finish();
        }
    }

    private void initViews() {
        progressBar    = findViewById(R.id.progressBar);
        layoutContent  = findViewById(R.id.layoutContent);

        tvBatchNumber  = findViewById(R.id.tvBatchNumber);
        tvItemName     = findViewById(R.id.tvItemName);
        tvItemCode     = findViewById(R.id.tvItemCode);
        tvLotNumber    = findViewById(R.id.tvLotNumber);
        tvExpiryDate   = findViewById(R.id.tvExpiryDate);
        tvStatus       = findViewById(R.id.tvStatus);
        tvCurrentTunnel = findViewById(R.id.tvCurrentTunnel);

        btnTunnelA     = findViewById(R.id.btnTunnelA);
        btnTunnelB     = findViewById(R.id.btnTunnelB);
        btnTunnelC     = findViewById(R.id.btnTunnelC);
        btnTunnelClear = findViewById(R.id.btnTunnelClear);
        btnSave        = findViewById(R.id.btnSave);
        btnScanAnother = findViewById(R.id.btnScanAnother);

        btnTunnelA.setOnClickListener(v -> selectTunnel("A"));
        btnTunnelB.setOnClickListener(v -> selectTunnel("B"));
        btnTunnelC.setOnClickListener(v -> selectTunnel("C"));
        btnTunnelClear.setOnClickListener(v -> selectTunnel(null));
        btnSave.setOnClickListener(v -> saveTunnel());
        btnScanAnother.setOnClickListener(v -> finish());
    }

    private void loadBatch(String batchNumber) {
        progressBar.setVisibility(View.VISIBLE);
        layoutContent.setVisibility(View.GONE);

        apiService.scanBatch(batchNumber).enqueue(new Callback<StockBatchModel>() {
            @Override
            public void onResponse(Call<StockBatchModel> call, Response<StockBatchModel> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    currentBatch = response.body();
                    displayBatch(currentBatch);
                    layoutContent.setVisibility(View.VISIBLE);
                } else if (response.code() == 404) {
                    Toast.makeText(ScanResultActivity.this,
                            "Batch not found for scanned QR", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(ScanResultActivity.this,
                            "Error loading batch (HTTP " + response.code() + ")", Toast.LENGTH_LONG).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<StockBatchModel> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ScanResultActivity.this,
                        "Connection error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void displayBatch(StockBatchModel batch) {
        tvBatchNumber.setText(batch.getBatchNumber());
        tvLotNumber.setText(batch.getLotNumber() != null ? batch.getLotNumber() : "—");
        tvExpiryDate.setText(batch.getExpiryDate() != null ? batch.getExpiryDate() : "—");

        if (batch.getStatus() != null) {
            String status = batch.getStatus();
            tvStatus.setText(status.toUpperCase());
            if ("available".equals(status)) {
                tvStatus.setTextColor(getResources().getColor(R.color.status_available, getTheme()));
            } else {
                tvStatus.setTextColor(getResources().getColor(R.color.status_issued, getTheme()));
            }
        }

        if (batch.getItem() != null) {
            tvItemName.setText(batch.getItem().getName());
            tvItemCode.setText(batch.getItem().getCode());
        }

        selectedTunnel = batch.getTunnel();
        updateTunnelButtons();
    }

    private void selectTunnel(String tunnel) {
        selectedTunnel = tunnel;
        updateTunnelButtons();
    }

    private void updateTunnelButtons() {
        applyTunnelStyle(btnTunnelA, "A".equals(selectedTunnel));
        applyTunnelStyle(btnTunnelB, "B".equals(selectedTunnel));
        applyTunnelStyle(btnTunnelC, "C".equals(selectedTunnel));

        tvCurrentTunnel.setText(selectedTunnel != null
                ? "Tunnel " + selectedTunnel
                : getString(R.string.not_assigned));
    }

    private void applyTunnelStyle(Button btn, boolean active) {
        if (active) {
            btn.setBackgroundColor(getResources().getColor(R.color.primary, getTheme()));
            btn.setTextColor(Color.WHITE);
        } else {
            btn.setBackgroundColor(getResources().getColor(R.color.tunnel_inactive_bg, getTheme()));
            btn.setTextColor(getResources().getColor(R.color.tunnel_inactive_text, getTheme()));
        }
    }

    private void saveTunnel() {
        if (currentBatch == null) return;

        btnSave.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        apiService.updateTunnel(currentBatch.getId(), new TunnelRequest(selectedTunnel))
                .enqueue(new Callback<TunnelResponse>() {
                    @Override
                    public void onResponse(Call<TunnelResponse> call, Response<TunnelResponse> response) {
                        progressBar.setVisibility(View.GONE);
                        btnSave.setEnabled(true);
                        if (response.isSuccessful()) {
                            String msg = selectedTunnel != null
                                    ? "Saved: Tunnel " + selectedTunnel
                                    : "Tunnel cleared";
                            Toast.makeText(ScanResultActivity.this, msg, Toast.LENGTH_SHORT).show();
                            currentBatch.setTunnel(selectedTunnel);
                        } else {
                            Toast.makeText(ScanResultActivity.this,
                                    "Failed to save tunnel", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<TunnelResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        btnSave.setEnabled(true);
                        Toast.makeText(ScanResultActivity.this,
                                "Connection error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /**
     * Consume PDA trigger key events on this screen too.
     * The scan result arrives via the BroadcastReceiver in onResume.
     */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_CAMERA
                || keyCode == KeyEvent.KEYCODE_FUNCTION
                || keyCode == 520
                || keyCode == 521) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    // ── PDA hardware scanner support ──────────────────────────────────────────
    // Pressing the physical scan button on the PDA while on this screen
    // will automatically load the newly scanned batch.

    @Override
    protected void onResume() {
        super.onResume();
        pdaScanReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String barcode = ScanHelper.extractBarcode(intent);
                if (barcode != null && !barcode.isEmpty()) {
                    // Load the new batch directly in this screen
                    loadBatch(barcode);
                }
            }
        };
        registerReceiver(pdaScanReceiver, ScanHelper.buildScanFilter());
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (pdaScanReceiver != null) {
            try { unregisterReceiver(pdaScanReceiver); } catch (Exception ignored) {}
            pdaScanReceiver = null;
        }
    }
}
