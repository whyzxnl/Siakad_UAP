package com.example.login1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    EditText etNpm, etPassword;
    Button btnLogin;
    TextView tvForgotPassword, tvRegister;
    ImageButton btnGoogle, btnFacebook, btnCameraVerify;

    private static final String CHANNEL_ID = "login_notification_channel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. BUAT CHANNEL NOTIFIKASI
        createNotificationChannel();

        // 2. [TAMBAHAN PENTING] MINTA IZIN NOTIFIKASI (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        etNpm = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        tvRegister = findViewById(R.id.tv_register);
        btnGoogle = findViewById(R.id.btn_google);
        btnFacebook = findViewById(R.id.btn_facebook);
        btnCameraVerify = findViewById(R.id.btn_camera_verify);

        btnLogin.setOnClickListener(v -> {
            String inputNpm = etNpm.getText().toString().trim();
            String inputPassword = etPassword.getText().toString().trim();

            if (inputNpm.isEmpty() || inputPassword.isEmpty()) {
                Toast.makeText(MainActivity.this, "Isi NPM dan Password dulu!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Panggil API Login
            String url = ApiConfig.BASE_URL + "login.php";

            StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                    response -> {
                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            String status = jsonResponse.getString("status");
                            String message = jsonResponse.getString("message");
                            String role   = jsonResponse.optString("role", "mahasiswa");

                            if ("success".equals(status)) {

                                // ─── ADMIN LOGIN ──────────────────────────────
                                if ("admin".equals(role)) {
                                    JSONObject adm = jsonResponse.getJSONObject("admin");
                                    SharedPreferences adminSp = getSharedPreferences("AdminSession", Context.MODE_PRIVATE);
                                    SharedPreferences.Editor editor = adminSp.edit();
                                    editor.putString("admin_id",   adm.getString("id"));
                                    editor.putString("admin_user", adm.getString("username"));
                                    editor.putString("admin_nama", adm.getString("nama"));
                                    editor.putString("token",      jsonResponse.getString("token"));
                                    editor.apply();

                                    Toast.makeText(MainActivity.this, "Login Admin Berhasil!", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(MainActivity.this, AdminActivity.class);
                                    startActivity(intent);
                                    finish();

                                // ─── MAHASISWA LOGIN ──────────────────────────
                                } else {
                                    JSONObject mhs = jsonResponse.getJSONObject("mahasiswa");
                                    SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
                                    SharedPreferences.Editor editor = sharedPreferences.edit();

                                    editor.putString("nama_lengkap",   mhs.getString("nama_lengkap"));
                                    editor.putString("npm_aktif",       mhs.getString("npm"));
                                    editor.putString("email_mhs",       mhs.optString("email", "-"));
                                    editor.putString("nomor_hp_mhs",    mhs.optString("nomor_hp", "-"));
                                    editor.putString("program_studi",   mhs.optString("program_studi", "-"));
                                    editor.putString("fakultas_mhs",    mhs.optString("fakultas", "-"));
                                    editor.putString("dosen_wali_mhs",  mhs.getString("dosen_wali"));
                                    editor.putString("semester_mhs",    mhs.optString("semester", "1"));
                                    editor.putString("foto_profil_mhs", mhs.optString("foto_profil", ""));
                                    editor.putString("token",           jsonResponse.getString("token"));
                                    editor.apply();

                                    // Kirim Notifikasi
                                    sendLoginNotification();

                                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                                    startActivity(intent);
                                    finish();
                                }

                            } else {
                                // Jika gagal login mahasiswa, coba login admin
                                tryAdminLogin(inputNpm, inputPassword);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(MainActivity.this, "Gagal memproses data server: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        Toast.makeText(MainActivity.this, "Koneksi ke server gagal! Pastikan IP PC Anda benar dan terhubung ke Wi-Fi yang sama.", Toast.LENGTH_LONG).show();
                    }) {
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("npm", inputNpm);
                    params.put("password", inputPassword);
                    return params;
                }
            };

            MySingleton.getInstance(MainActivity.this).addToRequestQueue(stringRequest);
        });

        tvRegister.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, RegisterActivity.class)));
        tvForgotPassword.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ForgotPasswordActivity.class)));
        btnGoogle.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://accounts.google.com/"))));
        btnFacebook.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.linkedin.com/login"))));
        btnCameraVerify.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, FaceVerificationActivity.class)));
    }

    // ────────────────────────────────────────────
    // FALLBACK: Coba login sebagai Admin
    // ────────────────────────────────────────────
    private void tryAdminLogin(String username, String password) {
        String url = ApiConfig.BASE_URL + "admin_login.php";

        StringRequest req = new StringRequest(Request.Method.POST, url,
            response -> {
                try {
                    JSONObject json = new JSONObject(response);
                    String status = json.getString("status");
                    if ("success".equals(status)) {
                        JSONObject adm = json.getJSONObject("admin");
                        SharedPreferences sp = getSharedPreferences("AdminSession", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = sp.edit();
                        editor.putString("admin_id",   adm.getString("id"));
                        editor.putString("admin_user", adm.getString("username"));
                        editor.putString("admin_nama", adm.getString("nama"));
                        editor.putString("token",      json.getString("token"));
                        editor.apply();

                        Toast.makeText(this, "Login Admin Berhasil!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, AdminActivity.class));
                        finish();
                    } else {
                        // Benar-benar salah
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            },
            error -> Toast.makeText(this, "Gagal terhubung ke server!", Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("username", username);
                p.put("password", password);
                return p;
            }
        };
        MySingleton.getInstance(this).addToRequestQueue(req);
    }


    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Ubah ke IMPORTANCE_HIGH agar muncul sebagai popup (heads-up notification)
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Notifikasi Login", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Channel untuk notifikasi login sukses");
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private void sendLoginNotification() {
        // Cek Izin (Wajib untuk Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return; // Jika izin tidak ada, berhenti di sini agar tidak crash
            }
        }

        Intent intent = new Intent(this, DashboardActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Login Berhasil")
                .setContentText("Selamat datang di Sistem Akademik")
                .setPriority(NotificationCompat.PRIORITY_HIGH) // Ubah ke HIGH
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat.from(this).notify(1, builder.build());
    }
}