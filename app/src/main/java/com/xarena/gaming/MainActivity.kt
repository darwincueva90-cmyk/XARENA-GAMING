
package com.xarena.gaming

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val fondo = Color.rgb(8, 13, 25)
    private val azul = Color.rgb(0, 145, 255)
    private lateinit var listaJuegos: LinearLayout
    private lateinit var contador: TextView

    private fun texto(
        contenido: String,
        tamano: Float
    ): TextView {
        return TextView(this).apply {
            text = contenido
            textSize = tamano
            setTextColor(Color.WHITE)
            setPadding(12, 14, 12, 14)
        }
    }

    private fun boton(
        contenido: String,
        accion: () -> Unit
    ): Button {
        return Button(this).apply {
            text = contenido
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(18, 65, 110))
            setOnClickListener { accion() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fondo
        window.navigationBarColor = fondo

        val principal = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 24, 18, 20)
            setBackgroundColor(fondo)
        }

        principal.addView(texto("XARENA GAMING", 28f))
        principal.addView(texto("TU CENTRO DE JUEGOS", 14f))

        principal.addView(texto("MIS JUEGOS", 24f))

        contador = texto("Buscando aplicaciones...", 14f)
        principal.addView(contador)

        principal.addView(
            boton("ACTUALIZAR LISTA") {
                cargarJuegos()
            }
        )

        listaJuegos = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        principal.addView(listaJuegos)

        val desplazamiento = ScrollView(this)
        desplazamiento.addView(principal)

        setContentView(desplazamiento)

        cargarJuegos()
    }

    private fun cargarJuegos() {
        listaJuegos.removeAllViews()
        contador.text = "Buscando aplicaciones..."

        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)

        val aplicaciones = packageManager
            .queryIntentActivities(intent, 0)
            .filter {
                it.activityInfo.packageName != packageName
            }
            .distinctBy {
                it.activityInfo.packageName
            }
            .sortedBy {
                it.loadLabel(packageManager).toString()
                    .lowercase()
            }

        contador.text =
            "${aplicaciones.size} aplicaciones disponibles"

        if (aplicaciones.isEmpty()) {
            listaJuegos.addView(
                texto("No se encontraron aplicaciones.", 16f)
            )
            return
        }

        for (aplicacion in aplicaciones) {

            val paquete = aplicacion.activityInfo.packageName
            val nombre = aplicacion.loadLabel(packageManager).toString()

            val tarjeta = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(12, 12, 12, 12)
                setBackgroundColor(Color.rgb(17, 29, 48))
                val parametros = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                parametros.setMargins(0, 8, 0, 8)
                layoutParams = parametros
            }

            val icono = ImageView(this).apply {
                setImageDrawable(aplicacion.loadIcon(packageManager))
                val parametros = LinearLayout.LayoutParams(52, 52)
                parametros.setMargins(4, 4, 14, 4)
                layoutParams = parametros
            }

            val informacion = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            informacion.addView(texto(nombre, 17f))
            informacion.addView(
                texto("Toca para abrir", 12f)
            )

            tarjeta.addView(icono)
            tarjeta.addView(informacion)

            tarjeta.setOnClickListener {
                val abrir = packageManager
                    .getLaunchIntentForPackage(paquete)

                if (abrir != null) {
                    startActivity(abrir)
                }
            }

            listaJuegos.addView(tarjeta)
        }
    }
}
