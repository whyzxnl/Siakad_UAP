package com.example.login1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class DosenActivity extends AppCompatActivity {

    private RecyclerView rvDosen;
    private ProgressBar progressBar;
    private DosenAdapter adapter;
    private List<Dosen> dosenList = new ArrayList<>();
    private androidx.swiperefreshlayout.widget.SwipeRefreshLayout swipeRefreshLayout;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dosen);

        rvDosen = findViewById(R.id.rv_dosen);
        progressBar = findViewById(R.id.progress_bar_dosen);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_dosen);
        tvEmpty = findViewById(R.id.tv_empty_dosen);

        rvDosen.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DosenAdapter(dosenList);
        rvDosen.setAdapter(adapter);

        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::loadDosenData);
        }

        loadDosenData();
    }

    private void loadDosenData() {
        if (swipeRefreshLayout == null || !swipeRefreshLayout.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }
        String url = ApiConfig.BASE_URL + "get_dosen.php";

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
                            dosenList.clear();
                            JSONArray arr = jsonResponse.getJSONArray("dosen");
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);
                                dosenList.add(new Dosen(
                                        obj.getString("nidn"),
                                        obj.getString("nama_dosen"),
                                        obj.getString("bidang")
                                ));
                            }
                            adapter.notifyDataSetChanged();
                            if (tvEmpty != null) {
                                tvEmpty.setVisibility(dosenList.isEmpty() ? View.VISIBLE : View.GONE);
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
                    Toast.makeText(DosenActivity.this, "Koneksi lambat. Menggunakan data lokal.", Toast.LENGTH_SHORT).show();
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
        dosenList.clear();
        dosenList.add(new Dosen("UAP078062019190282", "Dr. Ir. Zulkifli, S.T., M.Kom", "RPL: Implementasi dan Pengujian PL"));
        dosenList.add(new Dosen("UAP300062024051297", "Naufal Sinatria, S.A.B., M.M", "Kewirausahaan"));
        dosenList.add(new Dosen("UAP088112019030488", "Tahta Herdian Andika, S.Kom., M.T.I", "Kecerdasan Digital"));
        dosenList.add(new Dosen("UAP088112019030488", "Tahta Herdian Andika, S.Kom., M.T.I", "Kriptografi"));
        dosenList.add(new Dosen("UAP220102022280693", "Ratnasari, S.Kom., M.Kom", "Mobile Programming 1"));
        dosenList.add(new Dosen("UAP351062025011087", "Dr. Sc. Ir. Agus Wantoro, S.Kom., M.Kom.", "Expert System"));
        dosenList.add(new Dosen("UAP078062019190282", "Dr. Ir. Zulkifli, S.T., M.Kom", "Pemrograman Web 1"));
        adapter.notifyDataSetChanged();
        if (tvEmpty != null) {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    // ────────────────────────────────────────────
    // DOSEN MODEL CLASS
    // ────────────────────────────────────────────
    public static class Dosen {
        private String nidn;
        private String nama;
        private String bidang;

        public Dosen(String nidn, String nama, String bidang) {
            this.nidn = nidn;
            this.nama = nama;
            this.bidang = bidang;
        }

        public String getNidn() { return nidn; }
        public String getNama() { return nama; }
        public String getBidang() { return bidang; }
    }

    // ────────────────────────────────────────────
    // RECYCLERVIEW ADAPTER
    // ────────────────────────────────────────────
    private static class DosenAdapter extends RecyclerView.Adapter<DosenAdapter.ViewHolder> {
        private List<Dosen> list;

        public DosenAdapter(List<Dosen> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dosen, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Dosen d = list.get(position);
            holder.tvNama.setText(d.getNama());
            holder.tvNidn.setText("Kode Dosen: " + d.getNidn());
            holder.tvBidang.setText("Bidang: " + d.getBidang());
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNama, tvNidn, tvBidang;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNama = itemView.findViewById(R.id.tv_nama_dosen);
                tvNidn = itemView.findViewById(R.id.tv_nidn_dosen);
                tvBidang = itemView.findViewById(R.id.tv_bidang_dosen);
            }
        }
    }
}