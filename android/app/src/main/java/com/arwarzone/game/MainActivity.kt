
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

    val root = createRoot().apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(24), dp(16), dp(24), dp(16))
    }

    // KOLOM KIRI: LOGO DAN STATUS
    val left = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(8), 0, dp(18), 0)
    }

    left.addView(textView(
        "AR WARZONE",
        12f,
        blue,
        true
    ))

    addSpace(left, 22)

    left.addView(textView(
        "AR\nWARZONE",
        43f,
        white,
        true
    ))

    addSpace(left, 8)

    left.addView(textView(
        "AUGMENTED REALITY\nTACTICAL SHOOTER",
        10f,
        blue,
        true
    ))

    addSpace(left, 25)

    val status = createPanel()
    status.addView(textView(
        "● SYSTEM INITIALIZED",
        11f,
        blue,
        true
    ))
    addSpace(status, 8)
    status.addView(textView(
        "AR ENGINE: IN DEVELOPMENT\nBUILD VERSION: 01.00",
        10f,
        muted
    ))

    left.addView(status)

    left.addView(textView(
        "DEVELOPMENT BUILD",
        9f,
        muted
    ))

    // KOLOM TENGAH: MENU UTAMA
    val center = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(12), 0, dp(12), 0)
    }

    center.addView(textView(
        "MISSION CONTROL",
        11f,
        blue,
        true
    ))

    addSpace(center, 18)

    addMenu(center, "01", "PLAY", "Select your combat mission") {
        showModes()
    }

    addMenu(center, "02", "MULTIPLAYER", "Online tactical battle") {
        showMessage("Multiplayer akan dibuat pada tahap berikutnya.")
    }

    // KOLOM KANAN: FITUR LAIN
    val right = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(12), 0, dp(8), 0)
    }

    right.addView(textView(
        "OPERATOR SYSTEM",
        11f,
        blue,
        true
    ))

    addSpace(right, 18)

    addMenu(right, "03", "TRAINING", "Practice and improve your aim") {
        showTraining()
    }

    addMenu(right, "04", "SETTINGS", "Game and control configuration") {
        showSettings()
    }

    // GABUNGKAN TIGA KOLOM
    root.addView(
        left,
        LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.MATCH_PARENT,
            1.1f
        )
    )

    root.addView(
        center,
        LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.MATCH_PARENT,
            1.3f
        )
    )

    root.addView(
        right,
        LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.MATCH_PARENT,
            1.3f
        )
    )

    setContentView(root)
}


private fun showModes() {
    currentScreen = "modes"

    val root = createRoot()

    root.addView(
        textView("AR WARZONE  //  MISSION SELECT", 10f, blue, true)
    )

    addSpace(root, 15)

    root.addView(
        textView("SELECT YOUR COMBAT MODE", 29f, white, true)
    )

    root.addView(
        textView("CHOOSE YOUR COMBAT EXPERIENCE", 10f, blue)
    )

    addSpace(root, 22)

    val cards = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    addMode(
        cards,
        "01",
        "SOLO AR",
        "Enter the battlefield alone",
        "SINGLE PLAYER"
    ) {
        startActivity(
            android.content.Intent(
                this,
                ArCoreCheckActivity::class.java
            )
        )
    }

    addMode(
        cards,
        "02",
        "RANKED 1v1",
        "Challenge another player online",
        "COMPETITIVE"
    ) {
        showMessage("Ranked 1v1 akan dikembangkan pada tahap multiplayer.")
    }

    addMode(
        cards,
        "03",
        "PRIVATE ROOM",
        "Create a room and invite your friends",
        "PLAY WITH FRIENDS"
    ) {
        showMessage("Private Room akan dikembangkan pada tahap multiplayer.")
    }

    root.addView(
        cards,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
    )

    addSpace(root, 12)

    val bottom = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val back = TextView(this).apply {
        text = "‹  BACK TO MENU"
        textSize = 12f
        setTextColor(blue)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setPadding(dp(18), dp(13), dp(18), dp(13))
        background = rounded(panel, 12, blue)
        isClickable = true
        setOnClickListener { showHome() }
    }

    bottom.addView(
        back,
        LinearLayout.LayoutParams(
            dp(190),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    )

    bottom.addView(
        textView(
            "MISSION SYSTEM // COMING ONLINE",
            9f,
            muted
        ),
        LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f
        )
    )

    root.addView(bottom)

    setContentView(root)
}


