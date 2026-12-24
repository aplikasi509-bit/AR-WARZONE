
package com.arwarzone.game

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Frame
import com.google.ar.core.Session
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class ArCoreCheckActivity : Activity() {

    private lateinit var glView: GLSurfaceView
    private lateinit var renderer: CameraRenderer
    private lateinit var statusText: TextView
    private lateinit var hudOverlay: FrameLayout

    private var arSession: Session? = null
    private var sessionStarted = false

    private val bg = Color.rgb(7, 12, 20)

    companion object {
        private const val CAMERA_PERMISSION_CODE = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

renderer = CameraRenderer(
    onError = { message ->
        runOnUiThread {
            statusText.text = message
        }
    },
    rotationProvider = {
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.rotation
    }
)

        glView = GLSurfaceView(this).apply {
            setEGLContextClientVersion(2)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }

        val root = FrameLayout(this).apply {
            setBackgroundColor(bg)
        }

        root.addView(
            glView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        statusText = TextView(this).apply {
            text = "AR WARZONE\nTEKAN START CAMERA"
            textSize = 17f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
            setPadding(20, 20, 20, 20)
            setBackgroundColor(Color.argb(150, 0, 0, 0))
        }

        val statusParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP
        )

        root.addView(statusText, statusParams)

        val startButton = Button(this).apply {
            text = "START AR CAMERA"
            setOnClickListener {
                startArCamera()
            }
        }

        val startParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM
        ).apply {
            setMargins(25, 0, 25, 100)
        }

        root.addView(startButton, startParams)

        val backButton = Button(this).apply {
            text = "BACK TO MENU"
            setOnClickListener {
                closeSession()
                finish()
            }
        }

        val backParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM
        ).apply {
            setMargins(25, 0, 25, 25)
        }

        root.addView(backButton, backParams)

hudOverlay = FrameLayout(this).apply {
    isClickable = false
    visibility = View.GONE
}

root.addView(
    hudOverlay,
    FrameLayout.LayoutParams(
        FrameLayout.LayoutParams.MATCH_PARENT,
        FrameLayout.LayoutParams.MATCH_PARENT
    )
)

setContentView(root)

    }

private fun dp(value: Int): Int {
    return (value * resources.displayMetrics.density).toInt()
}

private fun createHudButton(
    label: String,
    color: Int,
    width: Int,
    height: Int
): TextView {

    return TextView(this).apply {
        text = label
        textSize = 13f
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        isClickable = true
        setPadding(8, 8, 8, 8)

        background = GradientDrawable().apply {
            setColor(Color.argb(190, 5, 15, 25))
            setStroke(2, color)
            cornerRadius = 14f
        }

        elevation = 8f
        layoutParams = FrameLayout.LayoutParams(
            width,
            height
        )
    }
}

