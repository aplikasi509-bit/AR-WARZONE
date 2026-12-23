
package com.arwarzone.game

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val bg = Color.rgb(7, 12, 20)
    private val panel = Color.rgb(16, 27, 41)
    private val blue = Color.rgb(0, 200, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(139, 158, 178)

    private var currentScreen = "home"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        showHome()
    }

private fun createRoot(): LinearLayout {
    return LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22), dp(25), dp(22), dp(24))
        setBackgroundColor(bg)

        setOnApplyWindowInsetsListener { view, insets ->
            view.setPadding(
                dp(22),
                dp(25) + insets.systemWindowInsetTop,
                dp(22),
                dp(24) + insets.systemWindowInsetBottom
            )
            insets
        }
    }
}

    private fun createScroll(root: LinearLayout) {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
            addView(root)
        }
        setContentView(scroll)
    }

    private fun showHome() {
        currentScreen = "home"

        val root = createRoot()

        addText(root, "AR WARZONE     //     FIELD OPERATIONS", 10f, blue, true)
        addSpace(root, 35)

        addText(root, "AR\nWARZONE", 43f, white, true)
        addText(root, "AUGMENTED REALITY TACTICAL SHOOTER", 10f, blue)
        addSpace(root, 30)

        val status = createPanel()
        status.addView(textView("●  SYSTEM INITIALIZED", 12f, blue, true))
        status.addView(
            textView(
                "AR ENGINE: IN DEVELOPMENT\nBUILD VERSION: 01.00",
                10f, muted
            )
        )
        root.addView(status)

        addSpace(root, 28)
        addSection(root, "MISSION CONTROL")

        addMenu(root, "01", "PLAY", "Select your combat mission") {
            showModes()
        }

        addMenu(root, "02", "MULTIPLAYER", "Online tactical battle") {
            showMessage("Multiplayer akan dibuat pada tahap berikutnya.")
        }

        addMenu(root, "03", "TRAINING", "Practice and improve your aim") {
            showMessage("Training mode belum diaktifkan.")
        }

        addMenu(root, "04", "SETTINGS", "Game and control configuration") {
            showSettings()
        }

        addSpace(root, 25)
        addText(
            root,
            "AR WARZONE  •  DEVELOPMENT BUILD\nLOCAL DEVELOPMENT PROJECT",
            9f, muted
        )

        createScroll(root)
    }

    private fun showModes() {
        currentScreen = "modes"

        val root = createRoot()

        addText(root, "AR WARZONE  //  MISSION SELECT", 10f, blue, true)
        addSpace(root, 35)

        addText(root, "SELECT\nYOUR MODE", 35f, white, true)
        addText(root, "CHOOSE YOUR COMBAT EXPERIENCE", 10f, blue)
        addSpace(root, 28)

        addSection(root, "AVAILABLE MISSIONS")

        addMode(
            root,
            "01",
            "SOLO AR",
            "Enter the battlefield alone",
            "SINGLE PLAYER"
        ) {
            showMessage("Solo AR akan dikembangkan pada tahap gameplay.")
        }

        addMode(
            root,
            "02",
            "RANKED 1v1",
            "Challenge another player online",
            "COMPETITIVE"
        ) {
            showMessage("Ranked 1v1 akan dikembangkan pada tahap multiplayer.")
        }

        addMode(
            root,
            "03",
            "PRIVATE ROOM",
            "Create a room and invite your friends",
            "PLAY WITH FRIENDS"
        ) {
            showMessage("Private Room akan dikembangkan pada tahap multiplayer.")
        }

        addSpace(root, 25)

        addBackButton(root) {
            showHome()
        }

        addSpace(root, 20)
        addText(root, "MISSION SYSTEM // COMING ONLINE", 9f, muted)

        createScroll(root)
    }

    private fun showSettings() {
        currentScreen = "settings"

        val root = createRoot()

        addText(root, "AR WARZONE  //  CONFIGURATION", 10f, blue, true)
        addSpace(root, 35)
        addText(root, "SETTINGS", 35f, white, true)
        addText(root, "GAME CONFIGURATION", 10f, blue)
        addSpace(root, 30)

        addSection(root, "SYSTEM STATUS")

        addInfo(root, "GRAPHICS", "Not configured")
        addInfo(root, "AUDIO", "Not configured")
        addInfo(root, "CONTROLS", "Not configured")
        addInfo(root, "AR CAMERA", "Not configured")

        addSpace(root, 25)

        addBackButton(root) {
            showHome()
        }

        createScroll(root)
    }

    private fun addMode(
        root: LinearLayout,
        number: String,
        title: String,
        description: String,
        category: String,
        action: () -> Unit
    ) {
        val card = createPanel()

        card.addView(textView("$number  //  $category", 10f, blue, true))
        addSpace(card, 8)
        card.addView(textView(title, 21f, white, true))
        card.addView(textView(description, 11f, muted))

        val launch = TextView(this).apply {
            text = "SELECT MISSION     ›"
            textSize = 10f
            letterSpacing = 0.08f
            setTextColor(blue)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(15), 0, 0)
        }

        card.addView(launch)

        card.isClickable = true
        card.isFocusable = true
        card.setOnClickListener { action() }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.bottomMargin = dp(13)

        root.addView(card, params)
    }

    private fun addMenu(
        root: LinearLayout,
        number: String,
        title: String,
        description: String,
        action: () -> Unit
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(17), dp(12), dp(17))
            background = rounded(panel, 13, Color.rgb(38, 57, 75))
            isClickable = true
            isFocusable = true
        }

        card.addView(textView(number, 17f, blue, true))

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), 0, 0, 0)
        }

        content.addView(textView(title, 15f, white, true))
        content.addView(textView(description, 10f, muted))

        card.addView(
            content,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        card.addView(textView("›", 27f, blue))

        card.setOnClickListener { action() }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.bottomMargin = dp(11)
        root.addView(card, params)
    }

    private fun addInfo(
        root: LinearLayout,
        title: String,
        value: String
    ) {
        val card = createPanel()
        card.addView(textView(title, 13f, white, true))
        card.addView(textView(value, 10f, muted))

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.bottomMargin = dp(10)
        root.addView(card, params)
    }

    private fun addBackButton(
        root: LinearLayout,
        action: () -> Unit
    ) {
        val back = TextView(this).apply {
            text = "‹     BACK TO MENU"
            textSize = 13f
            setTextColor(blue)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(15), dp(17), dp(15), dp(17))
            background = rounded(panel, 12, blue)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        root.addView(
            back,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun addSection(root: LinearLayout, title: String) {
        addText(root, title, 11f, blue, true)
        addSpace(root, 12)
    }

    private fun addText(
        root: LinearLayout,
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) {
        root.addView(textView(value, size, color, bold))
    }

    private fun textView(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun createPanel(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = rounded(panel, 14, Color.rgb(38, 57, 75))
        }
    }

    private fun rounded(
        color: Int,
        radius: Int,
        strokeColor: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), strokeColor)
        }
    }

    private fun addSpace(root: LinearLayout, height: Int) {
        root.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (currentScreen != "home") {
            showHome()
        } else {
            super.onBackPressed()
        }
    }
}

