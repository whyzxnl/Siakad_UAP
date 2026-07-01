package com.example.login1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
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

public class MateriActivity extends AppCompatActivity {

    private RecyclerView rvMateri;
    private ProgressBar progressBar;
    private MateriAdapter adapter;
    private List<Materi> materiList = new ArrayList<>();
    private androidx.swiperefreshlayout.widget.SwipeRefreshLayout swipeRefreshLayout;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_materi);

        rvMateri = findViewById(R.id.rv_materi);
        progressBar = findViewById(R.id.progress_bar_materi);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_materi);
        tvEmpty = findViewById(R.id.tv_empty_materi);

        rvMateri.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MateriAdapter(materiList);
        rvMateri.setAdapter(adapter);

        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::loadMateriData);
        }

        loadMateriData();
    }

    private void loadMateriData() {
        if (swipeRefreshLayout == null || !swipeRefreshLayout.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }
        String url = ApiConfig.BASE_URL + "get_materi.php";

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
                            materiList.clear();
                            JSONArray arr = jsonResponse.getJSONArray("materi");
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);
                                materiList.add(new Materi(
                                        obj.getString("judul_materi"),
                                        obj.getString("mata_kuliah"),
                                        obj.getString("link_download")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                            if (tvEmpty != null) {
                                tvEmpty.setVisibility(materiList.isEmpty() ? View.VISIBLE : View.GONE);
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
                    Toast.makeText(MateriActivity.this, "Koneksi lambat. Menggunakan data lokal.", Toast.LENGTH_SHORT).show();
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
        materiList.clear();
        materiList.add(new Materi("Modul: Framework Laravel", "Pemrograman Web", "https://laravel.com/docs"));
        materiList.add(new Materi("Video: Big Data & IoT", "Kecerdasan Digital", "https://www.oracle.com/id/internet-of-things/what-is-iot/"));
        materiList.add(new Materi("Slide: Black Box Testing", "RPL: Implementasi PL", "https://www.geeksforgeeks.org/black-box-testing-software-testing/"));
        materiList.add(new Materi("Praktikum: Layouting XML", "Mobile Programming 1", "https://developer.android.com/guide/topics/ui/declaring-layout?hl=id"));
        materiList.add(new Materi("PDF: Algoritma RSA & AES", "Kriptografi", "https://en.wikipedia.org/wiki/Advanced_Encryption_Standard"));
        materiList.add(new Materi("Tugas: Business Model Canvas", "Kewirausahaan", "https://www.strategyzer.com/library/the-business-model-canvas"));
        materiList.add(new Materi("Materi: Forward & Backward Chaining", "Expert System", "https://www.geeksforgeeks.org/difference-between-backward-and-forward-chaining/"));
        adapter.notifyDataSetChanged();
        if (tvEmpty != null) {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void bukaLink(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuka link materi.", Toast.LENGTH_SHORT).show();
        }
    }

    // ────────────────────────────────────────────
    // MATERI MODEL CLASS
    // ────────────────────────────────────────────
    public static class Materi {
        private String judul;
        private String matkul;
        private String link;

        public Materi(String judul, String matkul, String link) {
            this.judul = judul;
            this.matkul = matkul;
            this.link = link;
        }

        public String getJudul() { return judul; }
        public String getMatkul() { return matkul; }
        public String getLink() { return link; }
    }

    // ────────────────────────────────────────────
    // RECYCLERVIEW ADAPTER
    // ────────────────────────────────────────────
    private class MateriAdapter extends RecyclerView.Adapter<MateriAdapter.ViewHolder> {
        private List<Materi> list;

        public MateriAdapter(List<Materi> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_materi, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Materi m = list.get(position);
            holder.tvMatkul.setText(m.getMatkul());
            holder.tvJudul.setText(m.getJudul());
            holder.btnBuka.setOnClickListener(v -> bukaLink(m.getLink()));
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvMatkul, tvJudul;
            Button btnBuka;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvMatkul = itemView.findViewById(R.id.tv_matkul_materi);
                tvJudul = itemView.findViewById(R.id.tv_judul_materi);
                btnBuka = itemView.findViewById(R.id.btn_buka_materi);
            }
        }
    }
}