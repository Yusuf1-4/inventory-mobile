package com.inventory.mobile.api;

import com.inventory.mobile.model.LoginRequest;
import com.inventory.mobile.model.LoginResponse;
import com.inventory.mobile.model.StockBatchModel;
import com.inventory.mobile.model.TunnelRequest;
import com.inventory.mobile.model.TunnelResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @POST("api/mobile/login")
    Call<LoginResponse> login(@Body LoginRequest body);

    @POST("api/mobile/logout")
    Call<Void> logout();

    /** Look up a stock batch by the batch_number encoded in the QR code. */
    @GET("api/mobile/stock-batches/scan")
    Call<StockBatchModel> scanBatch(@Query("batch_number") String batchNumber);

    /** Update the tunnel (A / B / C / null) for a given batch. */
    @PATCH("api/mobile/stock-batches/{id}/tunnel")
    Call<TunnelResponse> updateTunnel(@Path("id") long id, @Body TunnelRequest body);
}
