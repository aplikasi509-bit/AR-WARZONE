
package com.arwarzone.game

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.google.ar.core.ArCoreApk

class ArCoreCheckActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var checkButton: Button

    private val handler = Handler(Looper.getMainLooper())
    private var checking = false

    private val bg = Color.rgb(7, 12, 20)
    private val blue = Color.rgb(0, 200, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(139, 158, 178)

    private val timeoutTask = Runnable {
        if (checking) {
            checking = false
            statusText.text =
                "TIMEOUT!\n\n" +
                "ARCORE TIDAK MEMBERIKAN RESPONS.\n\n" +
                "Periksa internet dan layanan Google Play untuk AR."
            checkButton.isEnabled = true
        }
    }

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
            text = "SIAP MEMERIKSA ARCORE"
            textSize = 15f
            setTextColor(blue)
            gravity = Gravity.CENTER
            setPadding(10, 25, 10, 25)
            minHeight = 180
        }

        checkButton = Button(this).apply {
            text = "CHECK ARCORE"
            setOnClickListener {
                checkArCore()
            }
        }

        val backButton = Button(this).apply {
            text = "BACK TO MENU"
            setOnClickListener {
                finish()
            }
        }

        root.addView(title)
        root.addView(statusText)
        root.addView(checkButton)
        root.addView(backButton)

        setContentView(root)

        checkArCore()
    }

    private fun checkArCore() {
        if (checking) return

        checking = true
        checkButton.isEnabled = false

        statusText.text =
            "SEDANG MEMERIKSA...\n\n" +
            "Menghubungi layanan Google ARCore."

        handler.removeCallbacks(timeoutTask)
        handler.postDelayed(timeoutTask, 15000)

        try {
            ArCoreApk.getInstance().checkAvailabilityAsync(this) {
                availability ->

                runOnUiThread {
                    if (isFinishing || isDestroyed || !checking) return@runOnUiThread

                    checking = false
                    handler.removeCallbacks(timeoutTask)
                    checkButton.isEnabled = true

                    statusText.text = when (availability) {

                        ArCoreApk.Availability.SUPPORTED_INSTALLED ->
                            "ARCORE DIDUKUNG!\n\n" +
                            "Layanan AR tersedia dan terpasang.\n\n" +
                            "SIAP UNTUK UJI SESSION."

                        ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED ->
                            "PERANGKAT DIDUKUNG.\n\n" +
                            "ARCORE BELUM TERPASANG."

                        ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD ->
                            "PERANGKAT DIDUKUNG.\n\n" +
                            "ARCORE PERLU DIPERBARUI."

                        ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE ->
                            "PERANGKAT BELUM DIDUKUNG ARCORE."

                        else ->
                            "STATUS BELUM PASTI.\n\n" +
                            "HASIL: $availability\n\n" +
                            "Coba periksa kembali."
                    }
                }
            }
        } catch (e: Exception) {
            checking = false
            handler.removeCallbacks(timeoutTask)
            checkButton.isEnabled = true

            statusText.text =
                "PEMERIKSAAN GAGAL!\n\n" +
                "${e.javaClass.simpleName}\n" +
                "${e.message ?: "Tidak ada detail error"}"
        }
    }

    override fun onDestroy() {
        checking = false
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
