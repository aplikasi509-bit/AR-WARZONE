
package com.arwarzone.game

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.google.ar.core.ArCoreApk

class ArCoreCheckActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var checkButton: Button

    private val bg = Color.rgb(7, 12, 20)
    private val blue = Color.rgb(0, 200, 255)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(bg)
        }

        val title = TextView(this).apply {
            text = "AR WARZONE\nARCORE DIAGNOSTIC"
            textSize = 25f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 30)
        }

        statusText = TextView(this).apply {
            text = "MEMULAI PEMERIKSAAN..."
            textSize = 15f
            setTextColor(blue)
            gravity = Gravity.CENTER
            setPadding(10, 25, 10, 25)
        }

        checkButton = Button(this).apply {
            text = "CHECK ARCORE"
            setOnClickListener {
                checkArCore()
            }
        }

        root.addView(title)
        root.addView(statusText)
        root.addView(checkButton)

        setContentView(root)

        checkArCore()
    }

    private fun checkArCore() {
        statusText.text = "MENGHUBUNGI LAYANAN ARCORE..."
        checkButton.isEnabled = false

        try {
            ArCoreApk.getInstance().checkAvailabilityAsync(this) {
                availability ->

                checkButton.isEnabled = true

                when (availability) {

                    ArCoreApk.Availability.SUPPORTED_INSTALLED -> {
                        statusText.text =
                            "ARCORE DIDUKUNG!\n\n" +
                            "Layanan AR tersedia dan terpasang.\n\n" +
                            "PERANGKAT SIAP UNTUK UJI SESSION."
                    }

                    ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED -> {
                        statusText.text =
                            "PERANGKAT DIDUKUNG.\n\n" +
                            "ARCORE BELUM TERPASANG."
                    }

                    ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD -> {
                        statusText.text =
                            "PERANGKAT DIDUKUNG.\n\n" +
                            "ARCORE PERLU DIPERBARUI."
                    }

                    ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> {
                        statusText.text =
                            "PERANGKAT BELUM DIDUKUNG ARCORE."
                    }

                    else -> {
                        statusText.text =
                            "STATUS BELUM DAPAT DIPASTIKAN.\n\n" +
                            "Periksa internet dan coba kembali."
                    }
                }
            }
        } catch (e: Exception) {
            checkButton.isEnabled = true
            statusText.text =
                "PEMERIKSAAN GAGAL:\n${e.message}"
        }
    }
}
