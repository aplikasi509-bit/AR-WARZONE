
package com.arwarzone.game

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Session

class ArCoreCheckActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var testButton: Button

    private var arSession: Session? = null
    private var sessionStarted = false

    private val bg = Color.rgb(7, 12, 20)
    private val blue = Color.rgb(0, 200, 255)
    private val white = Color.WHITE

    companion object {
        private const val CAMERA_PERMISSION_CODE = 101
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
            text = "AR WARZONE\nAR SESSION TEST"
            textSize = 25f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 30)
        }

        statusText = TextView(this).apply {
            text = "SIAP UJI AR SESSION"
            textSize = 16f
            setTextColor(blue)
            gravity = Gravity.CENTER
            setPadding(10, 25, 10, 25)
            minHeight = 200
        }

        testButton = Button(this).apply {
            text = "START AR SESSION"
            setOnClickListener {
                startArTest()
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
        root.addView(testButton)
        root.addView(backButton)

        setContentView(root)
    }

    private fun startArTest() {
        if (checkSelfPermission(Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )

            statusText.text = "MENUNGGU IZIN KAMERA..."
            return
        }

        testButton.isEnabled = false
        statusText.text = "MEMERIKSA ARCORE..."

        try {
            if (arSession == null) {
                val availability =
                    ArCoreApk.getInstance().checkAvailability(this)

                if (availability !=
                    ArCoreApk.Availability.SUPPORTED_INSTALLED
                ) {
                    statusText.text =
                        "ARCORE BELUM SIAP.\n\n$availability"

                    testButton.isEnabled = true
                    return
                }

                statusText.text = "MEMBUAT AR SESSION..."
                arSession = Session(this)
            }

            statusText.text = "MENJALANKAN AR SESSION..."

            arSession?.resume()
            sessionStarted = true

            statusText.text =
                "AR SESSION BERHASIL!\n\n" +
                "ARCore Session berhasil dibuat dan dijalankan.\n\n" +
                "KAMERA SIAP UNTUK TAHAP BERIKUTNYA."

            testButton.text = "SESSION BERHASIL"

        } catch (e: Exception) {
            closeSession()

            statusText.text =
                "AR SESSION GAGAL!\n\n" +
                "${e.javaClass.simpleName}\n\n" +
                "${e.message ?: "Tidak ada detail error"}"

            testButton.isEnabled = true
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                startArTest()
            } else {
                statusText.text =
                    "IZIN KAMERA DITOLAK.\n\n" +
                    "Izinkan kamera untuk menguji AR Session."

                testButton.isEnabled = true
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (arSession != null &&
            checkSelfPermission(Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            try {
                arSession?.resume()
                sessionStarted = true
            } catch (e: Exception) {
                statusText.text =
                    "GAGAL MELANJUTKAN SESSION:\n${e.message}"

                testButton.isEnabled = true
            }
        }
    }

    private fun closeSession() {
        try {
            if (sessionStarted) {
                arSession?.pause()
            }
        } catch (_: Exception) {
        }

        try {
            arSession?.close()
        } catch (_: Exception) {
        }

        arSession = null
        sessionStarted = false
    }

    override fun onPause() {
        try {
            if (sessionStarted) {
                arSession?.pause()
                sessionStarted = false
            }
        } catch (_: Exception) {
        }

        super.onPause()
    }

    override fun onDestroy() {
        closeSession()
        super.onDestroy()
    }
}
