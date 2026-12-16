
package com.xarena.gaming

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {

    private val fondo = Color.rgb(3, 7, 19)
    private val panel = Color.rgb(11, 24, 46)
    private val panelClaro = Color.rgb(16, 38, 69)
    private val azul = Color.rgb(0, 145, 255)
    private val celeste = Color.rgb(0, 210, 255)
    private val blanco = Color.WHITE
    private val gris = Color.rgb(170, 188, 210)

    private lateinit var contenido: LinearLayout
    private lateinit var estadoBateria: TextView
    private lateinit var estadoMemoria: TextView

    private var seccionActual = "Inicio"
    private var perfilActual = "Equilibrado"

    private val preferencias by lazy {
        getSharedPreferences("xarena_juegos", MODE_PRIVATE)
    }

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()

    private fun fondoRedondeado(
        color: Int,
        radio: Int = 18,
        borde: Int = Color.rgb(28, 75, 130)
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radio).toFloat()
            setStroke(dp(1), borde)
        }
    }

    private fun texto(
        valor: String,
        tamano: Float,
        color: Int = blanco,
        negrita: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = valor
            textSize = tamano
            setTextColor(color)
            if (negrita) setTypeface(null, Typeface.BOLD)
            gravity = android.view.Gravity.CENTER_VERTICAL
        }
    }

    private fun boton(
        valor: String,
        accion: () -> Unit,
        seleccionado: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = valor
            textSize = 12f
            setTextColor(blanco)
            gravity = android.view.Gravity.CENTER
            setPadding(dp(15), dp(10), dp(15), dp(10))
            background = fondoRedondeado(
                if (seleccionado) azul else panelClaro,
                22
            )
            setOnClickListener { accion() }
        }
    }

    private fun espacio(alto: Int): TextView {
        return TextView(this).apply {
            height = dp(alto)
        }
    }

    private fun titulo(valor: String): TextView {
        return texto(valor, 18f, blanco, true).apply {
            setPadding(0, dp(7), 0, dp(7))
        }
    }

    private fun panel(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = fondoRedondeado(panel, 18)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fondo
        window.navigationBarColor = fondo

        construirEstructura()
        mostrarSeccion("Inicio")
    }

    // ESTRUCTURA GENERAL

    private fun construirEstructura() {

        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(fondo)
        }

        // ENCABEZADO

        val encabezado = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(8))
            setBackgroundColor(Color.rgb(5, 14, 30))
        }

        val marca = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        marca.addView(
            texto("✦ XARENA", 20f, blanco, true)
        )

        marca.addView(
            texto("CENTRO DE JUEGOS", 9f, celeste, true)
        )

        encabezado.addView(
            marca,
            LinearLayout.LayoutParams(0, dp(43), 1f)
        )

        val estado = texto(
            "● XARENA GAMING",
            10f,
            celeste,
            true
        )

        encabezado.addView(estado)

        raiz.addView(
            encabezado,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(57)
            )
        )

        // NAVEGACIÓN SUPERIOR

        val navegacion = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(7), dp(12), dp(7))
            setBackgroundColor(Color.rgb(7, 17, 34))
        }

        val opciones = listOf(
            "Inicio",
            "Juegos",
            "X-Boost",
            "Herramientas",
            "Ajustes"
        )

        opciones.forEach { opcion ->

            navegacion.addView(
                boton(opcion, {
                    mostrarSeccion(opcion)
                }),
                LinearLayout.LayoutParams(
                    0,
                    dp(38),
                    1f
                ).apply {
                    setMargins(dp(3), 0, dp(3), 0)
                }
            )
        }

        raiz.addView(navegacion)

        // CONTENIDO DESLIZABLE

        val desplazamiento = ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
        }

        contenido = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(13), dp(18), dp(18))
        }

        desplazamiento.addView(contenido)

        raiz.addView(
            desplazamiento,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(raiz)
    }

    // CAMBIO DE SECCIONES

    private fun mostrarSeccion(seccion: String) {

        seccionActual = seccion
        contenido.removeAllViews()

        when (seccion) {
            "Inicio" -> mostrarInicio()
            "Juegos" -> mostrarBiblioteca()
            "X-Boost" -> mostrarXBoost()
            "Herramientas" -> mostrarHerramientas()
            "Ajustes" -> mostrarAjustes()
        }
    }

    // PANTALLA PRINCIPAL

    private fun mostrarInicio() {

        val juegos = obtenerJuegos()

        contenido.addView(
            texto("BIENVENIDO A TU ZONA DE JUEGO", 11f, celeste, true)
        )

        contenido.addView(espacio(7))

        contenido.addView(
            texto("TU EXPERIENCIA GAMING", 25f, blanco, true)
        )

        contenido.addView(espacio(13))

        // PANEL DESTACADO

        val destacado = panel().apply {
            background = fondoRedondeado(
                Color.rgb(10, 39, 78),
                22,
                Color.rgb(25, 103, 180)
            )
            elevation = dp(3).toFloat()
        }

        destacado.addView(
            texto("✦  XARENA GAME SPACE", 12f, celeste, true)
        )

        destacado.addView(espacio(9))

        destacado.addView(
            texto(
                if (juegos.isEmpty()) "Tu espacio de juego está listo"
                else "Tus juegos, siempre a tu alcance",
                21f,
                blanco,
                true
            )
        )

        destacado.addView(espacio(5))

        destacado.addView(
            texto(
                if (juegos.isEmpty())
                    "Añade tus juegos y comienza a organizar tu biblioteca."
                else
                    "${juegos.size} juegos disponibles en tu biblioteca.",
                12f,
                gris
            )
        )

        destacado.addView(espacio(15))

        destacado.addView(
            boton(
                if (juegos.isEmpty()) "+ AÑADIR JUEGO"
                else "▶  INICIAR ${juegos.first().loadLabel(packageManager)}",
                {
                    if (juegos.isEmpty()) {
                        mostrarSelectorJuegos()
                    } else {
                        abrirJuego(juegos.first().activityInfo.packageName)
                    }
                },
                true
            )
        )

        contenido.addView(destacado)
        contenido.addView(espacio(13))

        // INDICADORES REALES

        contenido.addView(titulo("ESTADO DEL DISPOSITIVO"))

        val indicadores = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val bateriaPanel = panel()
        bateriaPanel.addView(
            texto("BATERÍA", 10f, celeste, true)
        )
        estadoBateria = texto("--", 21f, blanco, true)
        bateriaPanel.addView(estadoBateria)

        bateriaPanel.addView(
            texto("Nivel del dispositivo", 10f, gris)
        )

        val memoriaPanel = panel()
        memoriaPanel.addView(
            texto("MEMORIA RAM", 10f, celeste, true)
        )
        estadoMemoria = texto("--", 21f, blanco, true)
        memoriaPanel.addView(estadoMemoria)

        memoriaPanel.addView(
            texto("Memoria disponible", 10f, gris)
        )

        indicadores.addView(
            bateriaPanel,
            LinearLayout.LayoutParams(0, dp(91), 1f).apply {
                setMargins(0, 0, dp(7), 0)
            }
        )

        indicadores.addView(
            memoriaPanel,
            LinearLayout.LayoutParams(0, dp(91), 1f).apply {
                setMargins(dp(7), 0, 0, 0)
            }
        )

        contenido.addView(indicadores)
        actualizarIndicadores()

        contenido.addView(espacio(12))

        // PERFIL ACTUAL

        contenido.addView(titulo("PERFIL DE JUEGO"))

        val perfil = panel()

        perfil.orientation = LinearLayout.HORIZONTAL
        perfil.gravity = android.view.Gravity.CENTER_VERTICAL

        perfil.addView(
            texto("◈  $perfilActual", 16f, celeste, true),
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )

        perfil.addView(
            boton("CONFIGURAR") {
                mostrarSeccion("X-Boost")
            }
        )

        contenido.addView(perfil)

        contenido.addView(espacio(12))

        // JUEGOS RECIENTES

        contenido.addView(titulo("MIS JUEGOS"))

        if (juegos.isEmpty()) {
            contenido.addView(
                texto(
                    "Todavía no tienes juegos añadidos.",
                    13f,
                    gris
                )
            )
        } else {
            val filaJuegos = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            juegos.take(5).forEach {
                filaJuegos.addView(
                    crearTarjetaJuego(it),
                    LinearLayout.LayoutParams(
                        dp(145),
                        dp(145)
                    ).apply {
                        setMargins(0, 0, dp(9), 0)
                    }
                )
            }

            val desplazamiento = HorizontalScrollView(this).apply {
                isHorizontalScrollBarEnabled = false
                addView(filaJuegos)
            }

            contenido.addView(desplazamiento)
        }

        contenido.addView(espacio(10))

        contenido.addView(
            boton("VER TODA LA BIBLIOTECA  →") {
                mostrarSeccion("Juegos")
            }
        )
    }

    // BIBLIOTECA

    private fun mostrarBiblioteca() {

        contenido.addView(
            texto("BIBLIOTECA DE JUEGOS", 23f, blanco, true)
        )

        contenido.addView(
            texto(
                "Tus juegos instalados en un solo lugar.",
                12f,
                gris
            )
        )

        contenido.addView(espacio(12))

        contenido.addView(
            boton("+ AÑADIR JUEGO", {
                mostrarSelectorJuegos()
            }, true)
        )

        contenido.addView(espacio(13))

        val juegos = obtenerJuegos()

        contenido.addView(
            texto("${juegos.size} JUEGOS DISPONIBLES", 13f, celeste, true)
        )

        contenido.addView(espacio(9))

        if (juegos.isEmpty()) {
            contenido.addView(
                texto(
                    "Tu biblioteca está vacía. Añade un juego para comenzar.",
                    14f,
                    gris
                )
            )
            return
        }

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        juegos.forEach {
            fila.addView(
                crearTarjetaJuego(it),
                LinearLayout.LayoutParams(
                    dp(165),
                    dp(155)
                ).apply {
                    setMargins(0, 0, dp(10), dp(8))
                }
            )
        }

        val desplazamiento = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(fila)
        }

        contenido.addView(desplazamiento)
    }

    private fun crearTarjetaJuego(
        juego: ResolveInfo
    ): LinearLayout {

        val paquete = juego.activityInfo.packageName
        val nombre = juego.loadLabel(packageManager).toString()

        val tarjeta = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            setPadding(dp(9), dp(9), dp(9), dp(9))
            background = fondoRedondeado(tarjetaColor(), 17)
            setOnClickListener {
                abrirJuego(paquete)
            }
        }

        val icono = ImageView(this).apply {
            setImageDrawable(juego.loadIcon(packageManager))
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        tarjeta.addView(
            icono,
            LinearLayout.LayoutParams(dp(55), dp(55))
        )

        tarjeta.addView(espacio(6))

        tarjeta.addView(
            texto(nombre, 13f, blanco, true).apply {
                gravity = android.view.Gravity.CENTER
                maxLines = 2
            }
        )

        tarjeta.addView(espacio(5))

        tarjeta.addView(
            texto("▶ ABRIR", 10f, celeste, true).apply {
                gravity = android.view.Gravity.CENTER
            }
        )

        tarjeta.setOnLongClickListener {
            AlertDialog.Builder(this)
                .setTitle("Administrar juego")
                .setMessage("¿Quieres quitar $nombre de tu biblioteca?")
                .setPositiveButton("Quitar") { _, _ ->
                    quitarJuego(paquete)
                    mostrarSeccion(seccionActual)
                }
                .setNegativeButton("Cancelar", null)
                .show()
            true
        }

        return tarjeta
    }

    private fun tarjetaColor(): Int = panelClaro

    // X-BOOST

    private fun mostrarXBoost() {

        contenido.addView(
            texto("X-BOOST", 26f, blanco, true)
        )

        contenido.addView(
            texto(
                "CENTRO DE CONFIGURACIÓN GAMING",
                10f,
                celeste,
                true
            )
        )

        contenido.addView(espacio(12))

        val panelPrincipal = panel()

        panelPrincipal.addView(
            texto("ELIGE TU PERFIL", 14f, celeste, true)
        )

        panelPrincipal.addView(espacio(8))

        panelPrincipal.addView(
            texto(
                "Selecciona el perfil que quieres utilizar dentro de XARENA.",
                12f,
                gris
            )
        )

        panelPrincipal.addView(espacio(14))

        val perfiles = listOf(
            "Ahorro",
            "Equilibrado",
            "Rendimiento"
        )

        perfiles.forEach { perfil ->

            panelPrincipal.addView(
                boton(
                    when (perfil) {
                        "Ahorro" -> "◉  MODO AHORRO"
                        "Equilibrado" -> "◈  MODO EQUILIBRADO"
                        else -> "⚡  MODO RENDIMIENTO"
                    },
                    {
                        perfilActual = perfil
                        mostrarSeccion("X-Boost")
                    },
                    perfilActual == perfil
                )
            )

            panelPrincipal.addView(espacio(8))
        }

        contenido.addView(panelPrincipal)
        contenido.addView(espacio(12))

        val aviso = panel()

        aviso.addView(
            texto("INFORMACIÓN IMPORTANTE", 12f, celeste, true)
        )

        aviso.addView(espacio(6))

        aviso.addView(
            texto(
                "Estos perfiles guardan tu selección dentro de XARENA. " +
                "Todavía no modifican directamente la CPU, la GPU, " +
                "la frecuencia de pantalla ni la temperatura del teléfono.",
                12f,
                gris
            )
        )

        contenido.addView(aviso)
    }

    // HERRAMIENTAS

    private fun mostrarHerramientas() {

        contenido.addView(
            texto("HERRAMIENTAS GAMING", 23f, blanco, true)
        )

        contenido.addView(
            texto(
                "Accesos rápidos de XARENA.",
                12f,
                gris
            )
        )

        contenido.addView(espacio(13))

        val herramientas = listOf(
            "🎮  Mi biblioteca" to {
                mostrarSeccion("Juegos")
            },
            "＋  Añadir juego" to {
                mostrarSelectorJuegos()
            },
            "↻  Actualizar biblioteca" to {
                mostrarSeccion("Juegos")
            },
            "⚙  Configuración" to {
                mostrarSeccion("Ajustes")
            }
        )

        herramientas.forEach { herramienta ->

            val tarjeta = panel()

            tarjeta.addView(
                boton(herramienta.first, herramienta.second, true)
            )

            contenido.addView(tarjeta)
            contenido.addView(espacio(9))
        }

        val nota = panel()

        nota.addView(
            texto("PRÓXIMAS FUNCIONES", 12f, celeste, true)
        )

        nota.addView(espacio(6))

        nota.addView(
            texto(
                "Estamos preparando herramientas adicionales " +
                "compatibles con tu dispositivo.",
                12f,
                gris
            )
        )

        contenido.addView(nota)
    }

    // AJUSTES

    private fun mostrarAjustes() {

        contenido.addView(
            texto("AJUSTES DE XARENA", 23f, blanco, true)
        )

        contenido.addView(espacio(12))

        val informacion = panel()

        informacion.addView(
            texto("XARENA GAMING", 18f, celeste, true)
        )

        informacion.addView(espacio(7))

        informacion.addView(
            texto("Centro de juegos para Android", 13f, blanco)
        )

        informacion.addView(
            texto("Versión 1.1", 11f, gris)
        )

        contenido.addView(informacion)
        contenido.addView(espacio(10))

        contenido.addView(
            boton("ACTUALIZAR BIBLIOTECA") {
                mostrarSeccion("Juegos")
            }
        )
    }

    // INDICADORES DEL TELÉFONO

    private fun actualizarIndicadores() {

        val bateria = registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val nivel = bateria?.getIntExtra("level", -1) ?: -1
        val escala = bateria?.getIntExtra("scale", 100) ?: 100

        val porcentaje = if (nivel >= 0 && escala > 0) {
            nivel * 100 / escala
        } else {
            -1
        }

        estadoBateria.text =
            if (porcentaje >= 0) "$porcentaje %" else "No disponible"

        val administrador =
            getSystemService(ACTIVITY_SERVICE) as ActivityManager

        val memoria = ActivityManager.MemoryInfo()
        administrador.getMemoryInfo(memoria)

        val disponible = memoria.availMem / (1024.0 * 1024.0 * 1024.0)

        estadoMemoria.text =
            String.format("%.1f GB", disponible)
    }

    // GESTIÓN DE JUEGOS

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

                mostrarSeccion(seccionActual)

                Toast.makeText(
                    this,
                    "Juego añadido a XARENA",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
