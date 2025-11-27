package com.example.battleship_con_interfaz;

import java.util.function.BiConsumer;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;

public class TableroGrafico {
    private GridPane grid;
    Button[][] botones = new Button[10][10];
    private JuegoBattleship juego;
    private boolean esPropio;
    private InterfazUsuario ui;
    private BiConsumer<Integer, Integer> manejadorDisparo;

    public TableroGrafico(JuegoBattleship juego, boolean esPropio, InterfazUsuario ui, BiConsumer<Integer, Integer> manejadorDisparo) {
        this.juego = juego;
        this.esPropio = esPropio;
        this.ui = ui;
        this.manejadorDisparo = manejadorDisparo;
        this.grid = new GridPane();
        this.grid.setHgap(2.0);
        this.grid.setVgap(2.0);

        for (int f = 0; f < 10; ++f) {
            for (int c = 0; c < 10; ++c) {
                final int fila = f;
                final int col = c;

                Button b = new Button();
                b.setMinSize(30.0, 30.0);
                this.botones[f][c] = b;

                if (!esPropio && manejadorDisparo != null) {
                    b.setOnAction((e) -> {
                        if (!juego.yaDisparado(fila, col)) {
                            manejadorDisparo.accept(fila, col);
                        } else {
                            ui.mostrarMensaje("Ya disparaste en esta posición.");
                        }
                    });
                }
                this.grid.add(b, c, f);
            }
        }
        this.actualizarTodo();
    }

    public void setManejadorDisparo(BiConsumer<Integer, Integer> manejador) {
        this.manejadorDisparo = manejador;

        if (!this.esPropio) {
            for (int f = 0; f < 10; ++f) {
                for (int c = 0; c < 10; ++c) {
                    final int fila = f;
                    final int col = c;
                    Button b = this.botones[f][c];
                    if (this.manejadorDisparo != null) {
                        b.setOnAction((e) -> {
                            if (!this.juego.yaDisparado(fila, col)) {
                                this.manejadorDisparo.accept(fila, col);
                            } else {
                                this.ui.mostrarMensaje("Ya disparaste en esa posición.");
                            }
                        });
                    }
                }
            }
        }
    }

    public void actualizarTodo() {
        char[][] tablero = this.esPropio ? this.juego.tableroPropio : this.juego.tableroEnemigo;

        for (int f = 0; f < 10; ++f) {
            for (int c = 0; c < 10; ++c) {
                char simbolo = tablero[f][c];
                Button b = this.botones[f][c];
                b.setStyle("");
                b.setText("");

                if (this.esPropio) {
                    switch (simbolo) {
                        case 'O': // Fallo (agua)
                            b.setText("💦");
                            b.setStyle("-fx-background-color: #87CEEB; -fx-text-fill: white;");
                            break;
                        case 'X': // Impacto
                            b.setText("💥");
                            b.setStyle("-fx-background-color: #FF4500; -fx-text-fill: white;");
                            break;
                        case 'H': // Hundido (propio)
                            b.setText("💀");
                            b.setStyle("-fx-background-color: #4f4f4f; -fx-text-fill: white;");
                            break;
                        case '~': // Agua sin disparar
                            b.setText("🌊");
                            b.setStyle("-fx-background-color: #1E90FF; -fx-text-fill: white;");
                            break;
                        case 'P':
                        case 'A':
                        case 'S':
                        case 'C':
                        case 'D': // Barco propio (a flote)
                            b.setText("🚢");
                            b.setStyle("-fx-background-color: #8B4513; -fx-text-fill: white;");
                            break;
                        default: // Debug
                            b.setText("❓");
                            b.setStyle("-fx-background-color: #FFFF00; -fx-text-fill: black;");
                    }
                } else {
                    // Tablero enemigo - solo muestra disparos y hundidos conocidos
                    switch (simbolo) {
                        case 'O': // Fallo
                            b.setText("💦");
                            b.setStyle("-fx-background-color: #87CEEB; -fx-text-fill: white;");
                            break;
                        case 'X': // Impacto (aún no hundido completo)
                            b.setText("💥");
                            b.setStyle("-fx-background-color: #FF4500; -fx-text-fill: white;");
                            break;
                        case 'H': // Hundido (mostrado en enemigo)
                            b.setText("💀");
                            b.setStyle("-fx-background-color: #4f4f4f; -fx-text-fill: white;");
                            break;
                        default: // Todo lo demás (~ o letras invisibles)
                            b.setText("🌊");
                            b.setStyle("-fx-background-color: #1E90FF; -fx-text-fill: white;");
                    }
                }
            }
        }
    }

    public GridPane getGrid() {
        return this.grid;
    }
}
