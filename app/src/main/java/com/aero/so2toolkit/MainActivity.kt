package com.aero.so2toolkit

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = 0xFF0B1018.toInt()
    private val panel = 0xFF151E2B.toInt()
    private val accent = 0xFF56D6C9.toInt()
    private val muted = 0xFF9AA9BA.toInt()
    private val white = 0xFFF2F6FA.toInt()
    private lateinit var content: LinearLayout
    private lateinit var espTab: Button
    private lateinit var skinsTab: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showShell()
        showEsp()
    }

    private fun showShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(18), dp(18), dp(16))
        }

        val brand = TextView(this).apply {
            text = "AERO  /  SO2 TOOLKIT"
            textSize = 20f
            setTextColor(white)
            letterSpacing = 0.08f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        root.addView(brand)

        val subtitle = TextView(this).apply {
            text = "TRAINING UI  •  ANDROID"
            textSize = 11f
            setTextColor(accent)
            letterSpacing = 0.12f
            setPadding(0, dp(5), 0, dp(16))
        }
        root.addView(subtitle)

        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(panel)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        espTab = tabButton("ESP DEMO") { showEsp() }
        skinsTab = tabButton("SKIN CATALOG") { showSkins() }
        tabs.addView(espTab, LinearLayout.LayoutParams(0, dp(44), 1f))
        tabs.addView(skinsTab, LinearLayout.LayoutParams(0, dp(44), 1f))
        root.addView(tabs)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(14), 0, dp(10))
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "STANDALONE DEMO • DOES NOT CONNECT TO STO"
            textSize = 10f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, 0)
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun showEsp() {
        selectTab(true)
        content.removeAllViews()
        content.addView(sectionTitle("ESP VISUALIZER"))
        content.addView(bodyText("A simulated training scene. The boxes below are sample targets drawn inside this app; they are not read from Standoff 2."))

        val scene = DemoEspView(this).apply {
            setBackgroundColor(0xFF101925.toInt())
        }
        val sceneParams = LinearLayout.LayoutParams(-1, dp(310))
        sceneParams.topMargin = dp(14)
        content.addView(scene, sceneParams)

        content.addView(sectionTitle("DISPLAY OPTIONS"))
        addToggleRow("Player boxes", true)
        addToggleRow("Nicknames", true)
        addToggleRow("Distance labels", true)
        addToggleRow("Health bars", true)
        addToggleRow("Skeleton overlay", false)

        content.addView(infoCard("STATUS", "Demo mode active. No game process, memory, network traffic, or game files are accessed."))
    }

    private fun showSkins() {
        selectTab(false)
        content.removeAllViews()
        content.addView(sectionTitle("SKIN CATALOG"))
        content.addView(bodyText("Choose a sample finish to preview it in this catalog. Selection is stored only for this demo screen and does not change inventory or weapon appearance in Standoff 2."))

        val skins = listOf(
            Skin("Neon Circuit", "RIFLE • CYBER", 0xFF31C9B8.toInt()),
            Skin("Crimson Vector", "RIFLE • RED", 0xFFE45D68.toInt()),
            Skin("Arctic Pulse", "SNIPER • ICE", 0xFF7CB8F2.toInt()),
            Skin("Solar Flare", "PISTOL • GOLD", 0xFFE9B44C.toInt()),
            Skin("Violet Static", "SMG • PURPLE", 0xFFAD8AF2.toInt())
        )
        var selected = skins.first()
        val preview = TextView(this).apply {
            text = "SELECTED: ${selected.name}"
            textSize = 17f
            setTextColor(white)
            setPadding(dp(16), dp(22), dp(16), dp(22))
            setBackgroundColor(panel)
        }
        content.addView(preview)

        skins.forEach { skin ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))
                setBackgroundColor(panel)
            }
            val swatch = View(this).apply { setBackgroundColor(skin.color) }
            item.addView(swatch, LinearLayout.LayoutParams(dp(8), dp(46)))
            val labels = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, dp(8), 0)
            }
            labels.addView(TextView(this).apply {
                text = skin.name
                textSize = 15f
                setTextColor(white)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            })
            labels.addView(TextView(this).apply {
                text = skin.type
                textSize = 10f
                setTextColor(muted)
                setPadding(0, dp(3), 0, 0)
            })
            item.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
            val choose = Button(this).apply {
                text = "PREVIEW"
                setOnClickListener {
                    selected = skin
                    preview.text = "SELECTED: ${selected.name}"
                    preview.setTextColor(selected.color)
                    Toast.makeText(this@MainActivity, "${skin.name} selected in demo", Toast.LENGTH_SHORT).show()
                }
            }
            item.addView(choose)
            val params = LinearLayout.LayoutParams(-1, -2)
            params.topMargin = dp(9)
            content.addView(item, params)
        }
        content.addView(infoCard("LIMITATION", "This catalog is local UI only. It does not unlock, inject, replace, or apply skins in the game."))
    }

    private fun addToggleRow(label: String, initial: Boolean) {
        var enabled = initial
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(panel)
        }
        val name = TextView(this).apply {
            text = label
            textSize = 14f
            setTextColor(white)
        }
        row.addView(name, LinearLayout.LayoutParams(0, -2, 1f))
        val toggle = Button(this).apply {
            text = if (enabled) "ON" else "OFF"
            setTextColor(if (enabled) accent else muted)
            setOnClickListener {
                enabled = !enabled
                text = if (enabled) "ON" else "OFF"
                setTextColor(if (enabled) accent else muted)
            }
        }
        row.addView(toggle)
        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = dp(7)
        content.addView(row, params)
    }

    private fun infoCard(title: String, message: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            setBackgroundColor(0xFF202B39.toInt())
        }
        box.addView(TextView(this).apply {
            text = title
            textSize = 10f
            setTextColor(accent)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        box.addView(TextView(this).apply {
            text = message
            textSize = 12f
            setTextColor(muted)
            setPadding(0, dp(6), 0, 0)
        })
        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = dp(14)
        box.layoutParams = params
        return box
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 16f
        setTextColor(white)
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        setPadding(0, dp(10), 0, dp(6))
    }

    private fun bodyText(value: String) = TextView(this).apply {
        text = value
        textSize = 12f
        setTextColor(muted)
        setLineSpacing(dp(3).toFloat(), 1f)
    }

    private fun tabButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        setOnClickListener { action() }
    }

    private fun selectTab(esp: Boolean) {
        espTab.setTextColor(if (esp) accent else muted)
        skinsTab.setTextColor(if (!esp) accent else muted)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private data class Skin(val name: String, val type: String, val color: Int)

    private class DemoEspView(context: android.content.Context) : View(context) {
        private val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = 0xFF56D6C9.toInt()
        }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = 0xFF56D6C9.toInt()
            textSize = 30f
        }
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF2F6FA.toInt()
            textSize = 30f
            typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
        }
        private val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF9AA9BA.toInt()
            textSize = 23f
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            canvas.drawText("SIMULATED TRAINING RANGE", 22f, 34f, mutedPaint)
            drawTarget(canvas, w * .18f, h * .27f, w * .39f, h * .78f, "BOT_A", "18 m", 82)
            drawTarget(canvas, w * .57f, h * .34f, w * .79f, h * .78f, "BOT_B", "26 m", 56)
            canvas.drawText("NO LIVE GAME DATA", 22f, h - 22f, mutedPaint)
        }

        private fun drawTarget(c: Canvas, l: Float, t: Float, r: Float, b: Float, name: String, distance: String, hp: Int) {
            c.drawRect(RectF(l, t, r, b), boxPaint)
            c.drawText(name, l, t - 15f, textPaint)
            c.drawText(distance, l, b + 28f, mutedPaint)
            val barTop = t + 12f
            val barRight = r
            val barWidth = (r - l) * hp / 100f
            val barBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF344252.toInt() }
            c.drawRect(l, barTop, r, barTop + 8f, barBg)
            c.drawRect(l, barTop, l + barWidth, barTop + 8f, fillPaint)
        }
    }
}
