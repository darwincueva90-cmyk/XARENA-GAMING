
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

    private val fondo = Color.rgb(4, 9, 22)
    private val panel = Color.rgb(13, 26, 48)
    private val azul = Color.rgb(0, 145, 255)
    private val celeste = Color.rgb(0, 205, 255)
    private val blanco = Color.WHITE

    private lateinit var listaJuegos: LinearLayout
    private lateinit var contador: TextView

    private val preferencias by lazy {
        getSharedPreferences("xarena_juegos", MODE_PRIVATE)
    }

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()

    private fun fondoRedondeado(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(18).toFloat()
            setStroke(dp(1), Color.rgb(25, 85, 145))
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
            textSize = 13f
            setTextColor(blanco)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = fondoRedondeado(Color.rgb(12, 68, 130))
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
            setPadding(dp(12), dp(18), dp(12), dp(18))
            setBackgroundColor(Color.rgb(7, 17, 36))
        }

        menu.layoutParams = LinearLayout.LayoutParams(
            dp(155),
            LinearLayout.LayoutParams.MATCH_PARENT
        )

        menu.addView(texto("✦", 36f, celeste, true).apply {
            gravity = Gravity.CENTER
        })

        menu.addView(texto("XARENA", 21f, blanco, true).apply {
            gravity = Gravity.CENTER
        })

        menu.addView(texto("GAMING", 14f, celeste, true).apply {
            gravity = Gravity.CENTER
        })

        menu.addView(espacio(35))

        menu.addView(boton("⌂  Inicio") {
            cargarJuegos()
        })

        menu.addView(espacio(12))

        menu.addView(boton("🎮  Biblioteca") {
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
            setPadding(dp(22), dp(15), dp(22), dp(15))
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

        encabezado.addView(
            texto("MI BIBLIOTECA", 25f, blanco, true),
            LinearLayout.LayoutParams(0, dp(48), 1f)
        )

        encabezado.addView(
            texto("● SISTEMA ACTIVO", 12f, celeste, true)
        )

        contenido.addView(encabezado)

        contenido.addView(espacio(10))

        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(14), dp(20), dp(14))
            background = fondoRedondeado(Color.rgb(9, 39, 79))
        }

        banner.addView(
            texto("TU ZONA DE JUEGO", 12f, celeste, true)
        )

        banner.addView(espacio(5))

        banner.addView(
            texto("Todos tus juegos en un solo lugar", 22f, blanco, true)
        )

        banner.addView(
            texto("Organiza tu biblioteca y entra a jugar.", 13f, Color.LTGRAY)
        )

        contenido.addView(
            banner,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(105)
            )
        )

        contenido.addView(espacio(16))

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        fila.addView(
            texto("JUEGOS INSTALADOS", 19f, blanco, true),
            LinearLayout.LayoutParams(0, dp(38), 1f)
        )

        fila.addView(
            boton("+ Añadir") {
                mostrarSelectorJuegos()
            }
        )

        contenido.addView(fila)

        contador = texto("Buscando juegos...", 12f, celeste)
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

        contenido.addView(espacio(8))

        contenido.addView(
            texto(
                "XARENA GAMING  •  TU CENTRO DE JUEGOS",
                11f,
                Color.GRAY,
                true
            )
        )

        principal.addView(menu)
        principal.addView(contenido)

        setContentView(principal)
    }

    private fun espacio(valor: Int): TextView {
        return TextView(this).apply {
            height = dp(valor)
        }
    }

    private fun obtenerJuegos(): List<ResolveInfo> {

        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)

        val manuales = preferencias
            .getStringSet("juegos_manuales", emptySet())
            ?.toSet() ?: emptySet()

        return packageManager
            .queryIntentActivities(intent, 0)
            .filter {
                it.activityInfo.packageName != packageName
            }
            .distinctBy {
                it.activityInfo.packageName
            }
            .filter {
                it.activityInfo.applicationInfo.category ==
                    ApplicationInfo.CATEGORY_GAME ||
                    manuales.contains(it.activityInfo.packageName)
            }
            .sortedBy {
                it.loadLabel(packageManager).toString().lowercase()
            }
    }

    private fun cargarJuegos() {

        listaJuegos.removeAllViews()

        val juegos = obtenerJuegos()

        contador.text = "${juegos.size} juegos en tu biblioteca"

        if (juegos.isEmpty()) {
            val mensaje = texto(
                "Tu biblioteca está vacía.\nAñade tus juegos para comenzar.",
                17f,
                Color.LTGRAY
            )
            mensaje.setPadding(dp(20), dp(20), dp(20), dp(20))
            listaJuegos.addView(mensaje)
            return
        }

        juegos.forEach { crearTarjeta(it) }
    }

    private fun crearTarjeta(juego: ResolveInfo) {

        val paquete = juego.activityInfo.packageName
        val nombre = juego.loadLabel(packageManager).toString()

        val tarjeta = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = fondoRedondeado(panel)
        }

        val parametros = LinearLayout.LayoutParams(dp(165), dp(185))
        parametros.setMargins(dp(5), dp(5), dp(12), dp(5))
        tarjeta.layoutParams = parametros

        val icono = ImageView(this).apply {
            setImageDrawable(juego.loadIcon(packageManager))
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        tarjeta.addView(
            icono,
            LinearLayout.LayoutParams(dp(68), dp(68))
        )

        tarjeta.addView(espacio(8))

        tarjeta.addView(
            texto(nombre, 15f, blanco, true).apply {
                gravity = Gravity.CENTER
                maxLines = 2
            }
        )

        tarjeta.addView(espacio(8))

        tarjeta.addView(
            boton("ABRIR JUEGO") {
                abrirJuego(paquete)
            }
        )

        tarjeta.setOnLongClickListener {
            AlertDialog.Builder(this)
                .setTitle("Administrar juego")
                .setMessage("¿Quieres quitar $nombre de tu biblioteca?")
                .setPositiveButton("Quitar") { _, _ ->
                    quitarJuego(paquete)
                }
                .setNegativeButton("Cancelar", null)
                .show()
            true
        }

        listaJuegos.addView(tarjeta)
    }

    private fun abrirJuego(paquete: String) {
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

    private fun quitarJuego(paquete: String) {

        val manuales = preferencias
            .getStringSet("juegos_manuales", emptySet())
            ?.toMutableSet() ?: mutableSetOf()

        manuales.remove(paquete)

        preferencias.edit()
            .putStringSet("juegos_manuales", manuales)
            .apply()

        cargarJuegos()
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

        if (aplicaciones.isEmpty()) return

        val nombres = aplicaciones.map {
            it.loadLabel(packageManager).toString()
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Selecciona un juego")
            .setItems(nombres) { _, posicion ->

                val paquete =
                    aplicaciones[posicion].activityInfo.packageName

                val manuales = preferencias
                    .getStringSet("juegos_manuales", emptySet())
                    ?.toMutableSet() ?: mutableSetOf()

                manuales.add(paquete)

                preferencias.edit()
                    .putStringSet("juegos_manuales", manuales)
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
}
