
package com.xarena.gaming

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.content.res.ColorStateList

class MainActivity : Activity() {

    private val fondo = Color.rgb(8, 13, 25)
    private val azul = Color.rgb(0, 145, 255)

    private fun crearTexto(
        texto: String,
        tamano: Float
    ): TextView {
        return TextView(this).apply {
            text = texto
            textSize = tamano
            setTextColor(Color.WHITE)
            setPadding(12, 16, 12, 16)
            typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun crearBoton(
        texto: String
    ): Button {
        return Button(this).apply {
            text = texto
            textSize = 16f
            setTextColor(Color.WHITE)
            backgroundTintList =
                ColorStateList.valueOf(Color.rgb(20, 45, 75))

            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "$texto estará disponible próximamente",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fondo
        window.navigationBarColor = fondo

        val contenido = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 25, 20, 25)
            setBackgroundColor(fondo)
        }

        contenido.addView(
            crearTexto("XARENA", 34f)
        )

        contenido.addView(
            crearTexto("GAMING CENTER  •  YOUR GAME, YOUR RULES", 12f)
        )

        contenido.addView(
            crearTexto("GAMING HUB", 22f)
        )

        contenido.addView(
            crearTexto("Tus juegos. Tu rendimiento. Tu espacio.", 14f)
        )

        contenido.addView(crearTexto("🎮  MIS JUEGOS", 20f))
        contenido.addView(crearBoton("ABRIR BIBLIOTECA"))

        contenido.addView(crearTexto("⚡  GAME BOOST", 20f))
        contenido.addView(crearBoton("OPTIMIZAR JUEGO"))

        contenido.addView(crearTexto("🚀  FPS OPTIMIZER", 20f))
        contenido.addView(crearBoton("ABRIR FPS OPTIMIZER"))

        contenido.addView(crearTexto("📊  PERFORMANCE", 20f))
        contenido.addView(crearBoton("VER RENDIMIENTO"))

        contenido.addView(crearTexto("🌐  NETWORK MANAGER", 20f))
        contenido.addView(crearBoton("VER RED"))

        contenido.addView(crearTexto("⚙️  SETTINGS", 20f))
        contenido.addView(crearBoton("CONFIGURACIÓN"))

        val scroll = ScrollView(this).apply {
            setBackgroundColor(fondo)
            addView(contenido)
        }

        setContentView(scroll)
    }
}
