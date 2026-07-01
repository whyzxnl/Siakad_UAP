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

public class RpsActivity extends AppCompatActivity {

    private RecyclerView rvRps;
    private ProgressBar progressBar;
    private RpsAdapter adapter;
    private List<RpsItem> rpsList = new ArrayList<>();
    private androidx.swiperefreshlayout.widget.SwipeRefreshLayout swipeRefreshLayout;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rps);

        rvRps = findViewById(R.id.rv_rps);
        progressBar = findViewById(R.id.progress_bar_rps);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_rps);
        tvEmpty = findViewById(R.id.tv_empty_rps);

        rvRps.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RpsAdapter(rpsList);
        rvRps.setAdapter(adapter);

        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::loadRpsData);
        }

        loadRpsData();
    }

    private void loadRpsData() {
        if (swipeRefreshLayout == null || !swipeRefreshLayout.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }
        String url = ApiConfig.BASE_URL + "get_rps.php";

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
                            rpsList.clear();
                            JSONArray arr = jsonResponse.getJSONArray("rps");
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);
                                rpsList.add(new RpsItem(
                                        obj.getString("mata_kuliah"),
                                        obj.getString("kode_matkul"),
                                        obj.getInt("sks"),
                                        obj.getString("dosen_pengampu"),
                                        obj.getString("link_dokumen")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                            if (tvEmpty != null) {
                                tvEmpty.setVisibility(rpsList.isEmpty() ? View.VISIBLE : View.GONE);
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
                    Toast.makeText(RpsActivity.this, "Koneksi lambat. Menggunakan data lokal.", Toast.LENGTH_SHORT).show();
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
        rpsList.clear();
        rpsList.add(new RpsItem("Pemrograman Web", "INF-301", 3, "Dr. Ir. Zulkifli, S.T., M.Kom", "https://laravel.com/docs"));
        rpsList.add(new RpsItem("Kecerdasan Digital", "INF-302", 3, "Tahta Herdian Andika, S.Kom., M.T.I", "https://www.oracle.com/id/internet-of-things/what-is-iot/"));
        rpsList.add(new RpsItem("RPL: Implementasi & Pengujian PL", "INF-303", 3, "Dr. Ir. Zulkifli, S.T., M.Kom", "https://www.geeksforgeeks.org/black-box-testing-software-testing/"));
        rpsList.add(new RpsItem("Mobile Programming 1", "INF-304", 3, "Ratnasari, S.Kom., M.Kom", "https://developer.android.com/guide/topics/ui/declaring-layout?hl=id"));
        rpsList.add(new RpsItem("Kriptografi", "INF-305", 3, "Tahta Herdian Andika, S.Kom., M.T.I", "https://en.wikipedia.org/wiki/Advanced_Encryption_Standard"));
        rpsList.add(new RpsItem("Kewirausahaan", "INF-306", 3, "Naufal Sinatria, S.A.B., M.M", "https://www.strategyzer.com/library/the-business-model-canvas"));
        rpsList.add(new RpsItem("Expert System", "INF-307", 3, "Dr. Sc. Ir. Agus Wantoro, S.Kom., M.Kom.", "https://www.geeksforgeeks.org/difference-between-backward-and-forward-chaining/"));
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
            Toast.makeText(this, "Gagal membuka link dokumen RPS.", Toast.LENGTH_SHORT).show();
        }
    }

    // ────────────────────────────────────────────
    // RPS ITEM MODEL CLASS
    // ────────────────────────────────────────────
    public static class RpsItem {
        private String matkul;
        private String kode;
        private int sks;
        private String dosen;
        private String link;

        public RpsItem(String matkul, String kode, int sks, String dosen, String link) {
            this.matkul = matkul;
            this.kode = kode;
            this.sks = sks;
            this.dosen = dosen;
            this.link = link;
        }

        public String getMatkul() { return matkul; }
        public String getKode() { return kode; }
        public int getSks() { return sks; }
        public String getDosen() { return dosen; }
        public String getLink() { return link; }
    }

    // ────────────────────────────────────────────
    // RECYCLERVIEW ADAPTER
    // ────────────────────────────────────────────
    private class RpsAdapter extends RecyclerView.Adapter<RpsAdapter.ViewHolder> {
        private List<RpsItem> list;

        public RpsAdapter(List<RpsItem> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_rps, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            RpsItem r = list.get(position);
            holder.tvMatkul.setText(r.getMatkul());
            holder.tvDetail.setText("Kode: " + r.getKode() + " | SKS: " + r.getSks() + " | Pengampu: " + r.getDosen());
            holder.btnUnduh.setOnClickListener(v -> bukaLink(r.getLink()));
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvMatkul, tvDetail;
            Button btnUnduh;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvMatkul = itemView.findViewById(R.id.tv_matkul_rps);
                tvDetail = itemView.findViewById(R.id.tv_detail_rps);
                btnUnduh = itemView.findViewById(R.id.btn_unduh_rps);
            }
        }
    }
}