private fun setupHud() {

    hudOverlay.removeAllViews()

    // CROSSHAIR - TENGAH
    val crosshair = TextView(this).apply {
        text = "+"
        textSize = 42f
        setTextColor(Color.CYAN)
        gravity = Gravity.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    hudOverlay.addView(
        crosshair,
        FrameLayout.LayoutParams(
            dp(60),
            dp(60),
            Gravity.CENTER
        )
    )

    // GANTI SENJATA - KIRI TENGAH
    val switchWeapon = createHudButton(
        "GANTI\nSENJATA",
        Color.CYAN,
        dp(95),
        dp(65)
    )

    val switchParams = FrameLayout.LayoutParams(
        dp(95),
        dp(65),
        Gravity.CENTER_VERTICAL or Gravity.START
    ).apply {
        leftMargin = dp(15)
    }

    hudOverlay.addView(switchWeapon, switchParams)

    // GRANAT - KANAN TENGAH
    val grenade = createHudButton(
        "GRANAT",
        Color.YELLOW,
        dp(85),
        dp(60)
    )

    val grenadeParams = FrameLayout.LayoutParams(
        dp(85),
        dp(60),
        Gravity.CENTER_VERTICAL or Gravity.END
    ).apply {
        rightMargin = dp(15)
    }

    hudOverlay.addView(grenade, grenadeParams)

    // TEMBAK - KANAN BAWAH
    val fire = createHudButton(
        "TEMBAK",
        Color.RED,
        dp(110),
        dp(75)
    )

    val fireParams = FrameLayout.LayoutParams(
        dp(110),
        dp(75),
        Gravity.BOTTOM or Gravity.END
    ).apply {
        rightMargin = dp(20)
        bottomMargin = dp(110)
    }

    hudOverlay.addView(fire, fireParams)

    // LOADOUT - BAWAH TENGAH
    val loadout = createHudButton(
        "LOADOUT\nSENJATA 1  |  SENJATA 2",
        Color.GREEN,
        dp(230),
        dp(60)
    )

    val loadoutParams = FrameLayout.LayoutParams(
        dp(230),
        dp(60),
        Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
    ).apply {
        bottomMargin = dp(20)
    }

    hudOverlay.addView(loadout, loadoutParams)

    // RELOAD - KIRI ATAS
    val reload = createHudButton(
        "RELOAD",
        Color.CYAN,
        dp(90),
        dp(50)
    )

    val reloadParams = FrameLayout.LayoutParams(
        dp(90),
        dp(50),
        Gravity.TOP or Gravity.START
    ).apply {
        leftMargin = dp(15)
        topMargin = dp(100)
    }

    hudOverlay.addView(reload, reloadParams)

    switchWeapon.setOnClickListener {
        statusText.text = "GANTI SENJATA"
    }

    grenade.setOnClickListener {
        statusText.text = "GRANAT DIPILIH"
    }

    fire.setOnClickListener {
        statusText.text = "TEMBAK!"
    }

    loadout.setOnClickListener {
        statusText.text = "LOADOUT: SENJATA 1 / 2"
    }

    reload.setOnClickListener {
        statusText.text = "RELOAD"
    }
}

    private fun startArCamera() {

        if (arSession != null && sessionStarted) {
            statusText.text = "AR CAMERA SUDAH AKTIF"
            return
        }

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

        statusText.text = "MEMERIKSA ARCORE..."

        try {
            val availability =
                ArCoreApk.getInstance().checkAvailability(this)

            if (availability !=
                ArCoreApk.Availability.SUPPORTED_INSTALLED
            ) {
                statusText.text =
                    "ARCORE BELUM SIAP\n\n$availability"
                return
            }

            if (arSession == null) {
                statusText.text = "MEMBUAT AR SESSION..."
                arSession = Session(this)
            }

            statusText.text = "MEMBUKA KAMERA AR..."

            arSession?.resume()
            sessionStarted = true

renderer.attachSession(arSession)

setupHud()
hudOverlay.visibility = View.VISIBLE

statusText.text =
    "AR CAMERA AKTIF\n\n" +
    "KAMERA BELAKANG SIAP"

        } catch (e: Exception) {
            closeSession()

            statusText.text =
                "AR CAMERA GAGAL\n\n" +
                "${e.javaClass.simpleName}\n" +
                "${e.message ?: "Tidak ada detail error"}"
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
                startArCamera()
            } else {
                statusText.text = "IZIN KAMERA DITOLAK"
            }
        }
    }

    override fun onResume() {
        super.onResume()

        glView.onResume()

        if (arSession != null &&
            checkSelfPermission(Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            try {
                arSession?.resume()
                sessionStarted = true
            } catch (e: Exception) {
                statusText.text =
                    "GAGAL MELANJUTKAN AR:\n${e.message}"
            }
        }
    }

    private fun closeSession() {
        renderer.attachSession(null)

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
        glView.onPause()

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

private class CameraRenderer(
    private val onError: (String) -> Unit,
    private val rotationProvider: () -> Int
) : GLSurfaceView.Renderer {

    @Volatile
    private var session: Session? = null

    private var assignedSession: Session? = null
    private var textureId = -1
    private var program = 0

@Volatile
private var surfaceWidth = 0

@Volatile
private var surfaceHeight = 0

private var lastDisplayRotation = -1
private var lastGeometrySession: Session? = null

    private var positionHandle = 0
    private var textureHandle = 0
    private var samplerHandle = 0

    private val vertices = floatBuffer(
        floatArrayOf(
            -1f, -1f,
             1f, -1f,
            -1f,  1f,
             1f,  1f
        )
    )

    private val originalUvs = floatBuffer(
        floatArrayOf(
            0f, 0f,
            1f, 0f,
            0f, 1f,
            1f, 1f
        )
    )

    private val transformedUvs = floatBuffer(
        FloatArray(8)
    )

    fun attachSession(newSession: Session?) {
        session = newSession
    }

    override fun onSurfaceCreated(
        gl: GL10?,
        config: EGLConfig?
    ) {
        GLES20.glClearColor(0f, 0f, 0f, 1f)

        textureId = createCameraTexture()
        program = createProgram()

        positionHandle =
            GLES20.glGetAttribLocation(program, "a_Position")

        textureHandle =
            GLES20.glGetAttribLocation(program, "a_TexCoord")

        samplerHandle =
            GLES20.glGetUniformLocation(program, "s_Texture")

        assignedSession = null
    }

override fun onSurfaceChanged(
    gl: GL10?,
    width: Int,
    height: Int
) {
    GLES20.glViewport(0, 0, width, height)

    surfaceWidth = width
    surfaceHeight = height

    lastDisplayRotation = -1
    lastGeometrySession = null
}

    override fun onDrawFrame(gl: GL10?) {

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

        val currentSession = session ?: return

        try {
            if (assignedSession !== currentSession) {
                currentSession.setCameraTextureName(textureId)
                assignedSession = currentSession
            }

val rotation = rotationProvider()
val width = surfaceWidth
val height = surfaceHeight

if (width > 0 && height > 0 &&
    (lastGeometrySession !== currentSession ||
     lastDisplayRotation != rotation)
) {
    currentSession.setDisplayGeometry(
        rotation,
        width,
        height
    )

    lastGeometrySession = currentSession
    lastDisplayRotation = rotation
}

            val frame: Frame = currentSession.update()

frame.transformDisplayUvCoords(
    originalUvs,
    transformedUvs
)

// TEST: putar gambar kamera 180 derajat
for (i in 0 until 4) {
    val u = transformedUvs.get(i * 2)
    val v = transformedUvs.get(i * 2 + 1)

    transformedUvs.put(i * 2, 1f - u)
    transformedUvs.put(i * 2 + 1, 1f - v)
}

drawCamera()

        } catch (e: Exception) {
            onError(
                "CAMERA ERROR:\n" +
                "${e.javaClass.simpleName}\n" +
                "${e.message ?: "Tidak ada detail error"}"
            )
        }
    }

    private fun drawCamera() {

        GLES20.glUseProgram(program)

        vertices.position(0)
        transformedUvs.position(0)

        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glEnableVertexAttribArray(textureHandle)

        GLES20.glVertexAttribPointer(
            positionHandle,
            2,
            GLES20.GL_FLOAT,
            false,
            0,
            vertices
        )

        GLES20.glVertexAttribPointer(
            textureHandle,
            2,
            GLES20.GL_FLOAT,
            false,
            0,
            transformedUvs
        )

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)

        GLES20.glBindTexture(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            textureId
        )

        GLES20.glUniform1i(samplerHandle, 0)

        GLES20.glDrawArrays(
            GLES20.GL_TRIANGLE_STRIP,
            0,
            4
        )

        GLES20.glDisableVertexAttribArray(positionHandle)
        GLES20.glDisableVertexAttribArray(textureHandle)

        GLES20.glBindTexture(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            0
        )
    }

    private fun createCameraTexture(): Int {

        val textures = IntArray(1)

        GLES20.glGenTextures(1, textures, 0)

        GLES20.glBindTexture(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            textures[0]
        )

        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            GLES20.GL_TEXTURE_MIN_FILTER,
            GLES20.GL_LINEAR
        )

        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            GLES20.GL_TEXTURE_MAG_FILTER,
            GLES20.GL_LINEAR
        )

        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            GLES20.GL_TEXTURE_WRAP_S,
            GLES20.GL_CLAMP_TO_EDGE
        )

        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            GLES20.GL_TEXTURE_WRAP_T,
            GLES20.GL_CLAMP_TO_EDGE
        )

        GLES20.glBindTexture(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            0
        )

        return textures[0]
    }

    private fun createProgram(): Int {

        val vertexShader = """
            attribute vec4 a_Position;
            attribute vec2 a_TexCoord;
            varying vec2 v_TexCoord;

            void main() {
                gl_Position = a_Position;
                v_TexCoord = a_TexCoord;
            }
        """.trimIndent()

        val fragmentShader = """
            #extension GL_OES_EGL_image_external : require
            precision mediump float;

            uniform samplerExternalOES s_Texture;
            varying vec2 v_TexCoord;

            void main() {
                gl_FragColor = texture2D(
                    s_Texture,
                    v_TexCoord
                );
            }
        """.trimIndent()

        val vertex = compileShader(
            GLES20.GL_VERTEX_SHADER,
            vertexShader
        )

        val fragment = compileShader(
            GLES20.GL_FRAGMENT_SHADER,
            fragmentShader
        )

        val result = GLES20.glCreateProgram()

        GLES20.glAttachShader(result, vertex)
        GLES20.glAttachShader(result, fragment)
        GLES20.glLinkProgram(result)

        val status = IntArray(1)

        GLES20.glGetProgramiv(
            result,
            GLES20.GL_LINK_STATUS,
            status,
            0
        )

        if (status[0] == 0) {
            val error = GLES20.glGetProgramInfoLog(result)
            GLES20.glDeleteProgram(result)
            throw RuntimeException("Shader link gagal: $error")
        }

        GLES20.glDeleteShader(vertex)
        GLES20.glDeleteShader(fragment)

        return result
    }

    private fun compileShader(
        type: Int,
        source: String
    ): Int {

        val shader = GLES20.glCreateShader(type)

        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)

        val status = IntArray(1)

        GLES20.glGetShaderiv(
            shader,
            GLES20.GL_COMPILE_STATUS,
            status,
            0
        )

        if (status[0] == 0) {
            val error = GLES20.glGetShaderInfoLog(shader)
            GLES20.glDeleteShader(shader)
            throw RuntimeException("Shader compile gagal: $error")
        }

        return shader
    }

    private fun floatBuffer(values: FloatArray): FloatBuffer {
        return ByteBuffer
            .allocateDirect(values.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(values)
                position(0)
            }
    }
}
