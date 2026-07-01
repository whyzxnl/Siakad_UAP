package com.example.login1;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.switchmaterial.SwitchMaterial;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private ImageView imgProfile;
    private String currentNpm;

    private ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        String base64 = encodeImageToBase64(selectedImageUri);
                        if (base64 != null) {
                            uploadPhotoToServer(base64);
                        } else {
                            Toast.makeText(getActivity(), "Gagal memproses gambar", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        imgProfile = view.findViewById(R.id.img_profile);
        TextView tvNama = view.findViewById(R.id.tv_profile_name);
        TextView tvNpm = view.findViewById(R.id.tv_profile_npm);
        TextView tvEmail = view.findViewById(R.id.tv_email_mhs);
        TextView tvDosen = view.findViewById(R.id.tv_dosen_wali);
        TextView tvHp = view.findViewById(R.id.tv_nomor_hp);
        TextView tvProdi    = view.findViewById(R.id.tv_program_studi);
        TextView tvFakultas = view.findViewById(R.id.tv_fakultas);
        TextView tvSemester = view.findViewById(R.id.tv_semester);

        Button btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        Button btnLogout = view.findViewById(R.id.btn_logout);
        SwitchMaterial switchDarkMode = view.findViewById(R.id.switch_dark_mode);

        SharedPreferences sp = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);

        String nama         = sp.getString("nama_lengkap", "Mahasiswa");
        currentNpm          = sp.getString("npm_aktif", "00000000");
        String dosenWali    = sp.getString("dosen_wali_mhs", "-");
        String nomorHp      = sp.getString("nomor_hp_mhs", "-");
        String email        = sp.getString("email_mhs", currentNpm + "@student.aisyah.ac.id");
        String prodi        = sp.getString("program_studi", "Teknik Informatika");
        String fakultas     = sp.getString("fakultas_mhs", "Fakultas Ilmu Komputer");
        String semester     = sp.getString("semester_mhs", "1");

        if (tvNama != null)     tvNama.setText(nama);
        if (tvNpm != null)      tvNpm.setText("NPM: " + currentNpm);
        if (tvEmail != null)    tvEmail.setText(email);
        if (tvDosen != null)    tvDosen.setText(dosenWali);
        if (tvHp != null)       tvHp.setText(nomorHp);
        if (tvProdi != null)    tvProdi.setText(prodi);
        if (tvFakultas != null) tvFakultas.setText(fakultas);
        if (tvSemester != null) tvSemester.setText("Semester " + semester);

        if (imgProfile != null) {
            loadFotoProfil();
            imgProfile.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                galleryLauncher.launch(intent);
            });
        }

        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        }

        if (switchDarkMode != null) {
            int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            switchDarkMode.setChecked(currentNightMode == Configuration.UI_MODE_NIGHT_YES);
            switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                else AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> logoutUser(sp));
        }

        return view;
    }

    private void logoutUser(SharedPreferences sp) {
        String url = ApiConfig.BASE_URL + "logout.php";
        String token = sp.getString("token", "");

        Toast.makeText(getActivity(), "Mengeluarkan akun...", Toast.LENGTH_SHORT).show();

        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> clearLocalSessionAndRedirect(sp),
                error -> clearLocalSessionAndRedirect(sp)
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("npm", currentNpm);
                p.put("token", token);
                return p;
            }
        };
        MySingleton.getInstance(getActivity()).addToRequestQueue(req);
    }

    private void clearLocalSessionAndRedirect(SharedPreferences sp) {
        SharedPreferences.Editor editor = sp.edit();
        editor.clear();
        editor.apply();

        Toast.makeText(getActivity(), "Berhasil Logout!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(getActivity(), MainActivity.class);
        startActivity(intent);
        if (getActivity() != null) getActivity().finish();
    }

    private void showEditProfileDialog() {
        Context context = getActivity();
        if (context == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit Profil");

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        SharedPreferences sp = context.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String currentEmail = sp.getString("email_mhs", "");
        String currentHp = sp.getString("nomor_hp_mhs", "");

        final EditText etEmail = new EditText(context);
        etEmail.setHint("Email Kampus");
        etEmail.setText(currentEmail);
        layout.addView(etEmail);

        final EditText etHp = new EditText(context);
        etHp.setHint("Nomor Handphone");
        etHp.setText(currentHp);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 20, 0, 0);
        etHp.setLayoutParams(params);
        layout.addView(etHp);

        builder.setView(layout);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String newEmail = etEmail.getText().toString().trim();
            String newHp = etHp.getText().toString().trim();
            if (newEmail.isEmpty() || newHp.isEmpty()) {
                Toast.makeText(context, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                Toast.makeText(context, "Format email tidak valid!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newHp.matches("\\d+") || newHp.length() < 10) {
                Toast.makeText(context, "Nomor HP tidak valid (harus angka, minimal 10 digit)!", Toast.LENGTH_SHORT).show();
                return;
            }
            updateProfileOnServer(newEmail, newHp);
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void updateProfileOnServer(String email, String hp) {
        String url = ApiConfig.BASE_URL + "update_profile.php";
        SharedPreferences sp = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String token = sp.getString("token", "");

        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        Toast.makeText(getActivity(), json.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(json.getString("status"))) {
                            SharedPreferences.Editor editor = sp.edit();
                            editor.putString("email_mhs", email);
                            editor.putString("nomor_hp_mhs", hp);
                            editor.apply();

                            TextView tvEmail = getView().findViewById(R.id.tv_email_mhs);
                            TextView tvHp = getView().findViewById(R.id.tv_nomor_hp);
                            if (tvEmail != null) tvEmail.setText(email);
                            if (tvHp != null) tvHp.setText(hp);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(getActivity(), "Gagal memperbarui profil!", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("npm", currentNpm);
                p.put("token", token);
                p.put("email", email);
                p.put("nomor_hp", hp);
                return p;
            }
        };
        MySingleton.getInstance(getActivity()).addToRequestQueue(req);
    }

    private String encodeImageToBase64(Uri uri) {
        try {
            InputStream inputStream = getActivity().getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (bitmap == null) return null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);
            byte[] imageBytes = baos.toByteArray();
            return Base64.encodeToString(imageBytes, Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void uploadPhotoToServer(String base64Image) {
        String url = ApiConfig.BASE_URL + "upload_photo.php";
        SharedPreferences sp = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String token = sp.getString("token", "");

        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        Toast.makeText(getActivity(), json.getString("message"), Toast.LENGTH_SHORT).show();
                        if ("success".equals(json.getString("status"))) {
                            String newPhotoUrl = json.getString("foto_profil");
                            SharedPreferences.Editor editor = sp.edit();
                            editor.putString("foto_profil_mhs", newPhotoUrl);
                            editor.apply();
                            loadFotoProfil();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getActivity(), "Error parsing response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(getActivity(), "Gagal mengunggah foto ke server!", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("npm", currentNpm);
                p.put("token", token);
                p.put("photo_base64", base64Image);
                return p;
            }
        };
        MySingleton.getInstance(getActivity()).addToRequestQueue(req);
    }

    private void loadFotoProfil() {
        if (imgProfile == null) return;
        SharedPreferences sp = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String filename = sp.getString("foto_profil_mhs", "");

        if (filename != null && !filename.trim().isEmpty()) {
            String imageUrl = ApiConfig.BASE_URL + "uploads/" + filename;
            ImageRequest request = new ImageRequest(imageUrl,
                bitmap -> imgProfile.setImageBitmap(bitmap),
                0, 0, ImageView.ScaleType.CENTER_CROP, Bitmap.Config.RGB_565,
                error -> setFotoBawaanUnik()
            );
            MySingleton.getInstance(getActivity()).addToRequestQueue(request);
        } else {
            setFotoBawaanUnik();
        }
    }

    private void setFotoBawaanUnik() {
        try {
            Context context = getActivity();
            if (context == null) return;
            int resId = context.getResources().getIdentifier("foto_" + currentNpm, "drawable", context.getPackageName());
            if (resId != 0) {
                imgProfile.setImageResource(resId);
            } else {
                imgProfile.setImageResource(android.R.drawable.sym_def_app_icon);
            }
        } catch (Exception e) {
            imgProfile.setImageResource(android.R.drawable.sym_def_app_icon);
        }
    }
}