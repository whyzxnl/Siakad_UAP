package com.example.login1;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ScheduleFragment extends Fragment {

    private LinearLayout containerScheduleList;
    private String npmAktif;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_schedule, container, false);

        containerScheduleList = view.findViewById(R.id.container_schedule_list);

        SharedPreferences sp = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        npmAktif = sp.getString("npm_aktif", "");

        if (!npmAktif.isEmpty()) {
            loadScheduleFromServer();
        }

        return view;
    }

    private void loadScheduleFromServer() {
        String url = ApiConfig.BASE_URL + "get_schedule.php";
        RequestQueue queue = Volley.newRequestQueue(getContext());

        SharedPreferences sp = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        final String token = sp.getString("token", "");

        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if ("success".equals(json.getString("status"))) {
                            JSONArray arr = json.getJSONArray("schedule");
                            if (arr.length() > 0) {
                                // Clear static items if we have database data
                                if (containerScheduleList != null) {
                                    containerScheduleList.removeAllViews();
                                }
                                String currentDay = "";
                                for (int i = 0; i < arr.length(); i++) {
                                    JSONObject item = arr.getJSONObject(i);
                                    String hari = item.getString("hari");
                                    String matkul = item.getString("mata_kuliah");
                                    String waktu = item.getString("waktu");
                                    String ruangan = item.getString("ruangan");
                                    String dosen = item.optString("nama_dosen", "Dosen Pembimbing");

                                    // If day changes, add header for that day
                                    if (!hari.equalsIgnoreCase(currentDay)) {
                                        currentDay = hari;
                                        addDayHeader(containerScheduleList, currentDay.toUpperCase());
                                    }

                                    buildScheduleCard(containerScheduleList, matkul, waktu, ruangan, dosen, currentDay);
                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    // Fallback to static XML layout (do nothing to container, leaving XML defaults)
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Koneksi gagal! Menggunakan jadwal offline.", Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("npm", npmAktif);
                params.put("token", token);
                return params;
            }
        };

        queue.add(req);
    }

    private void addDayHeader(LinearLayout parent, String dayName) {
        if (getContext() == null) return;
        TextView tv = new TextView(getContext());
        tv.setText(dayName);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(getResources().getColor(R.color.text_primary));
        tv.setTextSize(14);
        
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dpToPx(16), 0, dpToPx(8));
        tv.setLayoutParams(lp);
        
        parent.addView(tv);
    }

    private void buildScheduleCard(LinearLayout parent, String matkul, String waktu, String ruangan, String dosen, String hari) {
        if (getContext() == null) return;
        CardView card = new CardView(getContext());
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.setMargins(0, 0, 0, dpToPx(12));
        card.setLayoutParams(clp);
        card.setRadius(dpToPx(12));
        card.setCardBackgroundColor(getResources().getColor(R.color.bg_card));
        card.setCardElevation(dpToPx(2));

        LinearLayout horizontalLayout = new LinearLayout(getContext());
        horizontalLayout.setOrientation(LinearLayout.HORIZONTAL);
        horizontalLayout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
        horizontalLayout.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout timeBox = new LinearLayout(getContext());
        LinearLayout.LayoutParams tblp = new LinearLayout.LayoutParams(dpToPx(60), dpToPx(60));
        timeBox.setLayoutParams(tblp);
        timeBox.setGravity(Gravity.CENTER);
        timeBox.setOrientation(LinearLayout.VERTICAL);

        int timeBoxBgColor;
        int timeBoxTextColor;
        switch (hari.toLowerCase()) {
            case "senin":
                timeBoxBgColor = 0xFFE3F2FD;
                timeBoxTextColor = 0xFF2196F3;
                break;
            case "selasa":
                timeBoxBgColor = 0xFFE0F2F1;
                timeBoxTextColor = 0xFF009688;
                break;
            case "rabu":
                timeBoxBgColor = 0xFFFFF3E0;
                timeBoxTextColor = 0xFFFF9800;
                break;
            case "kamis":
                timeBoxBgColor = 0xFFF3E5F5;
                timeBoxTextColor = 0xFF9C27B0;
                break;
            case "jumat":
                timeBoxBgColor = 0xFFFBE9E7;
                timeBoxTextColor = 0xFFFF5722;
                break;
            default:
                timeBoxBgColor = 0xFFE8EAF6;
                timeBoxTextColor = 0xFF3F51B5;
                break;
        }
        timeBox.setBackgroundColor(timeBoxBgColor);

        String startTime = "08:00";
        String endTime = "10:00";
        if (waktu.contains("-")) {
            String[] parts = waktu.split("-");
            if (parts.length >= 2) {
                startTime = parts[0].trim();
                endTime = parts[1].trim();
            }
        } else {
            startTime = waktu;
            endTime = "";
        }

        TextView tvStart = new TextView(getContext());
        tvStart.setText(startTime);
        tvStart.setTypeface(null, Typeface.BOLD);
        tvStart.setTextColor(timeBoxTextColor);
        tvStart.setTextSize(12);

        TextView tvEnd = new TextView(getContext());
        tvEnd.setText(endTime);
        tvEnd.setTextColor(timeBoxTextColor);
        tvEnd.setTextSize(10);

        timeBox.addView(tvStart);
        if (!endTime.isEmpty()) {
            timeBox.addView(tvEnd);
        }

        LinearLayout details = new LinearLayout(getContext());
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dlp.setMargins(dpToPx(16), 0, 0, 0);
        details.setLayoutParams(dlp);
        details.setOrientation(LinearLayout.VERTICAL);

        TextView tvMatkul = new TextView(getContext());
        tvMatkul.setText(matkul);
        tvMatkul.setTypeface(null, Typeface.BOLD);
        tvMatkul.setTextColor(getResources().getColor(R.color.text_primary));
        tvMatkul.setTextSize(16);

        TextView tvRuang = new TextView(getContext());
        tvRuang.setText("Ruang: " + ruangan);
        tvRuang.setTextColor(getResources().getColor(R.color.text_secondary));
        tvRuang.setTextSize(12);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, dpToPx(4), 0, 0);
        tvRuang.setLayoutParams(rlp);

        TextView tvDosen = new TextView(getContext());
        tvDosen.setText("Dosen: " + dosen);
        tvDosen.setTextColor(getResources().getColor(R.color.text_secondary));
        tvDosen.setTextSize(12);

        details.addView(tvMatkul);
        details.addView(tvRuang);
        details.addView(tvDosen);

        horizontalLayout.addView(timeBox);
        horizontalLayout.addView(details);
        card.addView(horizontalLayout);

        parent.addView(card);
    }

    private int dpToPx(int dp) {
        if (getContext() == null) return dp;
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}