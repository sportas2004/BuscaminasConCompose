import org.example.project.EstadoPartida
import org.example.project.MinasError
import org.example.project.Negativo

class Buscaminas(val filas: Int, val columa: Int, private val nminas: Int) : EstadoPartida() {

    private var tableroJuego = MutableList(filas) { f -> MutableList(columa) { c -> Celda(f, c) } }
    private var tableroPartidaIniciada = MutableList(filas) { f -> MutableList(columa) { c -> Celda(f, c) } }

    init {
        lanzamosExcepcion(this.filas, this.columa, this.nminas)
        colocarminas(this.nminas)

        this.enjuego = true
    }

    fun estadoPartida(): String = when {
        this.perdido -> "D"
        this.victoria -> "V"
        else -> ""
    }

    fun tableroVisible(): List<List<CeldaVista>> {
        return this.tableroPartidaIniciada.mapIndexed { f, fila ->
            fila.mapIndexed { c, visible ->
                val real = this.tableroJuego[f][c]
                CeldaVista(
                    destapada = visible.destapada,
                    marcada = visible.marcada,
                    muestraMina = this.perdido && real.bomba,
                    numero = visible.numero
                )
            }
        }
    }

    private fun actualizarVictoria() {
        if (this.perdido) return

        val quedanSegurasSinDestapar = this.tableroPartidaIniciada.indices.any { f ->
            this.tableroPartidaIniciada[f].indices.any { c ->
                !this.tableroPartidaIniciada[f][c].destapada && !this.tableroJuego[f][c].bomba
            }
        }

        if (!quedanSegurasSinDestapar) {
            this.enjuego = false
            this.victoria = true
        }
    }

    private fun lanzamosExcepcion(filas: Int, columa: Int, nminas: Int) {
        if (filas < 1 || columa < 1) {
            throw Negativo("Numero de filas menor a 1!")

        }
        if ((filas * columa) <= nminas ) {
            throw MinasError("Numero de minas igual o mayor al numero de celdas")
        }
        if(nminas<=0){
            throw MinasError("Numero de minas no puede ser 0")
        }
    }

    private fun colocarminas(nminas: Int) {
        var contador = 0
        while (contador != nminas) {
            val posicionFilaBomba = (0 until filas).random()
            val posicionColumnaBomba = (0 until columa).random()
            if (!tableroJuego[posicionFilaBomba][posicionColumnaBomba].bomba) {
                tableroJuego[posicionFilaBomba][posicionColumnaBomba].bomba = true
                contador++
            }
        }
    }

    fun accion(a: String, f: Int, c: Int) {
        when (a) {
            "J" -> analizamosbuscaminas(f, c)
            "B" -> colocarMarca(f, c)
            else -> analizamosbuscaminas(f, c)
        }
    }

    fun perderPorTiempo() {
        if (estadoPartida().isNotEmpty()) return
        this.perdido = true
        this.enjuego = false
    }

    private fun colocarMarca(f: Int, c: Int) {
        if (estadoPartida().isNotEmpty()) return
        if (!coordenadaValida(f, c)) return

        val celda = this.tableroPartidaIniciada[f][c]
        if (!celda.destapada) {
            celda.marcada = !celda.marcada
        }
    }

    private fun coordenadaValida(f: Int, c: Int): Boolean {
        return f in this.tableroJuego.indices && c in this.tableroJuego[f].indices
    }

    private fun analizamosbuscaminas(
        fila_buscar: Int,
        columna_buscar: Int,
    ) {
        if (estadoPartida().isNotEmpty()) return
        if (!coordenadaValida(fila_buscar, columna_buscar)) return

        fun direcciones_analizamos(): Array<Array<Int>> {
            return arrayOf(
                arrayOf(0, -1),
                arrayOf(1, -1),
                arrayOf(1, 0),
                arrayOf(1, 1),
                arrayOf(0, 1),
                arrayOf(-1, -1),
                arrayOf(-1, 0),
                arrayOf(-1, 1)
            )
        }

        val matriz_visitado = MutableList(this.filas) { MutableList(this.columa) { false } }

        fun buscamos_minas(
            fila_buscar: Int,
            columna_buscar: Int,
        ): Int {
            var contamos_minas = 0
            for (f in -1..1) {
                for (c in -1..1) {
                    val comprobamos_fila = fila_buscar + f
                    val comprobamos_columna = columna_buscar + c
                    if (!(comprobamos_fila in this.tableroJuego.indices && comprobamos_columna in this.tableroJuego[comprobamos_fila].indices)) continue
                    if (f == 0 && c == 0) continue
                    if (this.tableroJuego[comprobamos_fila][comprobamos_columna].bomba) {
                        contamos_minas++
                    }
                }
            }
            return contamos_minas
        }

        fun comprobamos_datos(
            fila_buscar: Int,
            columna_buscar: Int,
        ) {
            if (!(fila_buscar in this.tableroJuego.indices && columna_buscar in this.tableroJuego[fila_buscar].indices)) return
            if (matriz_visitado[fila_buscar][columna_buscar]) return
            if (this.tableroPartidaIniciada[fila_buscar][columna_buscar].marcada) return

            matriz_visitado[fila_buscar][columna_buscar] = true

            if (this.tableroJuego[fila_buscar][columna_buscar].bomba) {
                this.perdido = true
                this.enjuego = false
                return
            }

            if (buscamos_minas(fila_buscar, columna_buscar) == 0) {
                this.tableroPartidaIniciada[fila_buscar][columna_buscar].destapada = true
                this.tableroPartidaIniciada[fila_buscar][columna_buscar].numero = "-"
            }

            if (buscamos_minas(fila_buscar, columna_buscar) > 0) {
                this.tableroPartidaIniciada[fila_buscar][columna_buscar].destapada = true
                this.tableroPartidaIniciada[fila_buscar][columna_buscar].numero =
                    buscamos_minas(fila_buscar, columna_buscar).toString()
                return
            }

            for (direcciones in direcciones_analizamos()) {
                val valoramos_fila = fila_buscar + direcciones[0]
                val valoramos_columna = columna_buscar + direcciones[1]
                comprobamos_datos(valoramos_fila, valoramos_columna)
            }
        }

        comprobamos_datos(fila_buscar, columna_buscar)
        actualizarVictoria()
    }

    private class Celda(var fila: Int, var columa: Int) {
        var destapada: Boolean = false
        var marcada: Boolean = false
            get() = if (this.destapada) false else field
            set(value) = run { field = value }

        var bomba: Boolean = false
        var numero: String = "-"
    }

    data class CeldaVista(
        val destapada: Boolean,
        val marcada: Boolean,
        val muestraMina: Boolean,
        val numero: String,
    )
}
