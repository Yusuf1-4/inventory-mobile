package com.inventory.mobile.model;

import com.google.gson.annotations.SerializedName;

public class ItemModel {
    @SerializedName("id")
    private int id;

    @SerializedName("code")
    private String code;

    @SerializedName("name")
    private String name;

    @SerializedName("unit")
    private String unit;

    public int    getId()   { return id;   }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getUnit() { return unit; }
}
