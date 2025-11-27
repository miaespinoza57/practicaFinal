package com.example.battleship_con_interfaz;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class TableroGraficoTest {

    // Inicializar toolkit de JavaFX
    @BeforeAll
    public static void initJFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(() -> {
            latch.countDown();
        });
        latch.await(5, TimeUnit.SECONDS);
    }

    @Test
    public void testBotonesSeInicializanYGridTiene10x10() throws Exception {
        JuegoBattleship juego = new JuegoBattleship();
        UIGraficaMock ui = new UIGraficaMock();
        TableroGrafico tablero = new TableroGrafico(juego, true, ui, null);

        GridPane grid = tablero.getGrid();
        assertNotNull(grid);

        // El GridPane debe contener 100 botones (10 filas x 10 columnas)
        assertEquals(100, grid.getChildren().size());
    }

    @Test
    public void testActualizarTodoMuestraSimbolosCorrectos() throws Exception {
        JuegoBattleship juego = new JuegoBattleship();

        // Preparar tablero propio con símbolos conocidos
        char[][] tableroPropio = juego.tableroPropio;
        tableroPropio[0][0] = 'O'; // Agua fallida
        tableroPropio[0][1] = 'X'; // Impacto
        tableroPropio[0][2] = 'H'; // Hundido
        tableroPropio[0][3] = '~'; // Agua sin disparar
        tableroPropio[0][4] = 'P'; // Barco propio

        UIGraficaMock ui = new UIGraficaMock();
        TableroGrafico tablero = new TableroGrafico(juego, true, ui, null);

        // Esperar ejecución en JavaFX Thread
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            tablero.actualizarTodo();

            Button b0 = tablero.botones[0][0];
            Button b1 = tablero.botones[0][1];
            Button b2 = tablero.botones[0][2];
            Button b3 = tablero.botones[0][3];
            Button b4 = tablero.botones[0][4];

            assertEquals("💦", b0.getText());
            assertEquals("💥", b1.getText());
            assertEquals("💀", b2.getText());
            assertEquals("🌊", b3.getText());
            assertEquals("🚢", b4.getText());

            latch.countDown();
        });

        assertTrue(latch.await(3, TimeUnit.SECONDS));
    }

    @Test
    public void testManejadorDisparoSeAsignaCorrectamente() throws Exception {
        JuegoBattleship juego = new JuegoBattleship();

        UIGraficaMock ui = new UIGraficaMock();

        AtomicBoolean disparoRecibido = new AtomicBoolean(false);
        BiConsumer<Integer, Integer> manejador = (f, c) -> disparoRecibido.set(true);

        TableroGrafico tablero = new TableroGrafico(juego, false, ui, manejador);

        // Simular clic en botón (0,0)
        Button boton = tablero.botones[0][0];

        // Inicialmente no ha disparado en esa posición, así que disparo debería llamar manejador
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            boton.fire();
            latch.countDown();
        });
        latch.await(2, TimeUnit.SECONDS);

        assertTrue(disparoRecibido.get());
    }

    // Mock simple para InterfazUsuario para evitar dependencia en JavaFX UI real
    private static class UIGraficaMock implements InterfazUsuario {
        @Override
        public void mostrarMensaje(String mensaje) {}
        @Override
        public void mostrarError(String mensaje) {}
        @Override
        public String leerLinea(String prompt) { return ""; }
        @Override
        public String leerOpcion(String prompt, String opcionesValidas) { return ""; }
    }
}
