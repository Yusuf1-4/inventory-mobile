package com.inventory.mobile.api;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.inventory.mobile.AppConfig;
import com.inventory.mobile.util.SessionManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    /**
     * Create an authenticated ApiService using the stored token from SharedPreferences.
     */
    public static ApiService create(Context context) {
        SessionManager sm = new SessionManager(context);
        return buildService(sm.getToken());
    }

    /**
     * Create an ApiService with an explicit token (pass null for unauthenticated requests).
     */
    public static ApiService create(String token) {
        return buildService(token);
    }

    private static ApiService buildService(String token) {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request.Builder builder = chain.request().newBuilder()
                            .header("Accept", "application/json");
                    if (token != null && !token.isEmpty()) {
                        builder.header("Authorization", "Bearer " + token);
                    }
                    return chain.proceed(builder.build());
                })
                .addInterceptor(logging)
                .build();

        // Use serializeNulls so that tunnel:null is sent correctly when clearing
        Gson gson = new GsonBuilder()
                .serializeNulls()
                .create();

        return new Retrofit.Builder()
                .baseUrl(AppConfig.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(ApiService.class);
    }
}
