package com.example.login1;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.graphics.Typeface;

import android.content.Context;
import android.content.SharedPreferences;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AbsensiActivity extends AppCompatActivity {

    Spinner spinnerJadwal;
    RadioGroup rgStatus;
    Button btnKirim;
    TextView tvRiwayat;
    LinearLayout layoutRiwayatContainer;
    ProgressBar progressBar;
    androidx.swiperefreshlayout.widget.SwipeRefreshLayout swipeRefreshLayout;
    
    String npmAktif = "";
    String sessionToken = "";
    
    ArrayList<String> daftarJadwal;
    ArrayAdapter<String> spinnerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_absensi);

        // Ambil NPM Aktif dan Token dari Session
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        npmAktif = sharedPreferences.getString("npm_aktif", "");
        sessionToken = sharedPreferences.getString("token", "");

        // 1. Inisialisasi View
        spinnerJadwal = findViewById(R.id.spinner_jadwal_absensi);
        rgStatus = findViewById(R.id.rg_status_kehadiran);
        btnKirim = findViewById(R.id.btn_kirim_absensi);
        tvRiwayat = findViewById(R.id.tv_riwayat_absen);
        layoutRiwayatContainer = findViewById(R.id.layout_riwayat_container);
        progressBar = findViewById(R.id.progress_bar_absensi);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_absensi);

        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(() -> {
                loadDynamicSchedule();
                loadRiwayatAbsen();
            });
        }

        // 2. Setup Spinner with ArrayList
        daftarJadwal = new ArrayList<>();
        spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                daftarJadwal
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerJadwal.setAdapter(spinnerAdapter);

        // Load dynamic schedules (with fallback)
        loadDynamicSchedule();

        // Load riwayat absen dari database
        loadRiwayatAbsen();

        // 3. Logika Tombol Kirim
        btnKirim.setOnClickListener(v -> {
            // Ambil Jadwal yang dipilih
            int posisiDipilih = spinnerJadwal.getSelectedItemPosition();
            if (posisiDipilih == 0 || daftarJadwal.isEmpty()) {
                Toast.makeText(this, "Mohon pilih jadwal kuliah terlebih dahulu!", Toast.LENGTH_SHORT).show();
                return;
            }
            
            String selectedItem = daftarJadwal.get(posisiDipilih);
            // Extract the course name part before " ("
            String jadwalDipilih = selectedItem.split("\\(")[0].trim();

            // Ambil Status Kehadiran (Radio Button)
            int selectedId = rgStatus.getCheckedRadioButtonId();
            RadioButton radioDipilih = findViewById(selectedId);
            String status = radioDipilih.getText().toString();

            // Ambil Jam Sekarang
            String waktuSekarang = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date());

            // Kirim data absensi
            kirimAbsensi(jadwalDipilih, status, waktuSekarang);
        });
    }

    private void loadDynamicSchedule() {
        if (npmAktif.isEmpty() || sessionToken.isEmpty()) {
            setupFallbackJadwal();
            if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
            return;
        }

        if (swipeRefreshLayout == null || !swipeRefreshLayout.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }
        String url = ApiConfig.BASE_URL + "get_schedule.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String status = jsonResponse.getString("status");

                        if ("success".equals(status)) {
                            daftarJadwal.clear();
                            daftarJadwal.add("-- Pilih Mata Kuliah --");
                            org.json.JSONArray scheduleArray = jsonResponse.getJSONArray("schedule");
                            for (int i = 0; i < scheduleArray.length(); i++) {
                                JSONObject s = scheduleArray.getJSONObject(i);
                                String matkul = s.getString("mata_kuliah");
                                String hari = s.getString("hari");
                                String waktu = s.getString("waktu");
                                daftarJadwal.add(matkul + " (" + hari + ", " + waktu + ")");
                            }
                            spinnerAdapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(AbsensiActivity.this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                            setupFallbackJadwal();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        setupFallbackJadwal();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                    Toast.makeText(AbsensiActivity.this, "Koneksi lambat. Menggunakan jadwal lokal.", Toast.LENGTH_SHORT).show();
                    setupFallbackJadwal();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("npm", npmAktif);
                params.put("token", sessionToken);
                return params;
            }
        };

        MySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void setupFallbackJadwal() {
        daftarJadwal.clear();
        daftarJadwal.add("-- Pilih Mata Kuliah --");
        daftarJadwal.add("Pemrograman Web (Senin, 08:00)");
        daftarJadwal.add("Kecerdasan Digital (Senin, 13:00)");
        daftarJadwal.add("RPL: Implementasi Dan Pengujian PL (Selasa, 08:00)");
        daftarJadwal.add("Mobile Programing 1 (selasa, 10:00)");
        daftarJadwal.add("Kriprografi (Rabu, 09:00)");
        daftarJadwal.add("Kewirausahaan (Kamis, 13:00)");
        daftarJadwal.add("Expert System (Jumat, 09:00)");
        spinnerAdapter.notifyDataSetChanged();
    }

    private void loadRiwayatAbsen() {
        if (npmAktif.isEmpty() || sessionToken.isEmpty()) {
            if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
            return;
        }

        String url = ApiConfig.BASE_URL + "get_riwayat_absen.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String status = jsonResponse.getString("status");

                        if ("success".equals(status)) {
                            boolean hasData = jsonResponse.getBoolean("has_data");
                            if (hasData) {
                                org.json.JSONArray arr = jsonResponse.getJSONArray("riwayat");
                                if (layoutRiwayatContainer != null) {
                                    layoutRiwayatContainer.removeAllViews();
                                    for (int i = 0; i < arr.length(); i++) {
                                        JSONObject riwayat = arr.getJSONObject(i);
                                        String matkul = riwayat.getString("mata_kuliah");
                                        String statusAbsen = riwayat.getString("status");
                                        String waktu = riwayat.getString("waktu");
                                        buildRiwayatRow(layoutRiwayatContainer, matkul, statusAbsen, waktu);
                                    }
                                }
                            } else {
                                showNoRiwayatText();
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        showNoRiwayatText();
                    }
                },
                error -> {
                    if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                    showNoRiwayatText();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("npm", npmAktif);
                params.put("token", sessionToken);
                return params;
            }
        };

        MySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void showNoRiwayatText() {
        if (layoutRiwayatContainer != null) {
            layoutRiwayatContainer.removeAllViews();
            TextView tv = new TextView(this);
            tv.setText("Belum ada riwayat absensi.");
            tv.setTextColor(getResources().getColor(R.color.text_secondary));
            tv.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
            layoutRiwayatContainer.addView(tv);
        }
    }

    private void buildRiwayatRow(LinearLayout parent, String matkul, String status, String waktu) {
        if (parent == null) return;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
        row.setBackgroundColor(Color.TRANSPARENT);

        TextView tvMatkul = new TextView(this);
        tvMatkul.setText("🗓️ " + matkul);
        tvMatkul.setTextColor(getResources().getColor(R.color.text_primary));
        tvMatkul.setTextSize(14f);
        tvMatkul.setTypeface(null, Typeface.BOLD);

        LinearLayout rowDetails = new LinearLayout(this);
        rowDetails.setOrientation(LinearLayout.HORIZONTAL);
        rowDetails.setPadding(0, dpToPx(4), 0, 0);

        TextView tvStatus = new TextView(this);
        tvStatus.setText(status);
        tvStatus.setTextSize(12f);
        tvStatus.setTypeface(null, Typeface.BOLD);
        
        // Color coding status
        if ("Hadir".equalsIgnoreCase(status)) {
            tvStatus.setTextColor(0xFF4CAF50); // Green
        } else if ("Izin".equalsIgnoreCase(status)) {
            tvStatus.setTextColor(0xFFFFC107); // Yellow/Amber
        } else {
            tvStatus.setTextColor(0xFFF44336); // Red
        }

        TextView tvBullet = new TextView(this);
        tvBullet.setText("  •  ");
        tvBullet.setTextColor(getResources().getColor(R.color.text_secondary));
        tvBullet.setTextSize(12f);

        TextView tvWaktu = new TextView(this);
        tvWaktu.setText(waktu);
        tvWaktu.setTextColor(getResources().getColor(R.color.text_secondary));
        tvWaktu.setTextSize(12f);

        rowDetails.addView(tvStatus);
        rowDetails.addView(tvBullet);
        rowDetails.addView(tvWaktu);

        row.addView(tvMatkul);
        row.addView(rowDetails);

        parent.addView(row);

        // Divider
        View divider = new View(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1);
        divider.setLayoutParams(lp);
        divider.setBackgroundColor(getResources().getColor(R.color.divider_color));
        parent.addView(divider);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }

    private void kirimAbsensi(String mataKuliah, String statusAbsen, String waktu) {
        if (npmAktif.isEmpty() || sessionToken.isEmpty()) {
            Toast.makeText(this, "Sesi tidak valid. Harap login kembali.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.BASE_URL + "absen.php";
        progressBar.setVisibility(View.VISIBLE);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String status = jsonResponse.getString("status");
                        String message = jsonResponse.getString("message");

                        if ("success".equals(status)) {
                            Toast.makeText(AbsensiActivity.this, "Absensi Berhasil!", Toast.LENGTH_SHORT).show();
                            // Reload attendance history to show the newly added record instantly
                            loadRiwayatAbsen();
                        } else {
                            Toast.makeText(AbsensiActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(AbsensiActivity.this, "Gagal memproses respon server: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(AbsensiActivity.this, "Koneksi ke server gagal! Absen tidak tersimpan di database.", Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("npm", npmAktif);
                params.put("token", sessionToken);
                params.put("mata_kuliah", mataKuliah);
                params.put("status", statusAbsen);
                params.put("waktu", waktu);
                return params;
            }
        };

        MySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}