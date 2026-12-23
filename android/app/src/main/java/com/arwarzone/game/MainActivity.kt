package com.arwarzone.game

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button

class MainActivity : Activity() {

    private val bg = Color.rgb(8, 13, 24)
    private val blue = Color.rgb(0, 190, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 30, 28, 30)
            setBackgroundColor(bg)
        }

        val logo = TextView(this).apply {
            text = "AR WARZONE"
            textSize = 34f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "AUGMENTED REALITY TACTICAL SHOOTER"
            textSize = 10f
            setTextColor(blue)
            gravity = Gravity.CENTER
        }

        root.addView(logo)
        root.addView(subtitle)

        val spacer = LinearLayout(this).apply {}
        root.addView(spacer,
            LinearLayout.LayoutParams(1, 70))

        addMenu(root, "▶  PLAY", "MODE SELECTION")
        addMenu(root, "⚔  MULTIPLAYER", "ONLINE BATTLE")
        addMenu(root, "🎯  TRAINING", "PRACTICE MODE")
        addMenu(root, "⚙  SETTINGS", "GAME CONFIGURATION")

        val footer = TextView(this).apply {
            text = "AR WARZONE • VERSION 1.0"
            textSize = 10f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }

        root.addView(footer)

        setContentView(root)
    }

    private fun addMenu(
        root: LinearLayout,
        title: String,
        description: String
    ) {
        val button = Button(this).apply {
            text = "$title\n$description"
            textSize = 13f
            setTextColor(Color.WHITE)
            isAllCaps = false
            setBackgroundColor(Color.rgb(18, 42, 65))
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            76
        )

        params.setMargins(0, 9, 0, 9)

        root.addView(button, params)
    }
}
