package com.zerobloat.launcher

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView

class SettingsAdapter(private val context: Context, private val apps: List<AppInfo>, private val onToggle: (AppInfo) -> Unit) : BaseAdapter() {

    override fun getCount(): Int = apps.size
    override fun getItem(position: Int): Any = apps[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_setting_app, parent, false)
        val app = apps[position]

        val ivIcon = view.findViewById<ImageView>(R.id.tvSettingIcon)
        val tvName = view.findViewById<TextView>(R.id.tvSettingName)
        val cbFav = view.findViewById<CheckBox>(R.id.cbFavorite)

        ivIcon.setImageDrawable(app.icon)
        tvName.text = app.title
        cbFav.isChecked = app.isFavorite

        cbFav.setOnClickListener {
            app.isFavorite = cbFav.isChecked
            onToggle(app)
        }

        return view
    }
}
