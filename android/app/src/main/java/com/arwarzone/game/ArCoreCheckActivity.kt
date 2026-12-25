
package com.arwarzone.game

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.opengl.Matrix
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
    private lateinit var startButton: Button
    private lateinit var backButton: Button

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
            setEGLConfigChooser(8, 8, 8, 8, 16, 0)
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

        startButton = Button(this).apply {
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

        backButton = Button(this).apply {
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

    val cyan = Color.rgb(0, 210, 255)
    val dark = Color.argb(210, 5, 15, 25)
    val white = Color.WHITE

    fun panel(
        text: String,
        width: Int,
        height: Int,
        color: Int,
        size: Float,
        gravity: Int
    ): TextView {
        val view = TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            typeface = Typeface.DEFAULT_BOLD
            this.gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(dark)
                setStroke(dp(2), color)
                cornerRadius = dp(10).toFloat()
            }
            setPadding(dp(8), dp(5), dp(8), dp(5))
        }

        hudOverlay.addView(
            view,
            FrameLayout.LayoutParams(
                dp(width),
                dp(height),
                gravity
            )
        )
        return view
    }

    // STATUS HP DAN ARMOR
    panel(
        "HP 100/100\nARMOR 100/100",
        155, 65, Color.GREEN, 13f,
        Gravity.TOP or Gravity.START
    ).apply {
        val p = layoutParams as FrameLayout.LayoutParams
        p.setMargins(dp(15), dp(15), 0, 0)
        layoutParams = p
    }

    // CROSSHAIR
    panel(
        "+",
        55, 55, cyan, 38f,
        Gravity.CENTER
    )

    // INFO SENJATA AKTIF
    val weaponInfo = panel(
        "M4A1  |  30/120",
        190, 55, cyan, 17f,
        Gravity.BOTTOM or Gravity.END
    ).apply {
        val p = layoutParams as FrameLayout.LayoutParams
        p.setMargins(0, 0, dp(20), dp(20))
        layoutParams = p
    }

    // PANEL SENJATA
    val rifle = panel(
        "M4A1\n30/120",
        105, 58, cyan, 13f,
        Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
    ).apply {
        val p = layoutParams as FrameLayout.LayoutParams
        p.setMargins(0, 0, dp(115), dp(20))
        layoutParams = p
    }

    val pistol = panel(
        "PISTOL\n15/45",
        105, 58, white, 13f,
        Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
    ).apply {
        val p = layoutParams as FrameLayout.LayoutParams
        p.setMargins(dp(115), 0, 0, dp(20))
        layoutParams = p
    }

    // TOMBOL KONTROL
    val reload = panel(
        "RELOAD",
        85, 48, cyan, 12f,
        Gravity.TOP or Gravity.END
    )

    val switch = panel(
        "GANTI\nSENJATA",
        95, 58, cyan, 12f,
        Gravity.CENTER_VERTICAL or Gravity.START
    )

    val grenade = panel(
        "GRANAT",
        85, 58, Color.YELLOW, 12f,
        Gravity.CENTER_VERTICAL or Gravity.END
    )

    val fire = panel(
        "TEMBAK",
        110, 75, Color.RED, 17f,
        Gravity.BOTTOM or Gravity.END
    ).apply {
        val p = layoutParams as FrameLayout.LayoutParams
        p.setMargins(0, 0, dp(20), dp(110))
        layoutParams = p
    }

    var selectedWeapon = 1

    fun updateWeapon() {
        if (selectedWeapon == 1) {
            weaponInfo.text = "M4A1  |  30/120"
            rifle.setTextColor(cyan)
            pistol.setTextColor(white)
        } else {
            weaponInfo.text = "PISTOL  |  15/45"
            rifle.setTextColor(white)
            pistol.setTextColor(cyan)
        }
    }

    switch.setOnClickListener {
        selectedWeapon = if (selectedWeapon == 1) 2 else 1
        updateWeapon()
    }

    rifle.setOnClickListener {
        selectedWeapon = 1
        updateWeapon()
    }

    pistol.setOnClickListener {
        selectedWeapon = 2
        updateWeapon()
    }

    reload.setOnClickListener {
        statusText.text = "RELOAD ${if (selectedWeapon == 1) "M4A1" else "PISTOL"}"
    }

    grenade.setOnClickListener {
        statusText.text = "GRANAT DIPILIH"
    }

    fire.setOnClickListener {
        statusText.text = "TEMBAK ${if (selectedWeapon == 1) "M4A1" else "PISTOL"}"
    }

    updateWeapon()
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

startButton.visibility = View.GONE
backButton.visibility = View.GONE
statusText.visibility = View.GONE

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

