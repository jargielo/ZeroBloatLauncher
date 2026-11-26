package com.zerobloat.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Button
import android.widget.GridView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvClock: TextView
    private lateinit var tvDate: TextView
    private lateinit var btnSettings: Button
    private lateinit var gridViewApps: GridView
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var clockRunnable: Runnable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvClock = findViewById(R.id.tvClock)
        tvDate = findViewById(R.id.tvDate)
        btnSettings = findViewById(R.id.btnSettings)
        gridViewApps = findViewById(R.id.gridViewApps)

        setupClock()

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadApps()
    }

    private fun setupClock() {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFormat = SimpleDateFormat("EEEE, d MMMM", Locale("pl", "PL"))

        clockRunnable = object : Runnable {
            override fun run() {
                val now = Date()
                tvClock.text = timeFormat.format(now)
                tvDate.text = dateFormat.format(now)
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(clockRunnable)
    }

    private fun loadApps() {
        val allApps = loadAllInstalledApps(this)
        val prefs = getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)

        // Filter favorites or show all if no favorites set
        val favoriteApps = allApps.filter { prefs.getBoolean(it.packageName, false) }
        val displayApps = if (favoriteApps.isNotEmpty()) favoriteApps else allApps

        val adapter = AppAdapter(this, displayApps)
        gridViewApps.adapter = adapter

        gridViewAppEvents(displayApps)
    }

    private fun gridViewAppEvents(apps: List<AppInfo>) {
        gridViewApps.setOnItemClickListener { _, _, position, _ ->
            val app = apps[position]
            val intent = packageManager.getLaunchIntentForPackage(app.packageName)
            if (intent != null) {
                startActivity(intent)
            }
        }

        gridViewApps.setOnItemLongClickListener { _, _, position, _ ->
            val app = apps[position]
            showWithOptionsDialog(app)
            true
        }
    }

    private fun showWithOptionsDialog(app: AppInfo) {
        val options = arrayOf("Uruchom", "Informacje o aplikacji", "Ustawienia systemowe")
        AlertDialog.Builder(this)
            .setTitle(app.title)
            .setIcon(app.icon)
            .getItems(options) { _, which ->
                when (which) {
                    0 -> {
                        packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) }
                    }
                    1 -> {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:${app.packageName}")
                        }
                        startActivity(intent)
                    }
                    2 -> {
                        val prefs = getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)
                        val isFav = prefs.getBoolean(app.packageName, false)
                        prefs.edit().putBoolean(app.packageName, !isFav).apply()
                        loadApps()
                    }
                }
            }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(clockRunnable)
    }

    companion object {
        fun loadAllInstalledApps(context: Context): MutableList<AppInfo> {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = pm.queryIntentActivities(intent, 0)
            val appsList = mutableListOf<AppInfo>()
            val prefs = context.getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)

            for (resolveInfo in resolveInfos) {
                val pkgName = resolveInfo.activityInfo.packageName
                if (pkgName == context.packageName) continue
                val label = resolveInfo.loadLabel(pm).toString()
                val icon = resolveInfo.loadIcon(pm)
                val isFav = prefs.getBoolean(pkgName, false)

                appsList.add(AppInfo(pkgName, label, icon, isFav, false))
            }
            return appsList.sortedBy { it.title }.toMutableList()
        }
    }
}
