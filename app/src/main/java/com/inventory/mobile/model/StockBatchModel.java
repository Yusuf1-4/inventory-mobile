package com.inventory.mobile.model;

import com.google.gson.annotations.SerializedName;

public class StockBatchModel {
    @SerializedName("id")
    private long id;

    @SerializedName("batch_number")
    private String batchNumber;

    @SerializedName("lot_number")
    private String lotNumber;

    @SerializedName("expiry_date")
    private String expiryDate;

    @SerializedName("status")
    private String status;

    @SerializedName("tunnel")
    private String tunnel;

    @SerializedName("item")
    private ItemModel item;

    public long       getId()          { return id;          }
    public String     getBatchNumber() { return batchNumber; }
    public String     getLotNumber()   { return lotNumber;   }
    public String     getExpiryDate()  { return expiryDate;  }
    public String     getStatus()      { return status;      }
    public String     getTunnel()      { return tunnel;      }
    public ItemModel  getItem()        { return item;        }

    public void setTunnel(String tunnel) { this.tunnel = tunnel; }
}
