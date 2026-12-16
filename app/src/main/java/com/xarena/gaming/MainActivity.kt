
package com.xarena.gaming

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val fondo = Color.rgb(4, 10, 25)
    private val panel = Color.rgb(12, 25, 48)
    private val azul = Color.rgb(0, 145, 255)
    private val celeste = Color.rgb(0, 205, 255)
    private val blanco = Color.WHITE

    private lateinit var listaJuegos: LinearLayout
    private lateinit var contador: TextView

    private val preferencias by lazy {
        getSharedPreferences("xarena_juegos", MODE_PRIVATE)
    }

    private fun forma(color: Int, radio: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radio
            setStroke(1, Color.rgb(20, 85, 155))
        }
    }

    private fun texto(
        contenido: String,
        tamano: Float,
        color: Int = blanco,
        negrita: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = contenido
            textSize = tamano
            setTextColor(color)
            if (negrita) setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }
    }

    private fun boton(
        contenido: String,
        accion: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = contenido
            textSize = 14f
            setTextColor(blanco)
            gravity = Gravity.CENTER
            setPadding(12, 13, 12, 13)
            background = forma(Color.rgb(12, 65, 125), 18f)
            setOnClickListener { accion() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fondo
        window.navigationBarColor = fondo

        construirPantalla()
        cargarJuegos()
    }

    private fun construirPantalla() {

        val principal = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(fondo)
        }

        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(10, 16, 10, 16)
            background = forma(Color.rgb(7, 19, 42), 0f)
        }

        menu.layoutParams = LinearLayout.LayoutParams(
            dp(155),
            LinearLayout.LayoutParams.MATCH_PARENT
        )

        val logo = texto("X", 38f, celeste, true)
        logo.gravity = Gravity.CENTER
        menu.addView(logo)

        val nombre = texto("XARENA", 21f, blanco, true)
        nombre.gravity = Gravity.CENTER
        menu.addView(nombre)

        val gaming = texto("GAMING", 16f, celeste, true)
        gaming.gravity = Gravity.CENTER
        menu.addView(gaming)

        menu.addView(espacio(25))

        menu.addView(boton("⌂  Inicio") {
            cargarJuegos()
        })

        menu.addView(espacio(12))

        menu.addView(boton("🎮  Mis juegos") {
            cargarJuegos()
        })

        menu.addView(espacio(12))

        menu.addView(boton("+  Añadir juego") {
            mostrarSelectorJuegos()
        })

        menu.addView(espacio(12))

        menu.addView(boton("↻  Actualizar") {
            cargarJuegos()
        })

        val contenido = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 16, 22, 16)
        }

        contenido.layoutParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.MATCH_PARENT,
            1f
        )

        val encabezado = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val titulo = texto("Juega sin límites", 25f, blanco, true)
        encabezado.addView(
            titulo,
            LinearLayout.LayoutParams(0, dp(48), 1f)
        )

        encabezado.addView(
            texto("XARENA GAMING  ⚡", 15f, celeste, true)
        )

        contenido.addView(encabezado)

        contenido.addView(espacio(12))

        val destacado = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 16, 22, 16)
            background = forma(Color.rgb(10, 37, 76), 22f)
        }

        destacado.addView(
            texto("TU CENTRO DE JUEGOS", 13f, celeste, true)
        )

        destacado.addView(espacio(5))

        destacado.addView(
            texto("Prepara tu próxima partida", 25f, blanco, true)
        )

        destacado.addView(
            texto(
                "Tus juegos instalados, organizados en un solo lugar.",
                14f,
                Color.LTGRAY
            )
        )

        contenido.addView(
            destacado,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(112)
            )
        )

        contenido.addView(espacio(15))

        val filaTitulo = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        filaTitulo.addView(
            texto("MIS JUEGOS", 21f, blanco, true),
            LinearLayout.LayoutParams(0, dp(40), 1f)
        )

        filaTitulo.addView(
            boton("Añadir juego") {
                mostrarSelectorJuegos()
            }
        )

        contenido.addView(filaTitulo)

        contador = texto("Buscando juegos...", 13f, celeste)
        contenido.addView(contador)

        contenido.addView(espacio(8))

        val desplazamiento = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        listaJuegos = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        desplazamiento.addView(listaJuegos)

        contenido.addView(
            desplazamiento,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        contenido.addView(espacio(12))

        val pie = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val herramientas = texto(
            "HERRAMIENTAS DE XARENA",
            14f,
            celeste,
            true
        )

        pie.addView(
            herramientas,
            LinearLayout.LayoutParams(0, dp(35), 1f)
        )

        pie.addView(
            texto("Más funciones en desarrollo", 12f, Color.LTGRAY)
        )

        contenido.addView(pie)

        principal.addView(menu)
        principal.addView(contenido)

        setContentView(principal)
    }

    private fun cargarJuegos() {

        listaJuegos.removeAllViews()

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

        val agregados = preferencias
            .getStringSet("juegos_manuales", emptySet())
            ?.toSet() ?: emptySet()

        val juegos = aplicaciones.filter { app ->
            app.activityInfo.applicationInfo.category ==
                ApplicationInfo.CATEGORY_GAME ||
                agregados.contains(app.activityInfo.packageName)
        }.sortedBy {
            it.loadLabel(packageManager).toString().lowercase()
        }

        contador.text = "${juegos.size} juegos en tu biblioteca"

        if (juegos.isEmpty()) {
            val mensaje = texto(
                "Todavía no hay juegos en tu biblioteca.\nPulsa «Añadir juego» para comenzar.",
                17f,
                Color.LTGRAY
            )
            mensaje.setPadding(20, 20, 20, 20)
            listaJuegos.addView(mensaje)
            return
        }

        for (juego in juegos) {
            crearTarjeta(juego)
        }
    }

    private fun crearTarjeta(juego: ResolveInfo) {

        val paquete = juego.activityInfo.packageName
        val nombre = juego.loadLabel(packageManager).toString()

        val tarjeta = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 14, 12, 14)
            background = forma(panel, 20f)
        }

        val parametros = LinearLayout.LayoutParams(
            dp(155),
            dp(170)
        )
        parametros.setMargins(6, 5, 12, 5)
        tarjeta.layoutParams = parametros

        val icono = ImageView(this).apply {
            setImageDrawable(juego.loadIcon(packageManager))
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        tarjeta.addView(
            icono,
            LinearLayout.LayoutParams(dp(65), dp(65))
        )

        tarjeta.addView(espacio(10))

        val titulo = texto(nombre, 15f, blanco, true)
        titulo.gravity = Gravity.CENTER
        titulo.maxLines = 2

        tarjeta.addView(titulo)

        tarjeta.addView(espacio(8))

        tarjeta.addView(
            texto("Toca para jugar", 11f, celeste)
        )

        tarjeta.setOnClickListener {
            val abrir = packageManager.getLaunchIntentForPackage(paquete)
            if (abrir != null) {
                startActivity(abrir)
            } else {
                Toast.makeText(
                    this,
                    "No se pudo abrir el juego",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        listaJuegos.addView(tarjeta)
    }

    private fun mostrarSelectorJuegos() {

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
                it.loadLabel(packageManager).toString().lowercase()
            }

        val nombres = aplicaciones.map {
            it.loadLabel(packageManager).toString()
        }.toTypedArray()

        if (aplicaciones.isEmpty()) return

        AlertDialog.Builder(this)
            .setTitle("Añadir un juego")
            .setItems(nombres) { _, posicion ->

                val paquete =
                    aplicaciones[posicion].activityInfo.packageName

                val actuales = preferencias
                    .getStringSet("juegos_manuales", emptySet())
                    ?.toMutableSet() ?: mutableSetOf()

                actuales.add(paquete)

                preferencias.edit()
                    .putStringSet("juegos_manuales", actuales)
                    .apply()

                cargarJuegos()

                Toast.makeText(
                    this,
                    "Añadido a tu biblioteca",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun espacio(dp: Int): TextView {
        return TextView(this).apply {
            height = dp(dp)
        }
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }
}

