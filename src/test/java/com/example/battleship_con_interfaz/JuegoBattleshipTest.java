package com.example.battleship_con_interfaz;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class JuegoBattleshipTest {

    private JuegoBattleship juego;

    @BeforeEach
    public void setup() {
        juego = new JuegoBattleship();
    }

    @Test
    public void testTablerosInicializadosConAgua() {
        for (int f = 0; f < 10; f++) {
            for (int c = 0; c < 10; c++) {
                assertEquals('~', juego.tableroPropio[f][c]);
                assertEquals('~', juego.tableroEnemigo[f][c]);
            }
        }
    }

    @Test
    public void testColocarBarcosAutomaticamenteColocaCorrectamente() {
        juego.colocarBarcosAutomaticamente();

        // Al menos una casilla debe tener barco (no ~)
        boolean hayBarco = false;
        for (int f = 0; f < 10 && !hayBarco; f++) {
            for (int c = 0; c < 10; c++) {
                if (juego.tableroPropio[f][c] != '~') {
                    hayBarco = true;
                    break;
                }
            }
        }
        assertTrue(hayBarco, "Debe haber al menos un barco colocado en el tablero propio");
    }

    @Test
    public void testRecibirDisparoFalloYImpacto() {
        // Colocar un barco manualmente para control
        juego.tableroPropio[0][0] = 'P'; // Portaaviones en (0,0)

        // Disparo a casilla vacía -> fallo
        boolean resultado = juego.recibirDisparo(5, 5);
        assertFalse(resultado);
        assertEquals('O', juego.tableroPropio[5][5]);

        // Disparo a casilla con barco -> impacto
        resultado = juego.recibirDisparo(0, 0);
        assertTrue(resultado);
        assertEquals('X', juego.tableroPropio[0][0]);
    }

    @Test
    public void testYaDisparadoDetecta() {
        juego.tableroEnemigo[1][1] = 'X';
        assertTrue(juego.yaDisparado(1, 1));

        juego.tableroEnemigo[2][2] = 'O';
        assertTrue(juego.yaDisparado(2, 2));

        juego.tableroEnemigo[3][3] = 'H';
        assertTrue(juego.yaDisparado(3, 3));

        juego.tableroEnemigo[4][4] = '~';
        assertFalse(juego.yaDisparado(4, 4));
    }

    @Test
    public void testEstaBarcoCompletamenteHundido() {
        // Simular que el barco Acorazado (4 casillas) está hundido
        String barco = "ACORAZADO";

        // Colocar 4 impactos en fila 0, columnas 0 a 3
        for (int c = 0; c < 4; c++) {
            juego.tableroPropio[0][c] = 'X';
        }

        assertTrue(juego.estaBarcoCompletamenteHundido(barco));
    }

    @Test
    public void testTodosBarcosHundidos() {
        // Simular que todos los barcos están hundidos (poner todos los impactos)
        for (String barco : juego.obtenerNombresBarcos()) {
            int tam = juego.tamanios.get(barco);
            char letra = barco.charAt(0);

            for (int i = 0; i < tam; i++) {
                juego.tableroPropio[0][i] = 'X'; // Marcar impactos en fila 0
            }
        }

        assertTrue(juego.todosBarcosHundidos());
    }
}
