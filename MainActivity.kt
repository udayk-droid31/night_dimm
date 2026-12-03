package com.nightdim.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

/** One simple screen, built in code so there are no layout files to maintain. */
class MainActivity : Activity() {

    private val bgColor = Color.parseColor("#0B0D10")
    private val fgColor = Color.parseColor("#E6E1D8")
    private val mutedColor = Color.parseColor("#8E8A83")

    private lateinit var statusText: TextView
    private lateinit var setupBox: LinearLayout
    private lateinit var controlsBox: LinearLayout
    private lateinit var toggle: Switch
    private lateinit var seek: SeekBar
    private lateinit var levelText: TextView

    /** True while we set widget values ourselves, so listeners ignore it. */
    private var updating = false

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun label(textValue: String, sp: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = textValue
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(6), 0, dp(6))
        }

    private fun actionButton(title: String, onClick: () -> Unit) =
        Button(this).apply {
            text = title
            isAllCaps = false
            setOnClickListener { onClick() }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bgColor
        window.navigationBarColor = bgColor

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(40), dp(24), dp(24))
        }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(bgColor)
            addView(root)
        }
        setContentView(scroll)

        root.addView(label("NightDim", 30f, fgColor, bold = true))
        statusText = label("", 16f, mutedColor)
        root.addView(statusText)

        // ---- Setup box (shown until the accessibility service is switched on) ----
        setupBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(16), 0, 0)
        }
        setupBox.addView(label("Turn it on once", 20f, fgColor, bold = true))
        setupBox.addView(
            label(
                "Tap the button, open \"Installed apps\" (or \"Downloaded apps\"), choose " +
                    "\"NightDim screen dimmer\" and switch it on.",
                15f, mutedColor
            )
        )
        setupBox.addView(actionButton("Open Accessibility settings") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        setupBox.addView(
            label(
                "If the switch is greyed out or says \"Restricted setting\": tap the button " +
                    "below, press the three dots at the top right, choose \"Allow restricted " +
                    "settings\", then go back and try again.",
                14f, mutedColor
            )
        )
        setupBox.addView(actionButton("Open App info") {
            startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:$packageName")
                )
            )
        })
        setupBox.addView(
            label(
                "NightDim only draws a dark layer. It cannot read your screen and it has no " +
                    "internet access.",
                13f, mutedColor
            )
        )
        root.addView(setupBox)

        // ---- Controls (shown once the service is running) ----
        controlsBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(16), 0, 0)
        }
        toggle = Switch(this).apply {
            text = "Dim screen"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTextColor(fgColor)
            setPadding(0, dp(8), 0, dp(8))
            setOnCheckedChangeListener { _, checked ->
                if (updating) return@setOnCheckedChangeListener
                Prefs.setEnabled(this@MainActivity, checked)
                DimAccessibilityService.instance?.refresh()
                DimTileService.requestRefresh(this@MainActivity)
                refreshUi()
            }
        }
        controlsBox.addView(toggle)

        levelText = label("", 16f, fgColor)
        levelText.setPadding(0, dp(20), 0, 0)
        controlsBox.addView(levelText)

        seek = SeekBar(this).apply {
            min = Prefs.MIN_DIM
            max = Prefs.MAX_DIM
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (updating) return
                    Prefs.setDim(this@MainActivity, progress)
                    levelText.text = levelLabel(progress)
                    DimAccessibilityService.instance?.refresh()
                }

                override fun onStartTrackingTouch(bar: SeekBar?) = Unit
                override fun onStopTrackingTouch(bar: SeekBar?) = Unit
            })
        }
        controlsBox.addView(seek)

        controlsBox.addView(
            label(
                "Higher = darker. Tip: add the \"Screen dimmer\" tile to your Quick Settings " +
                    "(swipe down, tap the edit/pencil icon) to switch dimming on and off fast.",
                14f, mutedColor
            ).apply { setPadding(0, dp(20), 0, 0) }
        )
        root.addView(controlsBox)
    }

    override fun onResume() {
        super.onResume()
        refreshUi()
    }

    private fun levelLabel(value: Int) = "Dimness: $value%"

    private fun refreshUi() {
        val running = DimAccessibilityService.instance != null
        setupBox.visibility = if (running) View.GONE else View.VISIBLE
        controlsBox.visibility = if (running) View.VISIBLE else View.GONE

        updating = true
        toggle.isChecked = Prefs.enabled(this)
        seek.progress = Prefs.dim(this)
        levelText.text = levelLabel(Prefs.dim(this))
        updating = false

        statusText.text = when {
            !running -> "Not set up yet"
            Prefs.enabled(this) -> "Dimming is ON"
            else -> "Dimming is OFF"
        }
    }
}
