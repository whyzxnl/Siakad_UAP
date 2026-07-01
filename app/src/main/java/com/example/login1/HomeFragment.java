package com.example.login1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.cardview.widget.CardView;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // ============================================================
        // 1. LOGIKA MENAMPILKAN NAMA (TETAP ADA)
        // ============================================================
        TextView tvWelcome = view.findViewById(R.id.tv_welcome);

        if (tvWelcome != null) {
            SharedPreferences sharedPreferences = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            String namaLengkap = sharedPreferences.getString("nama_lengkap", "Mahasiswa");
            tvWelcome.setText("Halo, " + namaLengkap);
        }

        // ============================================================
        // 2. INISIALISASI TOMBOL (MENU)
        // ============================================================
        CardView btnJadwal = view.findViewById(R.id.card_menu_jadwal);
        CardView btnAdmin = view.findViewById(R.id.card_menu_admin);
        CardView btnNilai = view.findViewById(R.id.card_menu_nilai);
        CardView btnDosen = view.findViewById(R.id.card_menu_dosen);
        CardView btnRps = view.findViewById(R.id.card_menu_rps);
        CardView btnAbsensi = view.findViewById(R.id.card_menu_absensi);
        // ... di dalam onCreateView ...

// 1. CARI TOMBOL MATERI
        CardView btnMateri = view.findViewById(R.id.btn_menu_materi);

// 2. BERI AKSI KLIK
        if (btnMateri != null) {
            btnMateri.setOnClickListener(v -> {
                // Pastikan Anda sudah membuat MateriActivity.java
                Intent intent = new Intent(getActivity(), MateriActivity.class);
                startActivity(intent);
            });
        }

        // [UBAH DI SINI] Pastikan ID ini sesuai dengan yang ada di fragment_home.xml
        // Jika Anda mengikuti langkah sebelumnya, ID-nya adalah btn_menu_info
        CardView btnInfo = view.findViewById(R.id.btn_menu_info);
        // Catatan: Jika di XML Anda masih 'card_menu_info', ganti baris di atas jadi R.id.card_menu_info

        // ============================================================
        // 3. LOGIKA KLIK TOMBOL
        // ============================================================

        if (btnJadwal != null) {
            btnJadwal.setOnClickListener(v -> {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new ScheduleFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        if (btnAdmin != null) {
            btnAdmin.setOnClickListener(v -> startActivity(new Intent(getActivity(), AdministrasiActivity.class)));
        }

        if (btnNilai != null) {
            btnNilai.setOnClickListener(v -> startActivity(new Intent(getActivity(), KhsActivity.class)));
        }

        if (btnDosen != null) {
            btnDosen.setOnClickListener(v -> startActivity(new Intent(getActivity(), DosenActivity.class)));
        }

        if (btnRps != null) {
            btnRps.setOnClickListener(v -> startActivity(new Intent(getActivity(), RpsActivity.class)));
        }

        if (btnAbsensi != null) {
            btnAbsensi.setOnClickListener(v -> startActivity(new Intent(getActivity(), AbsensiActivity.class)));
        }

        // [UBAH DI SINI] LOGIKA BARU UNTUK INFO
        if (btnInfo != null) {
            btnInfo.setOnClickListener(v -> {
                // Sekarang membuka Halaman InfoActivity, BUKAN Website lagi
                Intent intent = new Intent(getActivity(), InfoActivity.class);
                startActivity(intent);
            });
        }

        return view;
    }
}