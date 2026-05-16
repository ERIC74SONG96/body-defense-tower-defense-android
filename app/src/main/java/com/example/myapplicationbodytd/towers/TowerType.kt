package com.example.myapplicationbodytd.towers

import android.graphics.Color

enum class TowerType(
    val cost: Int,
    val color: Int
) {
    BASIC(50, Color.parseColor("#3498DB")),    // Bleu clair
    SNIPER(100, Color.parseColor("#E74C3C")),   // Rouge vif
    RAPID(75, Color.parseColor("#2ECC71"))     // Vert vif
} 