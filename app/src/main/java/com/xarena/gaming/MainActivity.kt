
package com.xarena.gaming

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private val fondo = Color.rgb(3, 7, 17)
    private val panel = Color.rgb(9, 19, 37)
    private val panel2 = Color.rgb(13, 30, 55)
    private val azul = Color.rgb(0, 135, 255)
    private val cyan = Color.rgb(0, 215, 255)
    private val blanco = Color.WHITE
    private val gris = Color.rgb(155, 177, 205)

    private lateinit var contenido: LinearLayout
    private lateinit var bateriaTexto: TextView
    private lateinit var ramTexto: TextView
    private lateinit var cantidadTexto: TextView

    private var seccion = "Inicio"
    private var perfil = "Equilibrado"

    private val preferencias by lazy {
        getSharedPreferences("xarena_juegos", MODE_PRIVATE)
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()

    private fun fondo(
        color: Int,
        radio: Int = 16,
        borde: Int = Color.rgb(25, 75, 125)
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radio).toFloat()
            setStroke(dp(1), borde)
        }
    }

    private fun etiqueta(
        valor: String,
        size: Float,
        color: Int = blanco,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = valor
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER_VERTICAL
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun boton(
        valor: String,
        accion: () -> Unit,
        activo: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = valor
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(blanco)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = fondo(
                if (activo) azul else panel2,
                12
            )
            isClickable = true
            setOnClickListener { accion() }
        }
    }

    private fun panelVertical(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = fondo(panel, 17)
        }
    }

    private fun espacio(width: Int, height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                dp(width), dp(height)
            )
        }
    }

    private fun titulo(text: String): TextView {
        return etiqueta(text, 17f, blanco, true).apply {
            setPadding(0, dp(5), 0, dp(9))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fondo
        window.navigationBarColor = fondo

        construirInterfaz()
        mostrar("Inicio")
    }

    override fun onResume() {
        super.onResume()
        if (::contenido.isInitialized) {
            if (seccion == "Inicio") mostrar("Inicio")
        }
    }

    private fun construirInterfaz() {
        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(fondo)
        }

        val encabezado = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), 0, dp(20), 0)
            setBackgroundColor(Color.rgb(5, 13, 27))
        }

        val marca = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        marca.addView(etiqueta("✦ XARENA", 21f, blanco, true))
        marca.addView(etiqueta("CENTRO GAMING", 9f, cyan, true))

        encabezado.addView(
            marca,
            LinearLayout.LayoutParams(0, dp(55), 1f)
        )

        encabezado.addView(
            etiqueta("● SISTEMA GAMING", 10f, cyan, true)
        )

        raiz.addView(
            encabezado,
            LinearLayout.LayoutParams(-1, dp(62))
        )

        val cuerpo = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(13), dp(10), dp(10))
            setBackgroundColor(Color.rgb(5, 13, 27))
        }

        menu.addView(
            etiqueta("MENÚ", 10f, gris, true).apply {
                setPadding(dp(8), dp(5), 0, dp(12))
            }
        )

        val opciones = listOf(
            "⌂   INICIO",
            "▦   JUEGOS",
            "⚡   X-BOOST",
            "◈   HERRAMIENTAS",
            "⚙   AJUSTES"
        )

        val nombres = listOf(
            "Inicio", "Juegos", "X-Boost",
            "Herramientas", "Ajustes"
        )

        opciones.forEachIndexed { i, opcion ->
            menu.addView(
                boton(opcion, { mostrar(nombres[i]) }, false),
                LinearLayout.LayoutParams(-1, dp(45)).apply {
                    setMargins(0, 0, 0, dp(7))
                }
            )
        }

        val pie = View(this)
        menu.addView(
            pie,
            LinearLayout.LayoutParams(1, 0, 1f)
        )
        menu.addView(etiqueta("XARENA GAMING", 9f, cyan, true))

        cuerpo.addView(
            menu,
            LinearLayout.LayoutParams(dp(160), -1)
        )

        val desplazamiento = ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
        }

        contenido = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(13), dp(17), dp(18))
        }

        desplazamiento.addView(contenido)

        cuerpo.addView(
            desplazamiento,
            LinearLayout.LayoutParams(0, -1, 1f)
        )

        raiz.addView(
            cuerpo,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(raiz)
    }

    private fun mostrar(nombre: String) {
        seccion = nombre
        contenido.removeAllViews()

        when (nombre) {
            "Inicio" -> inicio()
            "Juegos" -> juegos()
            "X-Boost" -> boost()
            "Herramientas" -> herramientas()
            "Ajustes" -> ajustes()
        }
    }

    private fun inicio() {
        val lista = obtenerJuegos()

        contenido.addView(
            etiqueta("BIENVENIDO A XARENA GAMING", 11f, cyan, true)
        )
        contenido.addView(espacio(0, 5))
        contenido.addView(
            etiqueta("TU ESPACIO DE JUEGO", 25f, blanco, true)
        )
        contenido.addView(espacio(0, 12))

        val zona = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val principal = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(17), dp(20), dp(17))
            background = fondo(
                Color.rgb(7, 35, 73),
                20,
                Color.rgb(0, 125, 230)
            )
        }

        principal.addView(
            etiqueta("✦ XARENA GAME SPACE", 12f, cyan, true)
        )
        principal.addView(espacio(0, 12))
        principal.addView(
            etiqueta("TODO LISTO\nPARA JUGAR", 26f, blanco, true)
        )
        principal.addView(espacio(0, 7))
        principal.addView(
            etiqueta(
                "${lista.size} juegos en tu biblioteca",
                12f,
                gris
            )
        )
        principal.addView(espacio(0, 16))
        principal.addView(
            boton(
                if (lista.isEmpty()) "+ AÑADIR JUEGO"
                else "▶ INICIAR ${lista[0].loadLabel(packageManager)}",
                {
                    if (lista.isEmpty()) selector()
                    else abrirJuego(lista[0].activityInfo.packageName)
                },
                true
            )
        )

        zona.addView(
            principal,
            LinearLayout.LayoutParams(0, dp(205), 1.65f).apply {
                setMargins(0, 0, dp(10), 0)
            }
        )

        val columna = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val estado = panelVertical()
        estado.addView(etiqueta("ESTADO DEL DISPOSITIVO", 11f, cyan, true))
        estado.addView(espacio(0, 9))

        bateriaTexto = etiqueta("--", 22f, blanco, true)
        estado.addView(etiqueta("BATERÍA", 10f, gris, true))
        estado.addView(bateriaTexto)
        estado.addView(espacio(0, 8))

        ramTexto = etiqueta("--", 22f, blanco, true)
        estado.addView(etiqueta("RAM DISPONIBLE", 10f, gris, true))
        estado.addView(ramTexto)

        columna.addView(
            estado,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val cpu = panelVertical()
        cpu.addView(etiqueta("PROCESADOR", 10f, cyan, true))
        cpu.addView(espacio(0, 5))
        cpu.addView(
            etiqueta("Lectura no disponible", 12f, gris)
        )
        columna.addView(
            cpu,
            LinearLayout.LayoutParams(-1, 0, 1f).apply {
                setMargins(0, dp(8), 0, 0)
            }
        )

        zona.addView(
            columna,
            LinearLayout.LayoutParams(0, dp(205), 1f)
        )

        contenido.addView(zona)
        actualizarEstado()

        contenido.addView(espacio(0, 15))

        val filaTitulo = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        filaTitulo.addView(
            titulo("MIS JUEGOS"),
            LinearLayout.LayoutParams(0, dp(35), 1f)
        )
        filaTitulo.addView(
            boton("VER TODOS →", { mostrar("Juegos") })
        )
        contenido.addView(filaTitulo)

        if (lista.isEmpty()) {
            val vacio = panelVertical()
            vacio.addView(
                etiqueta("TU BIBLIOTECA ESTÁ VACÍA", 14f, blanco, true)
            )
            vacio.addView(espacio(0, 5))
            vacio.addView(
                etiqueta("Añade tus juegos para comenzar.", 12f, gris)
            )
            vacio.addView(espacio(0, 10))
            vacio.addView(
                boton("+ AÑADIR JUEGO", { selector() }, true)
            )
            contenido.addView(vacio)
        } else {
            val fila = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            lista.take(8).forEach { juego ->
                fila.addView(
                    tarjetaJuego(juego),
                    LinearLayout.LayoutParams(dp(135), dp(140)).apply {
                        setMargins(0, 0, dp(9), 0)
                    }
                )
            }

            contenido.addView(
                HorizontalScrollView(this).apply {
                    isHorizontalScrollBarEnabled = false
                    addView(fila)
                }
            )
        }

        contenido.addView(espacio(0, 15))

        val perfilPanel = panelVertical()
        perfilPanel.orientation = LinearLayout.HORIZONTAL
        perfilPanel.gravity = Gravity.CENTER_VERTICAL
        perfilPanel.addView(
            etiqueta("◈ PERFIL: $perfil", 13f, cyan, true),
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )
        perfilPanel.addView(
            boton("CONFIGURAR", { mostrar("X-Boost") })
        )
        contenido.addView(perfilPanel)
    }

    private fun juegos() {
        contenido.addView(etiqueta("BIBLIOTECA", 25f, blanco, true))
        contenido.addView(
            etiqueta("TODOS TUS JUEGOS EN UN SOLO LUGAR", 10f, cyan, true)
        )
        contenido.addView(espacio(0, 12))

        contenido.addView(
            boton("+ AÑADIR A LA BIBLIOTECA", { selector() }, true)
        )
        contenido.addView(espacio(0, 12))

        val lista = obtenerJuegos()

        contenido.addView(
            etiqueta("${lista.size} JUEGOS DISPONIBLES", 12f, cyan, true)
        )
        contenido.addView(espacio(0, 9))

        if (lista.isEmpty()) {
            contenido.addView(
                etiqueta("Todavía no has añadido juegos.", 13f, gris)
            )
            return
        }

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        lista.forEach { juego ->
            fila.addView(
                tarjetaJuego(juego),
                LinearLayout.LayoutParams(dp(145), dp(150)).apply {
                    setMargins(0, 0, dp(10), dp(9))
                }
            )
        }

        contenido.addView(
            HorizontalScrollView(this).apply {
                isHorizontalScrollBarEnabled = false
                addView(fila)
            }
        )
    }

    private fun tarjetaJuego(juego: ResolveInfo): LinearLayout {
        val paquete = juego.activityInfo.packageName
        val nombre = juego.loadLabel(packageManager).toString()

        val tarjeta = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(9), dp(9), dp(9), dp(9))
            background = fondo(panel2, 16)
            setOnClickListener { abrirJuego(paquete) }
        }

        val icono = ImageView(this).apply {
            setImageDrawable(juego.loadIcon(packageManager))
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        tarjeta.addView(icono, LinearLayout.LayoutParams(dp(53), dp(53)))
        tarjeta.addView(espacio(0, 6))
        tarjeta.addView(
            etiqueta(nombre, 12f, blanco, true).apply {
                gravity = Gravity.CENTER
                maxLines = 2
            }
        )
        tarjeta.addView(espacio(0, 5))
        tarjeta.addView(etiqueta("▶ INICIAR", 10f, cyan, true))

        tarjeta.setOnLongClickListener {
            AlertDialog.Builder(this)
                .setTitle("Administrar juego")
                .setMessage("¿Quitar $nombre de tu biblioteca?")
                .setPositiveButton("Quitar") { _, _ ->
                    quitarJuego(paquete)
                    mostrar(seccion)
                }
                .setNegativeButton("Cancelar", null)
                .show()
            true
        }

        return tarjeta
    }

    private fun boost() {
        contenido.addView(etiqueta("X-BOOST", 26f, blanco, true))
        contenido.addView(
            etiqueta("CENTRO DE EXPERIENCIA GAMING", 10f, cyan, true)
        )
        contenido.addView(espacio(0, 12))

        val principal = panelVertical()
        principal.addView(etiqueta("PERFILES DE JUEGO", 14f, cyan, true))
        principal.addView(espacio(0, 8))
        principal.addView(
            etiqueta("Selecciona el perfil de tu preferencia.", 12f, gris)
        )
        principal.addView(espacio(0, 13))

        listOf("Ahorro", "Equilibrado", "Rendimiento").forEach {
            val nombre = when (it) {
                "Ahorro" -> "◉  MODO AHORRO"
                "Equilibrado" -> "◈  MODO EQUILIBRADO"
                else -> "⚡  MODO RENDIMIENTO"
            }

            principal.addView(
                boton(nombre, {
                    perfil = it
                    mostrar("X-Boost")
                }, perfil == it)
            )
            principal.addView(espacio(0, 8))
        }

        contenido.addView(principal)
        contenido.addView(espacio(0, 12))

        val nota = panelVertical()
        nota.addView(etiqueta("INFORMACIÓN DEL SISTEMA", 12f, cyan, true))
        nota.addView(espacio(0, 7))
        nota.addView(
            etiqueta(
                "Los perfiles guardan tu selección. No modifican directamente " +
                "la frecuencia de CPU, GPU, temperatura ni la potencia del teléfono.",
                12f,
                gris
            )
        )
        contenido.addView(nota)
    }

    private fun herramientas() {
        contenido.addView(etiqueta("HERRAMIENTAS", 25f, blanco, true))
        contenido.addView(
            etiqueta("CENTRO DE ACCESOS GAMING", 10f, cyan, true)
        )
        contenido.addView(espacio(0, 13))

        val elementos = listOf(
            "▦  BIBLIOTECA DE JUEGOS" to { mostrar("Juegos") },
            "+  AÑADIR APLICACIÓN" to { selector() },
            "↻  ACTUALIZAR BIBLIOTECA" to { mostrar("Juegos") },
            "⚙  CONFIGURACIÓN" to { mostrar("Ajustes") }
        )

        elementos.forEach { elemento ->
            val tarjeta = panelVertical()
            tarjeta.addView(
                boton(elemento.first, elemento.second, true)
            )
            contenido.addView(tarjeta)
            contenido.addView(espacio(0, 9))
        }
    }

    private fun ajustes() {
        contenido.addView(etiqueta("AJUSTES", 25f, blanco, true))
        contenido.addView(espacio(0, 12))

        val tarjeta = panelVertical()
        tarjeta.addView(etiqueta("✦ XARENA GAMING", 19f, cyan, true))
        tarjeta.addView(espacio(0, 7))
        tarjeta.addView(
            etiqueta("Centro de juegos para Android", 13f, blanco)
        )
        tarjeta.addView(etiqueta("Versión 2.0", 11f, gris))
        tarjeta.addView(espacio(0, 12))
        tarjeta.addView(
            etiqueta("Diseñado para funcionar sin conexión.", 12f, gris)
        )
        contenido.addView(tarjeta)
        contenido.addView(espacio(0, 10))
        contenido.addView(
            boton("VOLVER AL INICIO", { mostrar("Inicio") }, true)
        )
    }

    private fun actualizarEstado() {
        val datos = registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val nivel = datos?.getIntExtra("level", -1) ?: -1
        val escala = datos?.getIntExtra("scale", 100) ?: 100

        val porcentaje = if (nivel >= 0 && escala > 0) {
            nivel * 100 / escala
        } else {
            -1
        }

        bateriaTexto.text =
            if (porcentaje >= 0) "$porcentaje %" else "No disponible"

        val administrador =
            getSystemService(ACTIVITY_SERVICE) as ActivityManager

        val memoria = ActivityManager.MemoryInfo()
        administrador.getMemoryInfo(memoria)

        val gb = memoria.availMem / (1024.0 * 1024.0 * 1024.0)
        ramTexto.text = String.format("%.1f GB", gb)
    }

    private fun obtenerJuegos(): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val manuales = preferencias
            .getStringSet("juegos_manuales", emptySet())
            ?.toSet() ?: emptySet()

        return packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .filter {
                it.activityInfo.applicationInfo.category ==
                    android.content.pm.ApplicationInfo.CATEGORY_GAME ||
                    manuales.contains(it.activityInfo.packageName)
            }
            .sortedBy {
                it.loadLabel(packageManager).toString().lowercase()
            }
    }

    private fun abrirJuego(paquete: String) {
        val abrir = packageManager.getLaunchIntentForPackage(paquete)

        if (abrir != null) {
            try {
                startActivity(abrir)
            } catch (_: Exception) {
                Toast.makeText(
                    this,
                    "No se pudo iniciar el juego.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            Toast.makeText(
                this,
                "No se encontró la aplicación.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun quitarJuego(paquete: String) {
        val lista = preferencias
            .getStringSet("juegos_manuales", emptySet())
            ?.toMutableSet() ?: mutableSetOf()

        lista.remove(paquete)

        preferencias.edit()
            .putStringSet("juegos_manuales", lista)
            .apply()
    }

    private fun selector() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val aplicaciones = packageManager
            .queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy {
                it.loadLabel(packageManager).toString().lowercase()
            }

        if (aplicaciones.isEmpty()) {
            Toast.makeText(
                this,
                "No se encontraron aplicaciones.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val nombres = aplicaciones.map {
            it.loadLabel(packageManager).toString()
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Añadir juego o aplicación")
            .setItems(nombres) { _, posicion ->
                val paquete =
                    aplicaciones[posicion].activityInfo.packageName

                val lista = preferencias
                    .getStringSet("juegos_manuales", emptySet())
                    ?.toMutableSet() ?: mutableSetOf()

                lista.add(paquete)

                preferencias.edit()
                    .putStringSet("juegos_manuales", lista)
                    .apply()

                mostrar(seccion)

                Toast.makeText(
                    this,
                    "Añadido a XARENA",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
