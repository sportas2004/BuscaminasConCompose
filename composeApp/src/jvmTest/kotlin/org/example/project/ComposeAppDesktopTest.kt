package org.example.project

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

class ComposeAppDesktopTest {

    @Test
    fun rechaza_tableros_invalidos() {
        assertFailsWith<Negativo> {
            Buscaminas(filas = 0, columnas = 9, totalMinas = 10)
        }
        assertFailsWith<MinasError> {
            Buscaminas(filas = 2, columnas = 2, totalMinas = 4)
        }
    }

    @Test
    fun permite_marcar_y_desmarcar_casillas() {
        val partida = Buscaminas(
            filas = 3,
            columnas = 3,
            totalMinas = 1,
            minasFijas = setOf(Coordenada(0, 0)),
        )

        partida.accion(AccionTablero.MARCAR, 0, 0)
        assertTrue(partida.tableroVisible()[0][0].marcada)

        partida.accion(AccionTablero.MARCAR, 0, 0)
        assertFalse(partida.tableroVisible()[0][0].marcada)
    }

    @Test
    fun descubre_una_mina_y_pierde_la_partida() {
        val partida = Buscaminas(
            filas = 3,
            columnas = 3,
            totalMinas = 1,
            minasFijas = setOf(Coordenada(1, 1)),
        )

        partida.accion(AccionTablero.DESCUBRIR, 1, 1)

        assertEquals(EstadoPartida.PERDIDA, partida.estadoPartida())
        assertTrue(partida.tableroVisible()[1][1].muestraMina)
    }

    @Test
    fun expande_zonas_seguras_y_gana_cuando_descubre_todo() {
        val partida = Buscaminas(
            filas = 3,
            columnas = 3,
            totalMinas = 1,
            minasFijas = setOf(Coordenada(0, 0)),
        )

        partida.accion(AccionTablero.DESCUBRIR, 2, 2)

        assertEquals(EstadoPartida.VICTORIA, partida.estadoPartida())
        val tablero = partida.tableroVisible()
        assertTrue(tablero[2][2].destapada)
        assertEquals(1, tablero[0][1].minasCercanas)
    }
}