override fun onBackPressed() {
    closeSession()
    super.onBackPressed()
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

    private var weaponProgram = 0
    private var weaponPositionHandle = 0
    private var weaponColorHandle = 0
    private var weaponMatrixHandle = 0

private val weaponModelMatrix = FloatArray(16)
private val weaponFinalMatrix = FloatArray(16)
private val weaponProjectionMatrix = FloatArray(16)
private val weaponViewMatrix = FloatArray(16)
private val weaponMvpMatrix = FloatArray(16)

    @Volatile
    private var surfaceWidth = 0

    @Volatile
    private var surfaceHeight = 0

    private var lastDisplayRotation = -1
    private var lastGeometrySession: Session? = null

    private var positionHandle = 0
    private var textureHandle = 0
    private var samplerHandle = 0

private val weaponCubeVertices = floatBuffer(
    floatArrayOf(
        -0.5f, -0.5f,  0.5f,
         0.5f, -0.5f,  0.5f,
         0.5f,  0.5f,  0.5f,
        -0.5f,  0.5f,  0.5f,
        -0.5f, -0.5f, -0.5f,
         0.5f, -0.5f, -0.5f,
         0.5f,  0.5f, -0.5f,
        -0.5f,  0.5f, -0.5f
    )
)

private val weaponCubeIndices = ByteBuffer
    .allocateDirect(36 * 2)
    .order(ByteOrder.nativeOrder())
    .asShortBuffer()
    .apply {
        put(
            shortArrayOf(
                0,1,2, 0,2,3,
                1,5,6, 1,6,2,
                5,4,7, 5,7,6,
                4,0,3, 4,3,7,
                3,2,6, 3,6,7,
                4,5,1, 4,1,0
            )
        )
        position(0)
    }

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

weaponProgram = createWeaponProgram()

weaponPositionHandle =
    GLES20.glGetAttribLocation(weaponProgram, "a_Position")

weaponColorHandle =
    GLES20.glGetUniformLocation(weaponProgram, "u_Color")

weaponMatrixHandle =
    GLES20.glGetUniformLocation(weaponProgram, "u_MVP")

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

GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT)
GLES20.glEnable(GLES20.GL_DEPTH_TEST)

drawM4A1()

GLES20.glDisable(GLES20.GL_DEPTH_TEST)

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

private fun drawM4A1() {

val projection = weaponProjectionMatrix
val view = weaponViewMatrix
val mvp = weaponMvpMatrix

    val aspect = surfaceWidth.toFloat() /
        surfaceHeight.coerceAtLeast(1).toFloat()

    Matrix.perspectiveM(
        projection, 0, 55f, aspect, 0.1f, 100f
    )

    Matrix.setIdentityM(view, 0)

    Matrix.multiplyMM(mvp, 0, projection, 0, view, 0)

    val black = floatArrayOf(0.10f, 0.12f, 0.14f, 1f)
    val metal = floatArrayOf(0.25f, 0.27f, 0.29f, 1f)
    val dark = floatArrayOf(0.045f, 0.05f, 0.06f, 1f)

    // RECEIVER
    drawWeaponBox(
        0f, -0.42f, -2.4f,
        0.75f, 0.20f, 0.20f,
        black, mvp
    )

    // LARAS
    drawWeaponBox(
        0.62f, -0.37f, -2.4f,
        0.85f, 0.075f, 0.075f,
        metal, mvp
    )

    // MUZZLE
    drawWeaponBox(
        1.05f, -0.37f, -2.4f,
        0.12f, 0.11f, 0.11f,
        dark, mvp
    )

    // MAGAZINE
    drawWeaponBox(
        0.12f, -0.64f, -2.4f,
        0.22f, 0.38f, 0.14f,
        dark, mvp
    )

    // PISTOL GRIP
    drawWeaponBox(
        -0.12f, -0.65f, -2.4f,
        0.16f, 0.30f, 0.16f,
        black, mvp
    )

    // POPOR
    drawWeaponBox(
        -0.65f, -0.43f, -2.4f,
        0.55f, 0.16f, 0.18f,
        black, mvp
    )

    // RAIL ATAS
    drawWeaponBox(
        0.05f, -0.28f, -2.4f,
        0.55f, 0.045f, 0.12f,
        metal, mvp
    )

    // SIGHT
    drawWeaponBox(
        -0.05f, -0.21f, -2.4f,
        0.12f, 0.10f, 0.10f,
        dark, mvp
    )
}

private fun drawWeaponBox(
    x: Float,
    y: Float,
    z: Float,
    width: Float,
    height: Float,
    depth: Float,
    color: FloatArray,
    mvp: FloatArray
) {
Matrix.setIdentityM(weaponModelMatrix, 0)
Matrix.translateM(weaponModelMatrix, 0, x, y, z)
Matrix.scaleM(
    weaponModelMatrix, 0,
    width, height, depth
)

Matrix.multiplyMM(
    weaponFinalMatrix, 0,
    mvp, 0,
    weaponModelMatrix, 0
)

    GLES20.glUseProgram(weaponProgram)

GLES20.glUniformMatrix4fv(
    weaponMatrixHandle, 1, false, weaponFinalMatrix, 0
)

    GLES20.glUniform4f(
        weaponColorHandle,
        color[0], color[1], color[2], color[3]
    )

    weaponCubeVertices.position(0)
    weaponCubeIndices.position(0)

    GLES20.glEnableVertexAttribArray(weaponPositionHandle)

    GLES20.glVertexAttribPointer(
        weaponPositionHandle,
        3,
        GLES20.GL_FLOAT,
        false,
        0,
        weaponCubeVertices
    )

    GLES20.glDrawElements(
        GLES20.GL_TRIANGLES,
        36,
        GLES20.GL_UNSIGNED_SHORT,
        weaponCubeIndices
    )

    GLES20.glDisableVertexAttribArray(weaponPositionHandle)
}

private fun createWeaponProgram(): Int {

    val vertexShader = """
        attribute vec4 a_Position;
        uniform mat4 u_MVP;

        void main() {
            gl_Position = u_MVP * a_Position;
        }
    """.trimIndent()

    val fragmentShader = """
        precision mediump float;
        uniform vec4 u_Color;

        void main() {
            gl_FragColor = u_Color;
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
        throw RuntimeException("Weapon shader gagal: $error")
    }

    GLES20.glDeleteShader(vertex)
    GLES20.glDeleteShader(fragment)

    return result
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
