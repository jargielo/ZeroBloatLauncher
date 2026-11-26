package com.zerobloat.launcher;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewApps;
    private AppAdapter appAdapter;
    private List<AppInfo> allApps = new ArrayList<>();
    private SharedPreferences prefs;
    private Set<String> hiddenApps = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("ZeroPrefs", MODE_PRIVATE);
        hiddenApps = prefs.getStringSet("hidden", new HashSet<>());

        TextView txtDate = findViewById(R.id.textDate);
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault());
        txtDate.setText(sdf.format(new Date()));

        Button btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        recyclerViewApps = findViewById(R.id.recyclerViewApps);
        recyclerViewApps.setLayoutManager(new GridLayoutManager(this, 5));

        loadInstalledApps();

        appAdapter = new AppAdapter(allApps, app -> {
            Intent intent = getPackageManager().getLaunchIntentForPackage(app.packageName);
            if (intent != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "Nie można uruchomić aplikacji", Toast.LENGTH_SHORT).show();
            }
        }, app -> {
            showWithOptionsDialog(app);
        });

        recyclerViewApps.setAdapter(appAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInstalledApps();
    }

    private void loadInstalledApps() {
        allApps.clear();
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(intent, 0);
        
        Intent tvIntent = new Intent(Intent.ACTION_MAIN, null);
        tvIntent.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> tvResolveInfos = pm.queryIntentActivities(tvIntent, 0);
        Set<String> tvPackages = new HashSet<>();
        for (ResolveInfo ri : tvResolveInfos) {
            tvPackages.add(ri.activityInfo.packageName);
        }

        for (ResolveInfo ri : resolveInfos) {
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            if (hiddenApps.contains(pkg)) continue;

            String name = ri.loadLabel(pm).toString();
            boolean isTv = tvPackages.contains(pkg);
            allApps.add(new AppInfo(pkg, name, ri.loadIcon(pm), isTv));
        }

        // Sort: TV apps first, then alphabetical
        Collections.sort(allApps, (a, b) -> {
            if (a.isTvApp && !b.isTvApp) return -1;
            if (!a.isTvApp && b.isTvApp) return 1;
            return a.name.compareToIgnoreCase(b.name);
        });

        if (appAdapter != null) {
            appAdapter.updateList(allApps);
        }
    }

    private void showWithOptionsDialog(AppInfo app) {
        CharSequence[] options = {"Ukryj aplikację", "Informacje systemowe"};
        new AlertDialog.Builder(this)
            .setTitle(app.name)
            .setItems(options, (dialog, which) -> {
                if (which == 0) {
                    hiddenApps.add(app.packageName);
                    prefs.edit().putStringSet("hidden", hiddenApps).apply();
                    loadInstalledApps();
                    Toast.makeText(this, "Ukryto aplikację", Toast.LENGTH_SHORT).show();
                } else if (which == 1) {
                    Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:" + app.packageName));
                    startActivity(intent);
                }
            })
            .show();
    }
}
