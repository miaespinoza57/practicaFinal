package com.example.battleship_con_interfaz;

import java.io.IOException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AplicacionGrafica extends Application {

    public void start(Stage stage) {
        VentanaInicio inicio = new VentanaInicio();
        inicio.mostrar(() -> {
            Platform.runLater(() -> {
                try {
                    iniciarAplicacion(stage, inicio);
                } catch (Exception e) {
                    mostrarError(stage, "Error crítico: " + e.getMessage());
                }
            });
        });
    }

    private void iniciarAplicacion(Stage stage, VentanaInicio inicio) {
        TextArea mensajes = new TextArea();
        mensajes.setEditable(false);
        UIGrafica ui = new UIGrafica(mensajes);

        JuegoBattleship juego = new JuegoBattleship();
        juego.colocarBarcosAutomaticamente();

        ConexionSocket conexion = new ConexionSocket(ui);

        boolean esServidor = inicio.esServidor();

        // Configurar conexión
        try {
            if (esServidor) {
                ui.mostrarMensaje("Iniciando servidor...");
                conexion.iniciarServidor();
            } else {
                ui.mostrarMensaje("Conectando al servidor " + inicio.getIP() + "...");
                conexion.conectarCliente(inicio.getIP());
            }
        } catch (IOException e) {
            ui.mostrarError("Error de conexión: " + e.getMessage());
            return;
        }

        // Verificar si la conexión fue exitosa
        if (!conexion.estaConectado()) {
            ui.mostrarError("No se pudo establecer la conexión.");
            return;
        }

        // Intercambiar nombres
        try {
            ui.mostrarMensaje("Intercambiando nombres...");
            conexion.intercambiarNombres(inicio.getNombre(), esServidor);
        } catch (IOException e) {
            ui.mostrarError("Error en intercambio de nombres: " + e.getMessage());
            return;
        }

        // Crear interfaz gráfica
        crearInterfazGrafica(stage, inicio, ui, juego, conexion, mensajes, esServidor);
    }

    private void crearInterfazGrafica(Stage stage, VentanaInicio inicio, UIGrafica ui,
                                      JuegoBattleship juego, ConexionSocket conexion,
                                      TextArea mensajes, boolean esServidor) {

        // Crear tableros
        TableroGrafico tableroPropio = new TableroGrafico(juego, true, ui, null);
        TableroGrafico tableroEnemigo = new TableroGrafico(juego, false, ui, null);

        // Crear controlador y configurar tableros
        ControladorJuego controlador = new ControladorJuego(juego, conexion, ui, esServidor);
        controlador.setTablerosGraficos(tableroPropio, tableroEnemigo);

        // Diseño de la interfaz
        HBox tableros = new HBox(20.0,
                new VBox(new Label("Tablero Propio:"), tableroPropio.getGrid()),
                new VBox(new Label("Tablero Enemigo:"), tableroEnemigo.getGrid())
        );

        VBox root = new VBox(10.0,
                new Label("Mensajes:"),
                mensajes,
                tableros
        );

        // Configurar stage
        stage.setScene(new Scene(root, 730.0, 600.0));
        stage.setTitle("Battleship GUI - " + inicio.getNombre() +
                (esServidor ? " (Servidor)" : " (Cliente)"));
        stage.show();

        // Iniciar juego en hilo separado
        new Thread(() -> {
            try {
                controlador.iniciar();
            } catch (Exception e) {
                Platform.runLater(() ->
                        ui.mostrarError("Error en el controlador: " + e.getMessage())
                );
            }
        }).start();
    }

    private void mostrarError(Stage stage, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("No se pudo iniciar el juego");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}