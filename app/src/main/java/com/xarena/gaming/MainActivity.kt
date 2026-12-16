
package com.xarena.gaming

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private fun addText(
        parent: LinearLayout,
        value: String,
        size: Float
    ) {
        val text = TextView(this)
        text.text = value
        text.textSize = size
        text.setTextColor(Color.WHITE)
        text.setPadding(20, 24, 20, 24)
        parent.addView(text)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(10, 15, 28)
        window.navigationBarColor = Color.rgb(10, 15, 28)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER_VERTICAL
        root.setPadding(20, 30, 20, 30)
        root.setBackgroundColor(Color.rgb(10, 15, 28))

        addText(root, "XARENA GAMING", 30f)
        addText(root, "YOUR GAMING CENTER", 14f)
        addText(root, "━━━━━━━━━━━━━━━━", 18f)

        addText(root, "🎮  MIS JUEGOS", 22f)
        addText(root, "⚡  GAME BOOST", 19f)
        addText(root, "📊  PERFORMANCE", 19f)
        addText(root, "🌐  NETWORK MANAGER", 19f)
        addText(root, "🔕  GAMING MODE", 19f)
        addText(root, "⚙️  SETTINGS", 19f)

        setContentView(root)
    }
}
