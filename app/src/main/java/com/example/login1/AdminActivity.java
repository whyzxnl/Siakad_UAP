package com.example.login1;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class AdminActivity extends AppCompatActivity {

    // Tab Layouts
    private LinearLayout layoutStudents, layoutGrades, layoutSchedule, layoutPayments;
    private CardView cardTabStudents, cardTabGrades, cardTabSchedule, cardTabPayments;

    // Student
    private EditText etAddNpm, etAddNama, etAddPassword, etAddEmail, etAddHp,
            etAddProdi, etAddFakultas, etAddDosen, etAddSemester, etDeleteNpm;
    private LinearLayout containerStudents;

    // Grades
    private EditText etGradeNpm, etGradeMatkul, etGradeSks, etGradeNilai, etGradeSemester;
    private EditText etSearchGradeNpm;
    private LinearLayout containerGrades;

    // Schedule
    private EditText etSchedNpm, etSchedMatkul, etSchedHari, etSchedWaktu, etSchedRuangan, etSchedSemester;
    private EditText etSearchSchedNpm;
    private LinearLayout containerSchedule;

    // UKT Payments & Forms
    private EditText etSearchPayNpm;
    private LinearLayout containerPayments;
    private EditText etAdminDosenNidn, etAdminDosenNama, etAdminDosenBidang;
    private EditText etAdminInfoJudul, etAdminInfoKonten, etAdminInfoTanggal;
    private EditText etAdminMateriJudul, etAdminMateriMatkul, etAdminMateriLink;

    // Warna tema (sesuai student app)
    private static final int COLOR_PRIMARY   = 0xFF2196F3; // biru
    private static final int COLOR_ORANGE    = 0xFFFF9800;
    private static final int COLOR_TEAL      = 0xFF009688;
    private static final int COLOR_CARD_BG   = 0xFFFFFFFF;
    private static final int COLOR_INACTIVE  = 0xFFF5F5F5;
    private static final int COLOR_TEXT_MAIN = 0xFF212121;
    private static final int COLOR_TEXT_SUB  = 0xFF757575;
    private static final int COLOR_DIVIDER   = 0xFFEEEEEE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Admin info
        SharedPreferences sp = getSharedPreferences("AdminSession", Context.MODE_PRIVATE);
        TextView tvAdminName = findViewById(R.id.tv_admin_name);
        if (tvAdminName != null) tvAdminName.setText(sp.getString("admin_nama", "Administrator"));

        // Tab references
        layoutStudents   = findViewById(R.id.layout_tab_students);
        layoutGrades     = findViewById(R.id.layout_tab_grades);
        layoutSchedule   = findViewById(R.id.layout_tab_schedule);
        layoutPayments   = findViewById(R.id.layout_tab_payments);
        cardTabStudents  = findViewById(R.id.card_tab_students);
        cardTabGrades    = findViewById(R.id.card_tab_grades);
        cardTabSchedule  = findViewById(R.id.card_tab_schedule);
        cardTabPayments  = findViewById(R.id.card_tab_payments);

        // Student
        etAddNpm      = findViewById(R.id.et_add_npm);
        etAddNama     = findViewById(R.id.et_add_nama);
        etAddPassword = findViewById(R.id.et_add_password);
        etAddEmail    = findViewById(R.id.et_add_email);
        etAddHp       = findViewById(R.id.et_add_hp);
        etAddProdi    = findViewById(R.id.et_add_prodi);
        etAddFakultas = findViewById(R.id.et_add_fakultas);
        etAddDosen    = findViewById(R.id.et_add_dosen);
        etAddSemester = findViewById(R.id.et_add_semester);
        etDeleteNpm   = findViewById(R.id.et_delete_npm);
        containerStudents = findViewById(R.id.container_students);

        // Grades
        etSearchGradeNpm = findViewById(R.id.et_search_grade_npm);
        etGradeNpm       = findViewById(R.id.et_grade_npm);
        etGradeMatkul    = findViewById(R.id.et_grade_matkul);
        etGradeSks       = findViewById(R.id.et_grade_sks);
        etGradeNilai     = findViewById(R.id.et_grade_nilai);
        etGradeSemester  = findViewById(R.id.et_grade_semester);
        containerGrades  = findViewById(R.id.container_grades);

        // Schedule
        etSearchSchedNpm = findViewById(R.id.et_search_sched_npm);
        etSchedNpm       = findViewById(R.id.et_sched_npm);
        etSchedMatkul    = findViewById(R.id.et_sched_matkul);
        etSchedHari      = findViewById(R.id.et_sched_hari);
        etSchedWaktu     = findViewById(R.id.et_sched_waktu);
        etSchedRuangan   = findViewById(R.id.et_sched_ruangan);
        etSchedSemester  = findViewById(R.id.et_sched_semester);
        containerSchedule = findViewById(R.id.container_schedule);

        // UKT Payments
        etSearchPayNpm    = findViewById(R.id.et_search_pay_npm);
        containerPayments = findViewById(R.id.container_payments);
        Button btnSearchPayment = findViewById(R.id.btn_search_payment);
        if (btnSearchPayment != null) {
            btnSearchPayment.setOnClickListener(v -> {
                String npm = etSearchPayNpm.getText().toString().trim();
                if (npm.isEmpty()) { toast("Masukkan NPM!"); return; }
                loadPaymentStatus(npm);
            });
        }

        // Add Dosen
        etAdminDosenNidn   = findViewById(R.id.et_admin_dosen_nidn);
        etAdminDosenNama   = findViewById(R.id.et_admin_dosen_nama);
        etAdminDosenBidang = findViewById(R.id.et_admin_dosen_bidang);
        Button btnAdminAddDosen = findViewById(R.id.btn_admin_add_dosen);
        if (btnAdminAddDosen != null) {
            btnAdminAddDosen.setOnClickListener(v -> addDosen());
        }

        // Add Info
        etAdminInfoJudul   = findViewById(R.id.et_admin_info_judul);
        etAdminInfoKonten  = findViewById(R.id.et_admin_info_konten);
        etAdminInfoTanggal = findViewById(R.id.et_admin_info_tanggal);
        Button btnAdminAddInfo = findViewById(R.id.btn_admin_add_info);
        if (btnAdminAddInfo != null) {
            btnAdminAddInfo.setOnClickListener(v -> addInfo());
        }

        // Add Materi
        etAdminMateriJudul  = findViewById(R.id.et_admin_materi_judul);
        etAdminMateriMatkul = findViewById(R.id.et_admin_materi_matkul);
        etAdminMateriLink   = findViewById(R.id.et_admin_materi_link);
        Button btnAdminAddMateri = findViewById(R.id.btn_admin_add_materi);
        if (btnAdminAddMateri != null) {
            btnAdminAddMateri.setOnClickListener(v -> addMateri());
        }

        // --- TAB CLICK ---
        cardTabStudents.setOnClickListener(v -> showTab(0));
        cardTabGrades.setOnClickListener(v -> showTab(1));
        cardTabSchedule.setOnClickListener(v -> showTab(2));
        cardTabPayments.setOnClickListener(v -> showTab(3));

        // --- STUDENT ---
        Button btnRefresh = findViewById(R.id.btn_refresh_students);
        if (btnRefresh != null) btnRefresh.setOnClickListener(v -> loadStudentList());

        Button btnAdd = findViewById(R.id.btn_add_student);
        if (btnAdd != null) btnAdd.setOnClickListener(v -> addStudent());

        Button btnDelete = findViewById(R.id.btn_delete_student);
        if (btnDelete != null) btnDelete.setOnClickListener(v -> {
            String npm = etDeleteNpm.getText().toString().trim();
            if (npm.isEmpty()) { toast("Masukkan NPM!"); return; }
            new AlertDialog.Builder(this)
                    .setTitle("Konfirmasi Hapus")
                    .setMessage("Yakin hapus mahasiswa NPM: " + npm + "?\nSemua nilai, jadwal & absensi ikut terhapus!")
                    .setPositiveButton("Hapus", (d, w) -> deleteStudent(npm))
                    .setNegativeButton("Batal", null)
                    .show();
        });

        // --- GRADE ---
        Button btnSearchGrade = findViewById(R.id.btn_refresh_grades);
        if (btnSearchGrade != null) btnSearchGrade.setOnClickListener(v -> {
            String npm = etSearchGradeNpm.getText().toString().trim();
            if (npm.isEmpty()) { toast("Masukkan NPM untuk mencari!"); return; }
            loadGradesByNpm(npm);
        });

        Button btnAddGrade = findViewById(R.id.btn_add_grade);
        if (btnAddGrade != null) btnAddGrade.setOnClickListener(v -> addGrade());

        // --- SCHEDULE ---
        Button btnSearchSched = findViewById(R.id.btn_refresh_schedule);
        if (btnSearchSched != null) btnSearchSched.setOnClickListener(v -> {
            String npm = etSearchSchedNpm.getText().toString().trim();
            if (npm.isEmpty()) { toast("Masukkan NPM untuk mencari!"); return; }
            loadScheduleByNpm(npm);
        });

        Button btnAddSchedule = findViewById(R.id.btn_add_schedule);
        if (btnAddSchedule != null) btnAddSchedule.setOnClickListener(v -> addSchedule());

        // --- LOGOUT ---
        Button btnLogout = findViewById(R.id.btn_admin_logout);
        if (btnLogout != null) btnLogout.setOnClickListener(v -> {
            getSharedPreferences("AdminSession", Context.MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        // Load awal
        loadStudentList();
    }

    // ====================================================
    // TAB SWITCHING
    // ====================================================
    private void showTab(int tab) {
        layoutStudents.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
        layoutGrades.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        layoutSchedule.setVisibility(tab == 2 ? View.VISIBLE : View.GONE);
        layoutPayments.setVisibility(tab == 3 ? View.VISIBLE : View.GONE);

        // Tab aktif = warna masing-masing, tidak aktif = abu
        setTabStyle(cardTabStudents, tab == 0, COLOR_TEAL);
        setTabStyle(cardTabGrades, tab == 1, COLOR_ORANGE);
        setTabStyle(cardTabSchedule, tab == 2, COLOR_PRIMARY);
        setTabStyle(cardTabPayments, tab == 3, 0xFF9C27B0);
    }

    private void setTabStyle(CardView card, boolean active, int activeColor) {
        card.setCardBackgroundColor(active ? activeColor : COLOR_INACTIVE);
        // Ubah warna teks di dalam CardView
        if (card.getChildCount() > 0 && card.getChildAt(0) instanceof TextView) {
            ((TextView) card.getChildAt(0)).setTextColor(active ? Color.WHITE : COLOR_TEXT_MAIN);
        }
    }

    // ====================================================
    // LOAD DAFTAR MAHASISWA
    // ====================================================
    private void loadStudentList() {
        containerStudents.removeAllViews();
        addInfoText(containerStudents, "Memuat data...", COLOR_TEXT_SUB);

        String url = ApiConfig.BASE_URL + "admin_get_students.php";
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        containerStudents.removeAllViews();
                        if (!"success".equals(json.getString("status"))) {
                            addInfoText(containerStudents, "Gagal memuat data.", COLOR_TEXT_SUB);
                            return;
                        }
                        JSONArray arr = json.getJSONArray("data");
                        if (arr.length() == 0) {
                            addInfoText(containerStudents, "Belum ada mahasiswa terdaftar.", COLOR_TEXT_SUB);
                            return;
                        }
                        // Header count
                        addInfoText(containerStudents, "Total: " + arr.length() + " mahasiswa", COLOR_PRIMARY);

                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject mhs = arr.getJSONObject(i);
                            buildStudentRow(
                                    containerStudents,
                                    mhs.optString("npm", "-"),
                                    mhs.optString("nama_lengkap", "-"),
                                    mhs.optString("program_studi", "-"),
                                    mhs.optString("semester", "-"),
                                    mhs.optString("email", "-")
                            );
                        }
                    } catch (JSONException e) {
                        containerStudents.removeAllViews();
                        addInfoText(containerStudents, "Error: " + e.getMessage(), 0xFFF44336);
                    }
                },
                error -> {
                    containerStudents.removeAllViews();
                    addInfoText(containerStudents, "Gagal terhubung ke server!", 0xFFF44336);
                });
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void buildStudentRow(LinearLayout parent, String npm, String nama, String prodi, String smt, String email) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 10, 0, 10);

        TextView tvNama = new TextView(this);
        tvNama.setText("👤 " + nama);
        tvNama.setTextColor(COLOR_TEXT_MAIN);
        tvNama.setTextSize(14f);
        tvNama.setTypeface(null, Typeface.BOLD);

        TextView tvNpm = new TextView(this);
        tvNpm.setText("NPM: " + npm + "  |  Semester " + smt);
        tvNpm.setTextColor(COLOR_PRIMARY);
        tvNpm.setTextSize(12f);

        TextView tvProdi = new TextView(this);
        tvProdi.setText(prodi + "  •  " + email);
        tvProdi.setTextColor(COLOR_TEXT_SUB);
        tvProdi.setTextSize(11f);

        row.addView(tvNama);
        row.addView(tvNpm);
        row.addView(tvProdi);

        View divider = new View(this);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
        dlp.setMargins(0, 8, 0, 0);
        divider.setLayoutParams(dlp);
        divider.setBackgroundColor(COLOR_DIVIDER);

        parent.addView(row);
        parent.addView(divider);
    }

    // ====================================================
    // TAMBAH MAHASISWA
    // ====================================================
    private void addStudent() {
        String npm      = etAddNpm.getText().toString().trim();
        String nama     = etAddNama.getText().toString().trim();
        String password = etAddPassword.getText().toString().trim();
        String email    = etAddEmail.getText().toString().trim();
        String hp       = etAddHp.getText().toString().trim();
        String prodi    = etAddProdi.getText().toString().trim();
        String fak      = etAddFakultas.getText().toString().trim();
        String dosen    = etAddDosen.getText().toString().trim();
        String smtStr   = etAddSemester.getText().toString().trim();

        if (npm.isEmpty() || nama.isEmpty() || password.isEmpty() || email.isEmpty()) {
            toast("NPM, Nama, Password, dan Email wajib diisi!"); return;
        }
        int semester = smtStr.isEmpty() ? 1 : Integer.parseInt(smtStr);

        StringRequest req = new StringRequest(Request.Method.POST,
                ApiConfig.BASE_URL + "admin_add_student.php",
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        toast(json.getString("message"));
                        if ("success".equals(json.getString("status"))) {
                            clearAddForm();
                            loadStudentList(); // AUTO-REFRESH daftar mahasiswa
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                },
                error -> toast("Gagal terhubung ke server!")
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("npm", npm); p.put("nama_lengkap", nama);
                p.put("password", password); p.put("email", email);
                p.put("nomor_hp", hp); p.put("program_studi", prodi);
                p.put("fakultas", fak); p.put("dosen_wali", dosen);
                p.put("semester", String.valueOf(semester));
                return p;
            }
        };
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void clearAddForm() {
        etAddNpm.setText(""); etAddNama.setText(""); etAddPassword.setText("");
        etAddEmail.setText(""); etAddHp.setText(""); etAddDosen.setText("");
        etAddSemester.setText("");
    }

    // ====================================================
    // HAPUS MAHASISWA
    // ====================================================
    private void deleteStudent(String npm) {
        StringRequest req = new StringRequest(Request.Method.POST,
                ApiConfig.BASE_URL + "admin_delete_student.php",
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        toast(json.getString("message"));
                        if ("success".equals(json.getString("status"))) {
                            etDeleteNpm.setText("");
                            loadStudentList(); // AUTO-REFRESH
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                },
                error -> toast("Gagal terhubung ke server!")
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("npm", npm);
                return p;
            }
        };
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    // ====================================================
    // CARI & TAMPIL NILAI (KHS) BY NPM
    // ====================================================
    private void loadGradesByNpm(String npm) {
        containerGrades.removeAllViews();
        addInfoText(containerGrades, "Memuat nilai...", COLOR_TEXT_SUB);

        String url = ApiConfig.BASE_URL + "admin_get_grades.php?npm=" + npm;
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        containerGrades.removeAllViews();
                        JSONArray arr = json.getJSONArray("data");
                        if (arr.length() == 0) {
                            addInfoText(containerGrades, "Belum ada nilai untuk NPM: " + npm, COLOR_TEXT_SUB);
                            return;
                        }
                        addInfoText(containerGrades, "Nilai untuk NPM: " + npm + " (" + arr.length() + " matkul)", COLOR_ORANGE);

                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject khs = arr.getJSONObject(i);
                            buildGradeRow(containerGrades,
                                    khs.optString("mata_kuliah", "-"),
                                    khs.optString("sks", "-"),
                                    khs.optString("nilai", "-"),
                                    khs.optString("semester", "-"),
                                    khs.optString("id", "0")
                            );
                        }
                    } catch (JSONException e) {
                        containerGrades.removeAllViews();
                        addInfoText(containerGrades, "Error: " + e.getMessage(), 0xFFF44336);
                    }
                },
                error -> {
                    containerGrades.removeAllViews();
                    addInfoText(containerGrades, "Gagal terhubung ke server!", 0xFFF44336);
                });
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void buildGradeRow(LinearLayout parent, String matkul, String sks, String nilai, String smt, String id) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 10, 0, 10);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        info.setLayoutParams(lp);

        TextView tvMatkul = new TextView(this);
        tvMatkul.setText("📚 " + matkul);
        tvMatkul.setTextColor(COLOR_TEXT_MAIN);
        tvMatkul.setTextSize(13f);
        tvMatkul.setTypeface(null, Typeface.BOLD);

        TextView tvDetail = new TextView(this);
        tvDetail.setText("SKS: " + sks + "  |  Semester " + smt);
        tvDetail.setTextColor(COLOR_TEXT_SUB);
        tvDetail.setTextSize(11f);

        // Badge nilai
        TextView tvNilai = new TextView(this);
        tvNilai.setText(nilai);
        tvNilai.setTextColor(Color.WHITE);
        tvNilai.setTextSize(14f);
        tvNilai.setTypeface(null, Typeface.BOLD);
        tvNilai.setGravity(Gravity.CENTER);
        tvNilai.setPadding(20, 8, 20, 8);
        tvNilai.setBackgroundTintList(ColorStateList.valueOf(getNilaiBadgeColor(nilai)));
        tvNilai.setBackground(getResources().getDrawable(R.drawable.rounded_button, null));

        info.addView(tvMatkul);
        info.addView(tvDetail);
        row.addView(info);
        row.addView(tvNilai);

        View divider = new View(this);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
        dlp.setMargins(0, 6, 0, 0);
        divider.setLayoutParams(dlp);
        divider.setBackgroundColor(COLOR_DIVIDER);

        parent.addView(row);
        parent.addView(divider);
    }

    private int getNilaiBadgeColor(String nilai) {
        switch (nilai.toUpperCase()) {
            case "A":  return 0xFF4CAF50;
            case "B+": return 0xFF8BC34A;
            case "B":  return 0xFF2196F3;
            case "C+": return 0xFFFF9800;
            case "C":  return 0xFFFF5722;
            default:   return 0xFFF44336;
        }
    }

    // ====================================================
    // TAMBAH NILAI (KHS)
    // ====================================================
    private void addGrade() {
        String npm    = etGradeNpm.getText().toString().trim();
        String matkul = etGradeMatkul.getText().toString().trim();
        String sksStr = etGradeSks.getText().toString().trim();
        String nilai  = etGradeNilai.getText().toString().trim();
        String smtStr = etGradeSemester.getText().toString().trim();

        if (npm.isEmpty() || matkul.isEmpty() || nilai.isEmpty()) {
            toast("NPM, Mata Kuliah, dan Nilai wajib diisi!"); return;
        }
        int sks = sksStr.isEmpty() ? 3 : Integer.parseInt(sksStr);
        int semester = smtStr.isEmpty() ? 1 : Integer.parseInt(smtStr);

        StringRequest req = new StringRequest(Request.Method.POST,
                ApiConfig.BASE_URL + "admin_add_grade.php",
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        toast(json.getString("message"));
                        if ("success".equals(json.getString("status"))) {
                            etGradeNpm.setText(""); etGradeMatkul.setText("");
                            etGradeNilai.setText(""); etGradeSemester.setText("");
                            // AUTO-REFRESH: tampilkan nilai yang baru disimpan
                            etSearchGradeNpm.setText(npm);
                            loadGradesByNpm(npm);
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                },
                error -> toast("Gagal terhubung ke server!")
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("npm", npm); p.put("mata_kuliah", matkul);
                p.put("sks", String.valueOf(sks)); p.put("nilai", nilai);
                p.put("semester", String.valueOf(semester));
                return p;
            }
        };
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    // ====================================================
    // CARI & TAMPIL JADWAL BY NPM
    // ====================================================
    private void loadScheduleByNpm(String npm) {
        containerSchedule.removeAllViews();
        addInfoText(containerSchedule, "Memuat jadwal...", COLOR_TEXT_SUB);

        String url = ApiConfig.BASE_URL + "admin_get_schedule.php?npm=" + npm;
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        containerSchedule.removeAllViews();
                        JSONArray arr = json.getJSONArray("data");
                        if (arr.length() == 0) {
                            addInfoText(containerSchedule, "Belum ada jadwal untuk NPM: " + npm, COLOR_TEXT_SUB);
                            return;
                        }
                        addInfoText(containerSchedule, "Jadwal NPM: " + npm + " (" + arr.length() + " matkul)", COLOR_TEAL);

                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject jadwal = arr.getJSONObject(i);
                            buildScheduleRow(containerSchedule,
                                    jadwal.optString("mata_kuliah", "-"),
                                    jadwal.optString("hari", "-"),
                                    jadwal.optString("waktu", "-"),
                                    jadwal.optString("ruangan", "-"),
                                    jadwal.optString("semester", "-")
                            );
                        }
                    } catch (JSONException e) {
                        containerSchedule.removeAllViews();
                        addInfoText(containerSchedule, "Error: " + e.getMessage(), 0xFFF44336);
                    }
                },
                error -> {
                    containerSchedule.removeAllViews();
                    addInfoText(containerSchedule, "Gagal terhubung ke server!", 0xFFF44336);
                });
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void buildScheduleRow(LinearLayout parent, String matkul, String hari, String waktu, String ruangan, String smt) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 10, 0, 10);

        TextView tvMatkul = new TextView(this);
        tvMatkul.setText("🗓️ " + matkul);
        tvMatkul.setTextColor(COLOR_TEXT_MAIN);
        tvMatkul.setTextSize(13f);
        tvMatkul.setTypeface(null, Typeface.BOLD);

        TextView tvWaktu = new TextView(this);
        tvWaktu.setText(hari + "  •  " + waktu);
        tvWaktu.setTextColor(COLOR_TEAL);
        tvWaktu.setTextSize(12f);

        TextView tvRuangan = new TextView(this);
        tvRuangan.setText("📍 " + ruangan + "  |  Semester " + smt);
        tvRuangan.setTextColor(COLOR_TEXT_SUB);
        tvRuangan.setTextSize(11f);

        View divider = new View(this);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
        dlp.setMargins(0, 8, 0, 0);
        divider.setLayoutParams(dlp);
        divider.setBackgroundColor(COLOR_DIVIDER);

        row.addView(tvMatkul);
        row.addView(tvWaktu);
        row.addView(tvRuangan);
        parent.addView(row);
        parent.addView(divider);
    }

    // ====================================================
    // TAMBAH JADWAL
    // ====================================================
    private void addSchedule() {
        String npm     = etSchedNpm.getText().toString().trim();
        String matkul  = etSchedMatkul.getText().toString().trim();
        String hari    = etSchedHari.getText().toString().trim();
        String waktu   = etSchedWaktu.getText().toString().trim();
        String ruangan = etSchedRuangan.getText().toString().trim();
        String smtStr  = etSchedSemester.getText().toString().trim();

        if (npm.isEmpty() || matkul.isEmpty() || hari.isEmpty() || waktu.isEmpty()) {
            toast("NPM, Mata Kuliah, Hari, dan Waktu wajib diisi!"); return;
        }
        int semester = smtStr.isEmpty() ? 1 : Integer.parseInt(smtStr);

        StringRequest req = new StringRequest(Request.Method.POST,
                ApiConfig.BASE_URL + "admin_add_schedule.php",
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        toast(json.getString("message"));
                        if ("success".equals(json.getString("status"))) {
                            etSchedMatkul.setText(""); etSchedHari.setText("");
                            etSchedWaktu.setText(""); etSchedRuangan.setText("");
                            etSchedSemester.setText("");
                            // AUTO-REFRESH: tampilkan jadwal yang baru disimpan
                            etSearchSchedNpm.setText(npm);
                            loadScheduleByNpm(npm);
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                },
                error -> toast("Gagal terhubung ke server!")
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("npm", npm); p.put("mata_kuliah", matkul);
                p.put("hari", hari); p.put("waktu", waktu);
                p.put("ruangan", ruangan); p.put("semester", String.valueOf(semester));
                return p;
            }
        };
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    // ====================================================
    // TAB 4: KELOLA UKT, DOSEN, INFO, MATERI
    // ====================================================
    private void loadPaymentStatus(String npm) {
        containerPayments.removeAllViews();
        addInfoText(containerPayments, "Memuat data UKT...", COLOR_TEXT_SUB);

        String url = ApiConfig.BASE_URL + "admin_get_payments.php?npm=" + npm;
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        containerPayments.removeAllViews();
                        if (!"success".equals(json.getString("status"))) {
                            addInfoText(containerPayments, "Gagal memuat data UKT.", COLOR_TEXT_SUB);
                            return;
                        }
                        JSONArray arr = json.getJSONArray("data");
                        if (arr.length() == 0) {
                            addInfoText(containerPayments, "Data UKT tidak ditemukan untuk NPM: " + npm, COLOR_TEXT_SUB);
                            return;
                        }
                        JSONObject pay = arr.getJSONObject(0);
                        String nama = pay.getString("nama_lengkap");
                        double total = pay.getDouble("total_tagihan");
                        double terbayar = pay.getDouble("nominal_terbayar");
                        double sisa = pay.getDouble("sisa_tagihan");
                        String status = pay.getString("status_pembayaran");

                        buildPaymentRow(containerPayments, npm, nama, total, terbayar, sisa, status);
                    } catch (JSONException e) {
                        containerPayments.removeAllViews();
                        addInfoText(containerPayments, "Error: " + e.getMessage(), 0xFFF44336);
                    }
                },
                error -> {
                    containerPayments.removeAllViews();
                    addInfoText(containerPayments, "Gagal terhubung ke server!", 0xFFF44336);
                });
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void buildPaymentRow(LinearLayout parent, String npm, String nama, double total, double terbayar, double sisa, String status) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 10, 0, 10);

        TextView tvNama = new TextView(this);
        tvNama.setText("Nama: " + nama);
        tvNama.setTextColor(COLOR_TEXT_MAIN);
        tvNama.setTextSize(14f);
        tvNama.setTypeface(null, Typeface.BOLD);

        TextView tvNpm = new TextView(this);
        tvNpm.setText("NPM: " + npm);
        tvNpm.setTextColor(COLOR_TEXT_SUB);
        tvNpm.setTextSize(12f);

        TextView tvDetails = new TextView(this);
        tvDetails.setText(String.format("Total Tagihan: Rp %,.0f\nTerbayar: Rp %,.0f\nSisa Tagihan: Rp %,.0f", total, terbayar, sisa));
        tvDetails.setTextColor(COLOR_TEXT_MAIN);
        tvDetails.setTextSize(13f);
        tvDetails.setPadding(0, 8, 0, 8);

        TextView tvStatus = new TextView(this);
        tvStatus.setText("Status: " + status);
        tvStatus.setTextSize(13f);
        tvStatus.setTypeface(null, Typeface.BOLD);
        if ("Lunas".equals(status)) {
            tvStatus.setTextColor(0xFF4CAF50);
        } else {
            tvStatus.setTextColor(0xFFF44336);
        }

        row.addView(tvNama);
        row.addView(tvNpm);
        row.addView(tvDetails);
        row.addView(tvStatus);

        if (!"Lunas".equals(status)) {
            Button btnKonfirmasi = new Button(this);
            btnKonfirmasi.setText("Konfirmasi Lunas");
            btnKonfirmasi.setBackgroundTintList(ColorStateList.valueOf(0xFF4CAF50));
            btnKonfirmasi.setTextColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 12, 0, 0);
            btnKonfirmasi.setLayoutParams(lp);
            btnKonfirmasi.setOnClickListener(v -> confirmPayment(npm, total));
            row.addView(btnKonfirmasi);
        }

        parent.addView(row);
    }

    private void confirmPayment(String npm, double total) {
        String url = ApiConfig.BASE_URL + "admin_confirm_payment.php";
        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        toast(json.getString("message"));
                        if ("success".equals(json.getString("status"))) {
                            loadPaymentStatus(npm);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> toast("Gagal mengonfirmasi pembayaran!")
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("npm", npm);
                p.put("nominal_terbayar", String.valueOf(total));
                p.put("total_tagihan", String.valueOf(total));
                return p;
            }
        };
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void addDosen() {
        String nidn = etAdminDosenNidn.getText().toString().trim();
        String nama = etAdminDosenNama.getText().toString().trim();
        String bidang = etAdminDosenBidang.getText().toString().trim();

        if (nidn.isEmpty() || nama.isEmpty() || bidang.isEmpty()) {
            toast("Semua field wajib diisi!");
            return;
        }

        String url = ApiConfig.BASE_URL + "admin_add_dosen.php";
        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        toast(json.getString("message"));
                        if ("success".equals(json.getString("status"))) {
                            etAdminDosenNidn.setText("");
                            etAdminDosenNama.setText("");
                            etAdminDosenBidang.setText("");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> toast("Gagal menambahkan dosen!")
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("nidn", nidn);
                p.put("nama_dosen", nama);
                p.put("bidang", bidang);
                return p;
            }
        };
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void addInfo() {
        String judul = etAdminInfoJudul.getText().toString().trim();
        String konten = etAdminInfoKonten.getText().toString().trim();
        String tanggal = etAdminInfoTanggal.getText().toString().trim();

        if (judul.isEmpty() || konten.isEmpty()) {
            toast("Judul dan konten wajib diisi!");
            return;
        }

        String url = ApiConfig.BASE_URL + "admin_add_info.php";
        SharedPreferences sp = getSharedPreferences("AdminSession", Context.MODE_PRIVATE);
        String token = sp.getString("token", "");
        String username = sp.getString("admin_user", "");

        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        toast(json.getString("message"));
                        if ("success".equals(json.getString("status"))) {
                            etAdminInfoJudul.setText("");
                            etAdminInfoKonten.setText("");
                            etAdminInfoTanggal.setText("");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> toast("Gagal menambahkan informasi!")
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("judul", judul);
                p.put("konten", konten);
                p.put("tanggal", tanggal);
                p.put("username", username);
                p.put("token", token);
                return p;
            }
        };
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void addMateri() {
        String judul = etAdminMateriJudul.getText().toString().trim();
        String matkul = etAdminMateriMatkul.getText().toString().trim();
        String link = etAdminMateriLink.getText().toString().trim();

        if (judul.isEmpty() || matkul.isEmpty() || link.isEmpty()) {
            toast("Semua field wajib diisi!");
            return;
        }

        String url = ApiConfig.BASE_URL + "admin_add_materi.php";
        SharedPreferences sp = getSharedPreferences("AdminSession", Context.MODE_PRIVATE);
        String token = sp.getString("token", "");
        String username = sp.getString("admin_user", "");

        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        toast(json.getString("message"));
                        if ("success".equals(json.getString("status"))) {
                            etAdminMateriJudul.setText("");
                            etAdminMateriMatkul.setText("");
                            etAdminMateriLink.setText("");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> toast("Gagal menambahkan materi!")
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("judul_materi", judul);
                p.put("mata_kuliah", matkul);
                p.put("link_download", link);
                p.put("username", username);
                p.put("token", token);
                return p;
            }
        };
        MySingleton.getInstance(this).addToRequestQueue(req);
    }

    // ====================================================
    // HELPER
    // ====================================================
    private void addInfoText(LinearLayout container, String text, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(13f);
        tv.setPadding(0, 4, 0, 4);
        container.addView(tv);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
