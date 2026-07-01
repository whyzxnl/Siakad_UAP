package com.example.login1;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import android.content.Intent;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText etEmailReset;
    Button btnSendReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmailReset = findViewById(R.id.et_email_reset);
        btnSendReset = findViewById(R.id.btn_send_reset);

        btnSendReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String emailOrNpm = etEmailReset.getText().toString().trim();

                if (emailOrNpm.isEmpty()) {
                    Toast.makeText(ForgotPasswordActivity.this, "Silakan masukkan email atau NPM Anda", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Panggil API Lupa Password
                String url = ApiConfig.BASE_URL + "forgot_password.php";
                RequestQueue queue = Volley.newRequestQueue(ForgotPasswordActivity.this);

                StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                        response -> {
                            try {
                                JSONObject jsonResponse = new JSONObject(response);
                                String status = jsonResponse.getString("status");
                                String message = jsonResponse.getString("message");

                                if ("success".equals(status)) {
                                    String passwordHint = jsonResponse.getString("password_hint");
                                    // Tampilkan pesan sukses dan petunjuk password saat pengujian lokal
                                    Toast.makeText(ForgotPasswordActivity.this, message + "\n(" + passwordHint + ")", Toast.LENGTH_LONG).show();
                                    finish();
                                } else {
                                    Toast.makeText(ForgotPasswordActivity.this, message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                                Toast.makeText(ForgotPasswordActivity.this, "Gagal memproses respons server.", Toast.LENGTH_SHORT).show();
                            }
                        },
                        error -> {
                            Toast.makeText(ForgotPasswordActivity.this, "Koneksi ke server gagal! Pastikan IP PC Anda benar.", Toast.LENGTH_LONG).show();
                        }) {
                    @Override
                    protected Map<String, String> getParams() {
                        Map<String, String> params = new HashMap<>();
                        params.put("email_or_npm", emailOrNpm);
                        return params;
                    }
                };

                queue.add(stringRequest);
            }
        });
    }
}