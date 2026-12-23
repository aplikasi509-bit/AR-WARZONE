
package com.arwarzone.game

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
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

        setContentView(root)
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
