package com.inventory.mobile.model;

import com.google.gson.annotations.SerializedName;

public class TunnelRequest {
    @SerializedName("tunnel")
    private final String tunnel; // "A", "B", "C", or null to clear

    public TunnelRequest(String tunnel) {
        this.tunnel = tunnel;
    }
}
