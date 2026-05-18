package com.inventory.mobile.util;

import android.content.Intent;
import android.content.IntentFilter;

/**
 * Helper for receiving scan results from industrial PDA scanners via Android Intent broadcast.
 *
 * Tested compatible with:
 *  - Urovo i2 / i6300 / DT50  (BARCODE_DECODING_DATA byte-array or barcode_string)
 *  - Newland                   (nlscan.action.SCANNER_RESULT → SCAN_BARCODE1)
 *  - Zebra DataWedge           (com.symbol.datawedge.api.ACTION_BARCODE_DATA → data_string)
 *  - Honeywell                 (com.honeywell.aidc.action.ACTION_BARCODE_DATA → data)
 *  - Generic keyboard-wedge    (data types into a focused EditText automatically)
 */
public class ScanHelper {

    private ScanHelper() {}

    /** Build an IntentFilter that catches scan broadcasts from all common PDA brands. */
    public static IntentFilter buildScanFilter() {
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.DECODE_DATA");            // Urovo i2 primary
        filter.addAction("com.urovo.scanner.action.SCAN");                // Urovo alternate
        filter.addAction("com.urovo.i9000s.action.SCANRESULT");           // Urovo i9000s
        filter.addAction("nlscan.action.SCANNER_RESULT");                 // Newland
        filter.addAction("scan.rcv.message");                             // some generic brands
        filter.addAction("com.symbol.datawedge.api.ACTION_BARCODE_DATA"); // Zebra DataWedge
        filter.addAction("com.honeywell.aidc.action.ACTION_BARCODE_DATA");// Honeywell
        filter.addAction("device.scan.result");                           // various OEM
        return filter;
    }

    /**
     * Extract the barcode string from a PDA scan broadcast Intent.
     * Tries all known extra-key names across brands.
     *
     * @return the barcode string, or null if not found
     */
    public static String extractBarcode(Intent intent) {
        if (intent == null) return null;

        // ── Urovo i2: scanner puts data in a byte array ──────────────────────
        byte[] bytes = intent.getByteArrayExtra("BARCODE_DECODING_DATA");
        if (bytes != null && bytes.length > 0) {
            return new String(bytes).trim();
        }

        // ── Try all known String extra keys across brands ─────────────────────
        String[] stringKeys = {
            "barcode_string",                       // Urovo (some firmware)
            "BARCODE_STRING",
            "SCAN_BARCODE1",                        // Honeywell / Newland
            "com.symbol.datawedge.data_string",     // Zebra DataWedge
            "SCAN_RESULT",
            "barcode_value",
            "scannerdata",
            "barcodeData",
            "DATA_STRING_TAG",
            "scan_result",
            "barcode",
        };
        for (String key : stringKeys) {
            String val = intent.getStringExtra(key);
            if (val != null && !val.trim().isEmpty()) {
                return val.trim();
            }
        }

        return null;
    }
}
