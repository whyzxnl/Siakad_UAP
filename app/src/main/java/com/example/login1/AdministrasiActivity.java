package com.example.login1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import android.content.Context;
import android.content.SharedPreferences;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AdministrasiActivity extends AppCompatActivity {

    private TextView tvStatus, tvNomorVa, tvNomorEwallet;
    private LinearLayout layoutMetode;
    private LinearLayout detailBank, detailEwallet, detailQris;
    private Button btnKonfirmasi;
    private Spinner spinnerBank, spinnerEwallet;

    private EditText etNominalBayar;

    // Database tuition state
    private double totalTagihan = 3100000;
    private double nominalTerbayar = 0;
    private double sisaTagihan = 3100000;
    private String npmAktif = "";

    private String[] daftarBank = {
            "Bank BCA", "Bank BRI", "Bank Mandiri", "Bank BNI",
            "Bank Syariah Indonesia (BSI)", "Bank CIMB Niaga",
            "Bank Danamon", "Bank Permata", "Bank BTN"
    };
    private HashMap<String, String> kodeVaBank = new HashMap<>();

    private String[] daftarEwallet = {
            "GoPay", "OVO", "Dana", "ShopeePay", "LinkAja"
    };
    private HashMap<String, String> nomorEwallet = new HashMap<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_administrasi);

        TextView tvNamaTagihan = findViewById(R.id.tv_nama_tagihan);
        etNominalBayar = findViewById(R.id.et_nominal_bayar);

        SharedPreferences sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String namaUser = sp.getString("nama_lengkap", "Mahasiswa");
        npmAktif = sp.getString("npm_aktif", "");

        if (tvNamaTagihan != null) {
            tvNamaTagihan.setText("Nama: " + namaUser);
        }

        isiDataVirtualAccount();
        isiDataEwallet();

        tvStatus = findViewById(R.id.tv_status_pembayaran);
        tvNomorVa = findViewById(R.id.tv_nomor_va);
        tvNomorEwallet = findViewById(R.id.tv_nomor_ewallet);

        layoutMetode = findViewById(R.id.layout_metode_pembayaran);

        spinnerBank = findViewById(R.id.spinner_bank);
        spinnerEwallet = findViewById(R.id.spinner_ewallet);

        CardView btnBank = findViewById(R.id.btn_method_bank);
        CardView btnEwallet = findViewById(R.id.btn_method_ewallet);
        CardView btnQris = findViewById(R.id.btn_method_qris);

        detailBank = findViewById(R.id.detail_bank);
        detailEwallet = findViewById(R.id.detail_ewallet);
        detailQris = findViewById(R.id.detail_qris);

        btnKonfirmasi = findViewById(R.id.btn_konfirmasi_bayar);

        ArrayAdapter<String> adapterBank = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, daftarBank);
        adapterBank.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBank.setAdapter(adapterBank);

        spinnerBank.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String bankTerpilih = daftarBank[position];
                String kodeVa = kodeVaBank.get(bankTerpilih);
                tvNomorVa.setText(kodeVa + " 1234 5678");
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        ArrayAdapter<String> adapterEwallet = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, daftarEwallet);
        adapterEwallet.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEwallet.setAdapter(adapterEwallet);

        spinnerEwallet.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String ewalletTerpilih = daftarEwallet[position];
                String nomor = nomorEwallet.get(ewalletTerpilih);
                tvNomorEwallet.setText(nomor);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnBank.setOnClickListener(v -> toggleMetode(detailBank));
        btnEwallet.setOnClickListener(v -> toggleMetode(detailEwallet));
        btnQris.setOnClickListener(v -> toggleMetode(detailQris));

        // Load data tagihan dari database
        loadDataAdministrasi();

        btnKonfirmasi.setOnClickListener(v -> {
            String inputUang = etNominalBayar.getText().toString().trim();

            if (TextUtils.isEmpty(inputUang)) {
                etNominalBayar.setError("Masukkan nominal dulu!");
                return;
            }

            try {
                double bayar = Double.parseDouble(inputUang);

                // --- 1. CEK VALIDASI: Apakah bayar lebih besar dari sisa tagihan? ---
                if (bayar > sisaTagihan) {
                    etNominalBayar.setError("Nominal melebihi sisa tagihan (Maks: " + formatRupiah(sisaTagihan) + ")");
                    Toast.makeText(this, "Pembayaran terlalu besar! Cek sisa tagihan Anda.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // --- 2. CEK VALIDASI: Apakah bayar 0 atau minus? ---
                if (bayar <= 0) {
                    etNominalBayar.setError("Nominal tidak boleh kosong/nol");
                    return;
                }

                // --- 3. PROSES BAYAR KE SERVER ---
                prosesPembayaran(bayar);

            } catch (NumberFormatException e) {
                etNominalBayar.setError("Input harus angka!");
            }
        });
    }

    private void loadDataAdministrasi() {
        if (npmAktif.isEmpty()) return;

        String url = ApiConfig.BASE_URL + "get_administrasi.php";
        RequestQueue queue = Volley.newRequestQueue(this);

        SharedPreferences sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        final String token = sp.getString("token", "");

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String status = jsonResponse.getString("status");

                        if ("success".equals(status)) {
                            totalTagihan = jsonResponse.getDouble("total_tagihan");
                            nominalTerbayar = jsonResponse.getDouble("nominal_terbayar");
                            sisaTagihan = jsonResponse.getDouble("sisa_tagihan");

                            updateUIStatus();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    // Fallback ke status default
                    updateUIStatus();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("npm", npmAktif);
                params.put("token", token);
                return params;
            }
        };

        queue.add(stringRequest);
    }

    private void updateUIStatus() {
        if (sisaTagihan <= 0) {
            tvStatus.setText("LUNAS");
            tvStatus.setTextColor(Color.parseColor("#4CAF50"));
            toggleMetode(null);
            layoutMetode.setVisibility(View.GONE);
            etNominalBayar.setEnabled(false);
        } else {
            String sisaRupiah = formatRupiah(sisaTagihan);
            tvStatus.setText("KURANG: " + sisaRupiah);
            tvStatus.setTextColor(Color.parseColor("#F44336"));
            layoutMetode.setVisibility(View.VISIBLE);
            etNominalBayar.setEnabled(true);
        }
    }

    private void prosesPembayaran(double bayar) {
        String url = ApiConfig.BASE_URL + "bayar_tagihan.php";
        RequestQueue queue = Volley.newRequestQueue(this);

        SharedPreferences sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        final String token = sp.getString("token", "");

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String status = jsonResponse.getString("status");
                        String message = jsonResponse.getString("message");

                        if ("success".equals(status)) {
                            totalTagihan = jsonResponse.getDouble("total_tagihan");
                            nominalTerbayar = jsonResponse.getDouble("nominal_terbayar");
                            sisaTagihan = jsonResponse.getDouble("sisa_tagihan");

                            updateUIStatus();
                            etNominalBayar.setText("");
                            Toast.makeText(AdministrasiActivity.this, message, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(AdministrasiActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(AdministrasiActivity.this, "Gagal memproses data server.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(AdministrasiActivity.this, "Koneksi ke server gagal! Pembayaran tidak tercatat.", Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("npm", npmAktif);
                params.put("nominal_bayar", String.valueOf(bayar));
                params.put("token", token);
                return params;
            }
        };

        queue.add(stringRequest);
    }

    private void isiDataVirtualAccount() {
        kodeVaBank.put("Bank BCA", "80888");
        kodeVaBank.put("Bank BRI", "88888");
        kodeVaBank.put("Bank Mandiri", "89898");
        kodeVaBank.put("Bank BNI", "88099");
        kodeVaBank.put("Bank Syariah Indonesia (BSI)", "90001");
        kodeVaBank.put("Bank CIMB Niaga", "55000");
        kodeVaBank.put("Bank Danamon", "77000");
        kodeVaBank.put("Bank Permata", "86000");
        kodeVaBank.put("Bank BTN", "99000");
    }

    private void isiDataEwallet() {
        nomorEwallet.put("GoPay", "0822-8152-4360");
        nomorEwallet.put("OVO", "0822-8152-4360");
        nomorEwallet.put("Dana", "0822-8152-4360");
        nomorEwallet.put("ShopeePay", "0822-8152-4360");
        nomorEwallet.put("LinkAja", "0822-8152-4360");
    }

    private void toggleMetode(LinearLayout visibleLayout) {
        detailBank.setVisibility(View.GONE);
        detailEwallet.setVisibility(View.GONE);
        detailQris.setVisibility(View.GONE);
        btnKonfirmasi.setVisibility(View.GONE);

        if (visibleLayout != null) {
            visibleLayout.setVisibility(View.VISIBLE);
            btnKonfirmasi.setVisibility(View.VISIBLE);
        }
    }

    private String formatRupiah(double number) {
        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        formatRupiah.setMaximumFractionDigits(0);
        return formatRupiah.format(number);
    }
}