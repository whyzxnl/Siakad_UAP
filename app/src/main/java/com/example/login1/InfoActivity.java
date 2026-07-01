package com.example.login1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class InfoActivity extends AppCompatActivity {

    private RecyclerView rvInfo;
    private ProgressBar progressBar;
    private InfoAdapter adapter;
    private List<InfoItem> infoList = new ArrayList<>();
    private androidx.swiperefreshlayout.widget.SwipeRefreshLayout swipeRefreshLayout;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Info Kampus");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvInfo = findViewById(R.id.rv_info);
        progressBar = findViewById(R.id.progress_bar_info);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_info);
        tvEmpty = findViewById(R.id.tv_empty_info);
        Button btnWebsite = findViewById(R.id.btn_buka_website);

        rvInfo.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InfoAdapter(infoList);
        rvInfo.setAdapter(adapter);

        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::loadInfoData);
        }

        btnWebsite.setOnClickListener(v -> {
            String url = "https://aisyah.ac.id";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        });

        loadInfoData();
    }

    private void loadInfoData() {
        if (swipeRefreshLayout == null || !swipeRefreshLayout.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }
        String url = ApiConfig.BASE_URL + "get_informasi.php";

        android.content.SharedPreferences sp = getSharedPreferences("UserSession", android.content.Context.MODE_PRIVATE);
        final String npm = sp.getString("npm_aktif", "");
        final String token = sp.getString("token", "");

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String status = jsonResponse.getString("status");
                        if ("success".equals(status)) {
                            infoList.clear();
                            JSONArray arr = jsonResponse.getJSONArray("informasi");
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);
                                String judul = obj.getString("judul");
                                String kategori = "UMUM";
                                String judulLower = judul.toLowerCase();
                                if (judulLower.contains("uas") || judulLower.contains("uts") || judulLower.contains("ujian") || judulLower.contains("akademik") || judulLower.contains("kuliah")) {
                                    kategori = "AKADEMIK";
                                } else if (judulLower.contains("beasiswa") || judulLower.contains("ppa") || judulLower.contains("bantuan")) {
                                    kategori = "BEASISWA";
                                } else if (judulLower.contains("seminar") || judulLower.contains("workshop") || judulLower.contains("webinar") || judulLower.contains("event")) {
                                    kategori = "EVENT KAMPUS";
                                } else if (judulLower.contains("maintenance") || judulLower.contains("server") || judulLower.contains("siakad")) {
                                    kategori = "ADMINISTRASI";
                                }

                                infoList.add(new InfoItem(
                                        judul,
                                        obj.getString("konten"),
                                        obj.getString("tanggal"),
                                        kategori
                                ));
                            }
                            adapter.notifyDataSetChanged();
                            if (tvEmpty != null) {
                                tvEmpty.setVisibility(infoList.isEmpty() ? View.VISIBLE : View.GONE);
                            }
                        } else {
                            useFallbackData();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        useFallbackData();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                    Toast.makeText(InfoActivity.this, "Koneksi lambat. Menggunakan data lokal.", Toast.LENGTH_SHORT).show();
                    useFallbackData();
                }) {
            @Override
            protected java.util.Map<String, String> getParams() {
                java.util.Map<String, String> params = new java.util.HashMap<>();
                params.put("npm", npm);
                params.put("token", token);
                return params;
            }
        };

        MySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void useFallbackData() {
        infoList.clear();
        infoList.add(new InfoItem(
                "Jadwal Pelaksanaan Ujian Akhir Semester (UAS) Ganjil 2025/2026",
                "Diberitahukan kepada seluruh mahasiswa bahwa UAS akan dilaksanakan mulai tanggal 22 Desember 2025. Harap melunasi administrasi sebelum tanggal tersebut.",
                "16 Des 2025",
                "AKADEMIK"
        ));
        infoList.add(new InfoItem(
                "Pembukaan Pendaftaran Beasiswa PPA Tahun 2026",
                "Telah dibuka pendaftaran Beasiswa Peningkatan Prestasi Akademik (PPA). Syarat: IPK minimal 3.00 dan aktif organisasi.",
                "10 Des 2025",
                "BEASISWA"
        ));
        infoList.add(new InfoItem(
                "Seminar Nasional: Artificial Intelligence di Era 5.0",
                "Himpunan Mahasiswa TI mengundang seluruh mahasiswa untuk hadir di Auditorium Utama. Pembicara dari Google Indonesia.",
                "05 Des 2025",
                "EVENT KAMPUS"
        ));
        infoList.add(new InfoItem(
                "Maintenance Server Siakad",
                "Sistem Akademik akan dilakukan pemeliharaan pada hari Minggu pukul 00:00 - 06:00 WIB. Mohon maaf atas ketidaknyamanannya.",
                "01 Des 2025",
                "ADMINISTRASI"
        ));
        adapter.notifyDataSetChanged();
        if (tvEmpty != null) {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ────────────────────────────────────────────
    // INFO ITEM MODEL CLASS
    // ────────────────────────────────────────────
    public static class InfoItem {
        private String judul;
        private String konten;
        private String tanggal;
        private String kategori;

        public InfoItem(String judul, String konten, String tanggal, String kategori) {
            this.judul = judul;
            this.konten = konten;
            this.tanggal = tanggal;
            this.kategori = kategori;
        }

        public String getJudul() { return judul; }
        public String getKonten() { return konten; }
        public String getTanggal() { return tanggal; }
        public String getKategori() { return kategori; }
    }

    // ────────────────────────────────────────────
    // RECYCLERVIEW ADAPTER
    // ────────────────────────────────────────────
    private static class InfoAdapter extends RecyclerView.Adapter<InfoAdapter.ViewHolder> {
        private List<InfoItem> list;

        public InfoAdapter(List<InfoItem> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_info, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            InfoItem item = list.get(position);
            holder.tvJudul.setText(item.getJudul());
            holder.tvTanggal.setText(item.getTanggal());
            holder.tvKonten.setText(item.getKonten());
            holder.tvKategori.setText(item.getKategori());

            // Set badge background color based on category
            String cat = item.getKategori();
            if ("AKADEMIK".equals(cat)) {
                holder.tvKategori.setBackgroundColor(0xFFF44336); // Red
            } else if ("BEASISWA".equals(cat)) {
                holder.tvKategori.setBackgroundColor(0xFF4CAF50); // Green
            } else if ("EVENT KAMPUS".equals(cat)) {
                holder.tvKategori.setBackgroundColor(0xFF2196F3); // Blue
            } else if ("ADMINISTRASI".equals(cat)) {
                holder.tvKategori.setBackgroundColor(0xFFFF9800); // Orange
            } else {
                holder.tvKategori.setBackgroundColor(0xFF9C27B0); // Purple default
            }
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvJudul, tvTanggal, tvKonten, tvKategori;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvJudul = itemView.findViewById(R.id.tv_judul_info);
                tvTanggal = itemView.findViewById(R.id.tv_tanggal_info);
                tvKonten = itemView.findViewById(R.id.tv_konten_info);
                tvKategori = itemView.findViewById(R.id.tv_kategori_info);
            }
        }
    }
}