package com.zerobloat.launcher

import android.content.Context
import android.os.Bundle
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var appList: MutableList<AppInfo>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        listView = findViewById(R.id.listViewAllApps)
        appList = MainActivity.loadAllInstalledApps(this)

        val adapter = SettingsAdapter(this, appList) { app ->
            saveFavoriteState(app.packageName, app.isFavorite)
        }
        listView.adapter = adapter
    }

    private fun saveFavoriteState(packageName: String, isFavorite: Boolean) {
        val prefs = getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean(packageName, isFavorite).apply()
    }
}
