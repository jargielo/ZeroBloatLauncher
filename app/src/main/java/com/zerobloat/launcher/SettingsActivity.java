package com.zerobloat.launcher;

import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        TextView txtSysInfo = findViewById(R.id.txtSysInfo);
        String info = "Model urządzenia: " + Build.MODEL + "\n" +
                "Producent: " + Build.MANUFACTURER + "\n" +
                "Wersja Androida: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n" +
                "ZeroBloatLauncher v1.0 (Android TV)";
        txtSysInfo.setText(info);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }
}
