package com.zerobloat.launcher

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val title: String,
    val icon: Drawable?,
    var isFavorite: Boolean,
    var isHidden: Boolean
)
