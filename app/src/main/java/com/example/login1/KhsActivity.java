package com.example.login1;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MenuItem;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class KhsActivity extends AppCompatActivity {

    private LinearLayout layoutGradesContainer;
    private TextView tvNama, tvNim, tvProdi, tvSemester, tvTotalSks, tvIpk;
    private Spinner spinnerSemester;
    private ProgressBar progressBar;
    private androidx.swiperefreshlayout.widget.SwipeRefreshLayout swipeRefreshLayout;
    private String npmAktif;
    private int selectedSemester = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_khs);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Kartu Hasil Studi");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // 1. HUBUNGKAN ID XML
        tvNama = findViewById(R.id.tv_nama_mhs_khs);
        tvNim = findViewById(R.id.tv_nim_khs);
        tvProdi = findViewById(R.id.tv_prodi_khs);
        tvSemester = findViewById(R.id.tv_semester_khs);
        tvTotalSks = findViewById(R.id.tv_total_sks_khs);
        tvIpk = findViewById(R.id.tv_ipk_total);
        layoutGradesContainer = findViewById(R.id.layout_grades_container);
        spinnerSemester = findViewById(R.id.spinner_semester_khs);
        progressBar = findViewById(R.id.progress_bar_khs);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_khs);

        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(() -> loadKhsFromServer(selectedSemester));
        }

        // 2. AMBIL DATA DARI LOGIN
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String namaLengkap = sharedPreferences.getString("nama_lengkap", "Mahasiswa");
        npmAktif = sharedPreferences.getString("npm_aktif", "000000");
        String prodi = sharedPreferences.getString("program_studi", "-");
        String semester = sharedPreferences.getString("semester_mhs", "1");

        // Tampilkan Nama, NIM, Prodi, Semester awal
        if (tvNama != null) tvNama.setText("Nama : " + namaLengkap);
        if (tvNim != null) tvNim.setText("NIM    : " + npmAktif);
        if (tvProdi != null) tvProdi.setText("Prodi  : " + prodi);
        if (tvSemester != null) tvSemester.setText("Semester : " + semester);

        // Setup Spinner
        String[] semesters = {"Semua Semester", "Semester 1", "Semester 2", "Semester 3", "Semester 4", "Semester 5", "Semester 6", "Semester 7", "Semester 8"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, semesters);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerSemester != null) {
            spinnerSemester.setAdapter(adapter);
            spinnerSemester.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    selectedSemester = position; // 0 = Semua, 1 = Semester 1, etc.
                    loadKhsFromServer(selectedSemester);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        } else {
            loadKhsFromServer(0);
        }
    }

    private void loadKhsFromServer(int semester) {
        if (swipeRefreshLayout == null || !swipeRefreshLayout.isRefreshing()) {
            if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        }

        String url = ApiConfig.BASE_URL + "get_khs.php";
        
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String token = sharedPreferences.getString("token", "");

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String status = jsonResponse.getString("status");

                        if ("success".equals(status)) {
                            JSONArray gradesArray = jsonResponse.getJSONArray("grades");
                            String ipkVal = jsonResponse.getString("ipk");

                            // Clear static rows, keeping the header (index 0)
                            if (layoutGradesContainer != null && layoutGradesContainer.getChildCount() > 1) {
                                layoutGradesContainer.removeViews(1, layoutGradesContainer.getChildCount() - 1);
                            }

                            int calculatedTotalSks = 0;
                            for (int i = 0; i < gradesArray.length(); i++) {
                                JSONObject gradeObj = gradesArray.getJSONObject(i);
                                String matkul = gradeObj.getString("mata_kuliah");
                                int sks = gradeObj.getInt("sks");
                                String nilai = gradeObj.getString("nilai");

                                calculatedTotalSks += sks;
                                buildGradeRow(layoutGradesContainer, matkul, String.valueOf(sks), nilai);
                            }

                            if (tvIpk != null) {
                                tvIpk.setText(ipkVal);
                            }
                            if (tvTotalSks != null) {
                                tvTotalSks.setText(calculatedTotalSks + " SKS");
                            }
                        } else {
                            String msg = jsonResponse.getString("message");
                            Toast.makeText(KhsActivity.this, msg, Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(KhsActivity.this, "Gagal memproses data nilai: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                    Toast.makeText(KhsActivity.this, "Koneksi ke server gagal! Menggunakan nilai offline.", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("npm", npmAktif);
                params.put("token", token);
                if (semester > 0) {
                    params.put("semester", String.valueOf(semester));
                }
                return params;
            }
        };

        MySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void buildGradeRow(LinearLayout parent, String matkul, String sks, String nilai) {
        if (parent == null) return;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
        row.setBackgroundColor(Color.TRANSPARENT);

        // Subject name (weight 2)
        TextView tvMatkul = new TextView(this);
        tvMatkul.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f));
        tvMatkul.setText(matkul);
        tvMatkul.setTextColor(getResources().getColor(R.color.text_primary));

        // SKS (weight 0.5)
        TextView tvSks = new TextView(this);
        tvSks.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.5f));
        tvSks.setText(sks);
        tvSks.setGravity(Gravity.CENTER);
        tvSks.setTextColor(getResources().getColor(R.color.text_primary));

        // Nilai (weight 0.5)
        TextView tvNilai = new TextView(this);
        tvNilai.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.5f));
        tvNilai.setText(nilai);
        tvNilai.setTypeface(null, Typeface.BOLD);
        tvNilai.setGravity(Gravity.CENTER);
        tvNilai.setTextColor(getResources().getColor(R.color.text_primary));

        row.addView(tvMatkul);
        row.addView(tvSks);
        row.addView(tvNilai);

        parent.addView(row);

        // Add thin divider
        View divider = new View(this);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1);
        divider.setLayoutParams(dlp);
        divider.setBackgroundColor(getResources().getColor(R.color.divider_color));
        parent.addView(divider);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}