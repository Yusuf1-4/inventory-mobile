package com.inventory.mobile.model;

import com.google.gson.annotations.SerializedName;

public class TunnelResponse {
    @SerializedName("tunnel")
    private String tunnel;

    public String getTunnel() { return tunnel; }
}
