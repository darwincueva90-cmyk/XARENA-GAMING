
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

    private val fondo = Color.rgb(3, 9, 22)
    private val menuFondo = Color.rgb(7, 19, 39)
    private val tarjetaFondo = Color.rgb(14, 28, 51)
    private val celeste = Color.rgb(0, 195, 255)
    private val blanco = Color.WHITE

    private lateinit var listaJuegos: LinearLayout
    private lateinit var contador: TextView

    private val preferencias by lazy {
        getSharedPreferences("xarena_juegos", MODE_PRIVATE)
    }

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()

    private fun forma(
        color: Int,
        radio: Int = 16
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radio).toFloat()
            setStroke(dp(1), Color.rgb(25, 75, 135))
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
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = forma(Color.rgb(13, 75, 145), 22)
            setOnClickListener { accion() }
        }
    }

    private fun espacio(valor: Int): TextView {
        return TextView(this).apply {
            height = dp(valor)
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

        // MENÚ LATERAL

        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(8), dp(12), dp(8), dp(12))
            setBackgroundColor(menuFondo)
        }

        menu.layoutParams = LinearLayout.LayoutParams(
            dp(125),
            LinearLayout.LayoutParams.MATCH_PARENT
        )

        menu.addView(
            texto("✦", 35f, celeste, true).apply {
                gravity = Gravity.CENTER
            }
        )

        menu.addView(
            texto("XARENA", 19f, blanco, true).apply {
                gravity = Gravity.CENTER
            }
        )

        menu.addView(
            texto("GAMING", 14f, celeste, true).apply {
                gravity = Gravity.CENTER
            }
        )

        menu.addView(espacio(24))

        menu.addView(boton("⌂  Inicio") {
            cargarJuegos()
        })

        menu.addView(espacio(10))

        menu.addView(boton("🎮  Biblioteca") {
            cargarJuegos()
        })

        menu.addView(espacio(10))

        menu.addView(boton("+  Añadir juego") {
            mostrarSelectorJuegos()
        })

        menu.addView(espacio(10))

        menu.addView(boton("↻  Actualizar") {
            cargarJuegos()
        })

        menu.addView(espacio(10))

        menu.addView(boton("⚙  Ajustes") {
            AlertDialog.Builder(this)
                .setTitle("Ajustes de XARENA")
                .setMessage(
                    "Las opciones de configuración estarán disponibles en una próxima actualización."
                )
                .setPositiveButton("Aceptar", null)
                .show()
        })

        // CONTENIDO PRINCIPAL

        val contenido = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(12))
        }

        contenido.layoutParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.MATCH_PARENT,
            1f
        )

        // ENCABEZADO

        val encabezado = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        encabezado.addView(
            texto("MI BIBLIOTECA", 23f, blanco, true),
            LinearLayout.LayoutParams(0, dp(38), 1f)
        )

        encabezado.addView(
            texto("● BIBLIOTECA LOCAL", 11f, celeste, true)
        )

        contenido.addView(encabezado)
        contenido.addView(espacio(10))

        // BANNER

        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(19), dp(11), dp(19), dp(11))
            background = forma(Color.rgb(10, 39, 77), 20)
            elevation = dp(3).toFloat()
        }

        banner.addView(
            texto("TU ZONA DE JUEGO", 12f, celeste, true)
        )

        banner.addView(espacio(3))

        banner.addView(
            texto(
                "Todos tus juegos en un solo lugar",
                21f,
                blanco,
                true
            )
        )

        banner.addView(
            texto(
                "Organiza tu biblioteca y entra a jugar.",
                13f,
                Color.LTGRAY
            )
        )

        contenido.addView(
            banner,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(94)
            )
        )

        contenido.addView(espacio(13))

        // TÍTULO DE LA BIBLIOTECA

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        fila.addView(
            texto("TUS JUEGOS", 19f, blanco, true),
            LinearLayout.LayoutParams(0, dp(35), 1f)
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

        // ÁREA DESLIZABLE

        val desplazamiento = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
            setPadding(0, dp(3), dp(4), dp(5))
        }

        listaJuegos = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP or Gravity.START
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

        principal.addView(menu)
        principal.addView(contenido)

        setContentView(principal)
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
                it.loadLabel(packageManager)
                    .toString()
                    .lowercase()
            }
    }

    private fun cargarJuegos() {

        listaJuegos.removeAllViews()

        val juegos = obtenerJuegos()

        contador.text =
            "${juegos.size} juegos en tu biblioteca"

        if (juegos.isEmpty()) {
            listaJuegos.addView(
                texto(
                    "Tu biblioteca está vacía. Añade tus juegos para comenzar.",
                    14f,
                    Color.LTGRAY
                )
            )
            return
        }

        juegos.forEach {
            crearTarjeta(it)
        }
    }

    private fun crearTarjeta(juego: ResolveInfo) {

        val paquete = juego.activityInfo.packageName
        val nombre = juego.loadLabel(packageManager).toString()

        val tarjeta = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = forma(tarjetaFondo, 18)
            elevation = dp(4).toFloat()
        }

        val parametros = LinearLayout.LayoutParams(
            dp(190),
            dp(174)
        )

        parametros.setMargins(dp(5), dp(4), dp(10), dp(8))
        tarjeta.layoutParams = parametros

        // ETIQUETA

        tarjeta.addView(
            texto("JUEGO INSTALADO", 9f, celeste, true).apply {
                gravity = Gravity.CENTER
            }
        )

        tarjeta.addView(espacio(5))

        // ICONO

        val icono = ImageView(this).apply {
            setImageDrawable(juego.loadIcon(packageManager))
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        tarjeta.addView(
            icono,
            LinearLayout.LayoutParams(dp(58), dp(58))
        )

        tarjeta.addView(espacio(6))

        // NOMBRE

        tarjeta.addView(
            texto(nombre, 14f, blanco, true).apply {
                gravity = Gravity.CENTER
                maxLines = 2
            },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(37)
            )
        )

        tarjeta.addView(espacio(5))

        // BOTÓN DE APERTURA

        tarjeta.addView(
            boton("▶  ABRIR JUEGO") {
                abrirJuego(paquete)
            },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(36)
            )
        )

        // ADMINISTRACIÓN

        tarjeta.setOnLongClickListener {
            AlertDialog.Builder(this)
                .setTitle("Administrar juego")
                .setMessage(
                    "¿Quieres quitar $nombre de tu biblioteca?"
                )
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

        val abrir =
            packageManager.getLaunchIntentForPackage(paquete)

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
                it.loadLabel(packageManager)
                    .toString()
                    .lowercase()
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
