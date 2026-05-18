package com.inventory.mobile;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import org.json.JSONObject;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.inventory.mobile.api.ApiClient;
import com.inventory.mobile.model.LoginRequest;
import com.inventory.mobile.model.LoginResponse;
import com.inventory.mobile.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private Button            btnLogin;
    private ProgressBar       progressBar;
    private SessionManager    sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        // Skip login if already authenticated
        if (sessionManager.isLoggedIn()) {
            goToMain();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail      = findViewById(R.id.etEmail);
        etPassword   = findViewById(R.id.etPassword);
        btnLogin     = findViewById(R.id.btnLogin);
        progressBar  = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String email    = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        setLoading(true);

        ApiClient.create((String) null)
                .login(new LoginRequest(email, password))
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        setLoading(false);
                        if (response.isSuccessful() && response.body() != null) {
                            LoginResponse body = response.body();
                            sessionManager.saveSession(
                                    body.getToken(),
                                    body.getUser().getName(),
                                    body.getUser().getEmail(),
                                    body.getUser().getRole()
                            );
                            goToMain();
                        } else {
                            showServerError(response.code(), response.errorBody());
                        }
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        setLoading(false);
                        Toast.makeText(LoginActivity.this,
                                "Connection error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    /** Parse the server error body and toast a meaningful message instead of a generic one. */
    private void showServerError(int httpCode, okhttp3.ResponseBody errorBody) {
        String msg = "HTTP " + httpCode;
        try {
            if (errorBody != null) {
                String raw = errorBody.string();
                Log.e("LoginActivity", "Server error " + httpCode + ": " + raw);
                JSONObject json = new JSONObject(raw);
                if (json.has("message")) {
                    msg = json.getString("message");
                } else if (json.has("errors")) {
                    // Laravel 422 validation errors
                    JSONObject errors = json.getJSONObject("errors");
                    String first = errors.keys().hasNext()
                            ? errors.getJSONArray(errors.keys().next()).getString(0)
                            : raw;
                    msg = first;
                } else {
                    msg = "HTTP " + httpCode + ": " + raw;
                }
            }
        } catch (Exception e) {
            Log.e("LoginActivity", "Could not parse error body", e);
        }
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }

    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
