package com.example.login1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Intent; // Import Intent
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler; // Import Handler untuk delay
import android.widget.TextView;
import android.widget.Toast;

import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class FaceVerificationActivity extends AppCompatActivity implements FaceBlinkAnalyzer.BlinkListener {

    private static final int REQUEST_CODE_PERMISSIONS = 10;
    private final String[] REQUIRED_PERMISSIONS = new String[] { Manifest.permission.CAMERA };

    private PreviewView viewFinder;
    private TextView tvInstruction;
    private ImageCapture imageCapture;

    private ImageAnalysis imageAnalysis;
    private ProcessCameraProvider cameraProvider;
    private ExecutorService cameraExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_face_verification);

        viewFinder = findViewById(R.id.viewFinder);
        tvInstruction = findViewById(R.id.tv_instruction);

        cameraExecutor = Executors.newSingleThreadExecutor();

        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(viewFinder.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(cameraExecutor, new FaceBlinkAnalyzer(this));

                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                        .build();

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Gagal memulai kamera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }


    @Override
    public void onBlinkDetected() {
        runOnUiThread(() -> {
            tvInstruction.setText("Mencocokkan Wajah...");
            Toast.makeText(this, "Wajah Terverifikasi! Masuk ke Sistem...", Toast.LENGTH_SHORT).show();
            
            String url = ApiConfig.BASE_URL + "face_login.php";
            com.android.volley.toolbox.StringRequest req = new com.android.volley.toolbox.StringRequest(
                    com.android.volley.Request.Method.POST, url,
                    response -> {
                        try {
                            org.json.JSONObject json = new org.json.JSONObject(response);
                            String status = json.getString("status");
                            if ("success".equals(status)) {
                                org.json.JSONObject mhs = json.getJSONObject("mahasiswa");
                                
                                android.content.SharedPreferences sp = getSharedPreferences("UserSession", android.content.Context.MODE_PRIVATE);
                                android.content.SharedPreferences.Editor editor = sp.edit();
                                editor.putString("nama_lengkap",   mhs.getString("nama_lengkap"));
                                editor.putString("npm_aktif",       mhs.getString("npm"));
                                editor.putString("email_mhs",       mhs.optString("email", "-"));
                                editor.putString("nomor_hp_mhs",    mhs.optString("nomor_hp", "-"));
                                editor.putString("program_studi",   mhs.optString("program_studi", "-"));
                                editor.putString("fakultas_mhs",    mhs.optString("fakultas", "-"));
                                editor.putString("dosen_wali_mhs",  mhs.getString("dosen_wali"));
                                editor.putString("semester_mhs",    mhs.optString("semester", "1"));
                                editor.putString("foto_profil_mhs", mhs.optString("foto_profil", ""));
                                editor.putString("token",           json.getString("token"));
                                editor.apply();

                                tvInstruction.setText("Login Berhasil! Mengalihkan...");

                                if (cameraProvider != null) {
                                    cameraProvider.unbindAll();
                                }

                                new android.os.Handler().postDelayed(() -> {
                                    Intent intent = new Intent(FaceVerificationActivity.this, DashboardActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                }, 1000);
                            } else {
                                tvInstruction.setText("Akses Ditolak!");
                                Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show();
                            }
                        } catch (org.json.JSONException e) {
                            e.printStackTrace();
                            tvInstruction.setText("Error Respon Server!");
                        }
                    },
                    error -> {
                        tvInstruction.setText("Koneksi Server Gagal!");
                        Toast.makeText(this, "Gagal terhubung ke server!", Toast.LENGTH_SHORT).show();
                    }
            ) {
                @Override
                protected java.util.Map<String, String> getParams() {
                    java.util.Map<String, String> p = new java.util.HashMap<>();
                    p.put("npm", "230201061"); // Default user for biometric testing
                    return p;
                }
            };
            MySingleton.getInstance(this).addToRequestQueue(req);
        });
    }


    private boolean allPermissionsGranted() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                startCamera();
            } else {
                Toast.makeText(this, "Izin kamera tidak diberikan.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }
}