private fun showTraining() {
    currentScreen = "training"

    val root = createRoot()

    root.addView(
        textView("AR WARZONE  //  TRAINING FACILITY", 10f, blue, true)
    )

    addSpace(root, 12)

    root.addView(
        textView("TACTICAL TRAINING", 30f, white, true)
    )

    root.addView(
        textView("PREPARE FOR THE BATTLEFIELD", 10f, blue)
    )

    addSpace(root, 20)

    val content = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    // KOLOM KIRI: BRIEFING
    val left = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, 0, dp(12), 0)
    }

    val briefing = createPanel()

    briefing.addView(
        textView("● TRAINING BRIEFING", 12f, blue, true)
    )

    addSpace(briefing, 15)

    briefing.addView(
        textView(
            "Welcome, Operator.\n\n" +
            "Complete your combat preparation " +
            "before entering the battlefield.\n\n" +
            "Training systems are currently " +
            "under development.",
            12f,
            white
        )
    )

    left.addView(
        briefing,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    )

    // KOLOM KANAN: MODUL LATIHAN
    val right = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, 0, 0)
    }

    right.addView(
        textView("TRAINING MODULES", 11f, blue, true)
    )

    addSpace(right, 12)

    addInfo(right, "01 // AIM TRAINING", "Improve your targeting accuracy")
    addInfo(right, "02 // TARGET PRACTICE", "Prepare for combat scenarios")
    addInfo(right, "03 // AR PREPARATION", "Prepare your camera environment")

    val start = TextView(this).apply {
        text = "START TRAINING     ›"
        textSize = 13f
        gravity = Gravity.CENTER
        setTextColor(white)
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(15), dp(16), dp(15), dp(16))
        background = rounded(
            Color.rgb(14, 48, 69),
            12,
            blue
        )
        isClickable = true
        isFocusable = true
        setOnClickListener {
            showMessage("Training simulation akan dibuat pada tahap gameplay.")
        }
    }

    right.addView(start)

    content.addView(
        left,
        LinearLayout.LayoutParams(0, -2, 1f)
    )

    content.addView(
        right,
        LinearLayout.LayoutParams(0, -2, 1.2f)
    )

    root.addView(
        content,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
    )

    addBackButton(root) {
        showHome()
    }

    setContentView(root)
}


private fun showSettings() {
    currentScreen = "settings"

    val root = createRoot()

    root.addView(
        textView("AR WARZONE  //  SYSTEM CONFIGURATION", 10f, blue, true)
    )

    addSpace(root, 10)

    root.addView(
        textView("GAME SETTINGS", 29f, white, true)
    )

    root.addView(
        textView("CONFIGURE YOUR COMBAT EXPERIENCE", 10f, blue)
    )

    addSpace(root, 15)

    val columns = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.TOP
    }

    // KOLOM KIRI: DISPLAY
    val display = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(5), 0, dp(10), 0)
    }

    display.addView(
        textView("DISPLAY CONFIGURATION", 11f, blue, true)
    )

    addSpace(display, 10)

    addSettingCard(
        display,
        "01 // GRAPHICS QUALITY",
        "Adjust visual quality",
        "MEDIUM"
    )

    addSettingCard(
        display,
        "02 // SCREEN MODE",
        "Display configuration",
        "LANDSCAPE"
    )

    // KOLOM TENGAH: AUDIO DAN CONTROL
    val controls = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(10), 0, dp(10), 0)
    }

    controls.addView(
        textView("AUDIO & CONTROLS", 11f, blue, true)
    )

    addSpace(controls, 10)

    addSettingCard(
        controls,
        "03 // SOUND EFFECTS",
        "Combat and environmental audio",
        "ON"
    )

    addSettingCard(
        controls,
        "04 // MUSIC",
        "Background soundtrack",
        "ON"
    )

    addSettingCard(
        controls,
        "05 // CONTROL LAYOUT",
        "Customize your controls",
        "DEFAULT"
    )

    addSettingCard(
        controls,
        "06 // SENSITIVITY",
        "Camera and aiming sensitivity",
        "MEDIUM"
    )

    // KOLOM KANAN: AR DAN SYSTEM
    val system = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(10), 0, dp(5), 0)
    }

    system.addView(
        textView("AUGMENTED REALITY", 11f, blue, true)
    )

    addSpace(system, 10)

    addSettingCard(
        system,
        "07 // AR CAMERA",
        "Camera environment configuration",
        "NOT CONFIGURED"
    )

    addSpace(system, 12)

    system.addView(
        textView("SYSTEM", 11f, blue, true)
    )

    addSpace(system, 10)

    val reset = TextView(this).apply {
        text = "RESET ALL SETTINGS"
        textSize = 12f
        gravity = Gravity.CENTER
        setTextColor(Color.rgb(255, 100, 100))
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(10), dp(17), dp(10), dp(17))
        background = rounded(
            Color.rgb(42, 20, 27),
            12,
            Color.rgb(150, 55, 65)
        )
        isClickable = true
        isFocusable = true

        setOnClickListener {
            showMessage("Settings belum memiliki penyimpanan.")
        }
    }

    system.addView(
        reset,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    )

    columns.addView(
        display,
        LinearLayout.LayoutParams(0, -2, 1f)
    )

    columns.addView(
        controls,
        LinearLayout.LayoutParams(0, -2, 1.2f)
    )

    columns.addView(
        system,
        LinearLayout.LayoutParams(0, -2, 1f)
    )

    root.addView(
        columns,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
    )

    addBackButton(root) {
        showHome()
    }

    setContentView(root)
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
    0,
    LinearLayout.LayoutParams.MATCH_PARENT,
    1f
)

params.setMargins(dp(6), 0, dp(6), 0)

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


private fun addSettingCard(
    root: LinearLayout,
    title: String,
    description: String,
    value: String
) {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(15), dp(14), dp(15), dp(14))
        background = rounded(
            panel,
            12,
            Color.rgb(38, 57, 75)
        )
    }

    card.addView(
        textView(title, 13f, white, true)
    )

    card.addView(
        textView(description, 10f, muted)
    )

    val selected = TextView(this).apply {
        text = "CURRENT VALUE: $value"
        textSize = 10f
        setTextColor(blue)
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(9), 0, 0)
    }

    card.addView(selected)

    val params = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    params.bottomMargin = dp(10)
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

