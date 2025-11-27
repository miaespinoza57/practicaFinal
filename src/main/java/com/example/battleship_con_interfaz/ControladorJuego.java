package com.example.battleship_con_interfaz;

import com.example.battleship_con_interfaz.*;
import javafx.application.Platform;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ControladorJuego {
    private JuegoBattleship juego;
    private InterfazRed conexion;
    private InterfazUsuario ui;
    private boolean esServidor;
    private String nombreJugador;
    private TableroGrafico tableroPropio;
    private TableroGrafico tableroEnemigo;

    // Estado del juego
    private volatile boolean juegoActivo = true;
    private volatile boolean miTurno = false;
    private Map<String, Boolean> barcosEnemigosHundidos;

    public ControladorJuego(JuegoBattleship juego, InterfazRed conexion, InterfazUsuario ui, boolean esServidor) {
        this.juego = juego;
        this.conexion = conexion;
        this.ui = ui;
        this.esServidor = esServidor;

        this.barcosEnemigosHundidos = new HashMap<>();
        for (String barco : this.juego.obtenerNombresBarcos()) {
            this.barcosEnemigosHundidos.put(barco, false);
        }
    }

    public void setTablerosGraficos(TableroGrafico propio, TableroGrafico enemigo) {
        this.tableroPropio = propio;
        this.tableroEnemigo = enemigo;
        if (this.tableroEnemigo != null) {
            this.tableroEnemigo.setManejadorDisparo(this::manejarDisparoLocal);
        }
    }

    public void iniciar() {
        if (!this.conexion.estaConectado()) {
            this.ui.mostrarError("No hay conexión activa. No se puede iniciar el juego.");
            return;
        }

        try {
            Platform.runLater(() -> this.ui.mostrarMensaje("=== BATTLESHIP P2P ==="));
            Platform.runLater(() -> this.ui.mostrarMensaje("Tus barcos han sido colocados automáticamente."));
            this.actualizarTablerosGraficos();

            // Servidor empieza primero
            this.miTurno = this.esServidor;

            Platform.runLater(() -> this.ui.mostrarMensaje("Sincronizando con oponente..."));
            this.conexion.enviarMensaje("LISTO");
            String respuesta = this.conexion.recibirMensaje();

            if ("LISTO".equals(respuesta)) {
                Platform.runLater(() -> this.ui.mostrarMensaje("¡Ambos jugadores listos! El juego comienza."));

                if (miTurno) {
                    Platform.runLater(() -> this.ui.mostrarMensaje("¡TÚ EMPIEZAS! Haz clic en el tablero enemigo para disparar."));
                } else {
                    Platform.runLater(() -> this.ui.mostrarMensaje("El oponente comienza... Espera tu turno."));
                    new Thread(this::ejecutarTurnosRemotos).start();
                }
            } else {
                Platform.runLater(() -> this.ui.mostrarError("Error al sincronizar. Respuesta: " + respuesta));
            }

        } catch (IOException e) {
            Platform.runLater(() -> this.ui.mostrarError("Error en el juego: " + e.getMessage()));
            this.juegoActivo = false;
        }
    }

    private void ejecutarTurnosRemotos() {
        try {
            while (juegoActivo && !miTurno) {
                boolean continuar = turnoRemoto();
                if (!continuar) {
                    juegoActivo = false;
                    break;
                }
            }
        } catch (IOException e) {
            if (juegoActivo) {
                Platform.runLater(() -> this.ui.mostrarError("Error en turno remoto: " + e.getMessage()));
            }
            juegoActivo = false;
        }
    }

    private void manejarDisparoLocal(int fila, int col) {
        try {
            if (!juegoActivo) {
                Platform.runLater(() -> this.ui.mostrarMensaje("El juego ha terminado."));
                return;
            }

            if (!miTurno) {
                Platform.runLater(() -> this.ui.mostrarMensaje("No es tu turno. Espera a que el oponente dispare."));
                return;
            }

            if (this.juego.yaDisparado(fila, col)) {
                Platform.runLater(() -> this.ui.mostrarMensaje("Ya disparaste en esa posición."));
                return;
            }

            Platform.runLater(() -> this.ui.mostrarMensaje("Disparando a (" + fila + "," + col + ")..."));
            this.conexion.enviarMensaje(ProtocoloBattleship.construirMensajeDisparo(fila, col));
            String respuesta = this.conexion.recibirMensaje();
            this.procesarRespuestaDisparo(respuesta, fila, col);
            this.actualizarTablerosGraficos();

            // VERIFICACIÓN ADICIONAL: Después de procesar el disparo, verificar si ganamos
            if (juegoActivo && this.todosBarcosEnemigosHundidos()) {
                Platform.runLater(() -> this.ui.mostrarMensaje("¡🎉 FELICIDADES! ¡HAS HUNDIDO LA FLOTA ENEMIGA Y GANADO EL JUEGO! 🎉"));
                this.juegoActivo = false;
                this.miTurno = false;
                this.manejarVictoria();
                return;
            }

            if (juegoActivo) {
                miTurno = false;
                Platform.runLater(() -> this.ui.mostrarMensaje("⏳ Turno del oponente... Espera."));
                new Thread(this::ejecutarTurnosRemotos).start();
            }

        } catch (IOException e) {
            Platform.runLater(() -> this.ui.mostrarError("Error de conexión: " + e.getMessage()));
            juegoActivo = false;
        }
    }

    private void procesarRespuestaDisparo(String respuesta, int fila, int col) {
        try {
            ProtocoloBattleship.Mensaje mensaje = ProtocoloBattleship.parsearMensaje(respuesta);
            switch (mensaje.comando) {
                case "IMPACTO":
                    Platform.runLater(() -> this.ui.mostrarMensaje("¡IMPACTO en (" + fila + "," + col + ")!"));
                    this.juego.registrarImpacto(fila, col);
                    break;
                case "FALLO":
                    Platform.runLater(() -> this.ui.mostrarMensaje("FALLO en (" + fila + "," + col + ")"));
                    this.juego.registrarFallo(fila, col);
                    break;
                case "HUNDIDO":
                    Platform.runLater(() -> this.ui.mostrarMensaje("¡HUNDIDO! " + mensaje.tipoBarco + " en (" + fila + "," + col + ")"));
                    // registrar impacto local primero (marca 'X' en tableroEnemigo)
                    this.juego.registrarImpacto(fila, col);

                    if (mensaje.tipoBarco != null) {
                        // Marca todas las partes conocidas como hundidas en tableroEnemigo (convierte X->H)
                        this.juego.marcarBarcoHundidoEnemigo(mensaje.tipoBarco, fila, col);

                        // Actualizar el mapa de barcos hundidos
                        this.barcosEnemigosHundidos.put(mensaje.tipoBarco, true);

                        // Actualizar GUI
                        Platform.runLater(() -> this.actualizarTablerosGraficos());

                        // VERIFICAR SI TODOS LOS BARCOS ENEMIGOS ESTÁN HUNDIDOS
                        if (this.todosBarcosEnemigosHundidos()) {
                            Platform.runLater(() -> this.ui.mostrarMensaje("¡🎉 FELICIDADES! ¡HAS HUNDIDO LA FLOTA ENEMIGA Y GANADO EL JUEGO! 🎉"));
                            this.juegoActivo = false;
                            this.miTurno = false;
                            this.manejarVictoria();
                        }
                    }
                    break;

                case "JUEGO_TERMINADO":
                    Platform.runLater(() -> this.ui.mostrarMensaje("¡🎉 FELICIDADES! ¡HAS GANADO! El oponente ha admitido la derrota. 🎉"));
                    this.juegoActivo = false;
                    this.miTurno = false;
                    try {
                        this.conexion.cerrar();
                    } catch (IOException e) {
                        Platform.runLater(() -> this.ui.mostrarError("Error cerrando conexión: " + e.getMessage()));
                    }
                    break;
                default:
                    Platform.runLater(() -> this.ui.mostrarMensaje("Respuesta inesperada: " + respuesta));
            }
        } catch (Exception e) {
            Platform.runLater(() -> this.ui.mostrarError("Error procesando respuesta: " + e.getMessage()));
        }
    }

    private boolean turnoRemoto() throws IOException {
        if (!juegoActivo) return false;

        Platform.runLater(() -> this.ui.mostrarMensaje("Esperando disparo del oponente..."));
        String mensajeEntrante = this.conexion.recibirMensaje();

        if (mensajeEntrante == null) {
            Platform.runLater(() -> this.ui.mostrarError("El oponente se desconectó."));
            juegoActivo = false;
            return false;
        }

        ProtocoloBattleship.Mensaje mensaje = ProtocoloBattleship.parsearMensaje(mensajeEntrante);
        String respuesta = null;

        if ("DISPARAR".equals(mensaje.comando)) {
            boolean impacto = this.juego.recibirDisparo(mensaje.x, mensaje.y);

            Platform.runLater(() -> this.ui.mostrarMensaje("El oponente disparó a (" + mensaje.x + "," + mensaje.y + ")"));

            if (impacto) {
                String tipoBarco = this.juego.obtenerTipoBarcoEn(mensaje.x, mensaje.y);
                if (tipoBarco != null && !"DESCONOCIDO".equals(tipoBarco) && this.juego.estaBarcoCompletamenteHundido(tipoBarco)) {
                    respuesta = ProtocoloBattleship.construirMensajeResultado("HUNDIDO", mensaje.x, mensaje.y, tipoBarco);
                    Platform.runLater(() -> this.ui.mostrarMensaje("¡El oponente hundió tu " + tipoBarco + "!"));

                    // VERIFICAR SI TODOS NUESTROS BARCOS ESTÁN HUNDIDOS (HEMOS PERDIDO)
                    if (this.juego.todosBarcosHundidos()) {
                        Platform.runLater(() -> {
                            this.ui.mostrarMensaje("¡💥 HAS PERDIDO! Todos tus barcos han sido hundidos.");
                            this.actualizarTablerosGraficos();
                        });

                        // Notificar al oponente que ha ganado
                        try {
                            this.conexion.enviarMensaje(ProtocoloBattleship.JUEGO_TERMINADO);
                        } catch (IOException e) {
                            Platform.runLater(() -> this.ui.mostrarError("Error notificando derrota: " + e.getMessage()));
                        }

                        this.juegoActivo = false;
                        try {
                            this.conexion.cerrar();
                        } catch (IOException e) {
                            Platform.runLater(() -> this.ui.mostrarError("Error cerrando conexión: " + e.getMessage()));
                        }
                        return false;
                    }
                } else {
                    respuesta = ProtocoloBattleship.construirMensajeResultado("IMPACTO", mensaje.x, mensaje.y, null);
                    Platform.runLater(() -> this.ui.mostrarMensaje("El oponente impactó tu barco"));
                }
            } else {
                respuesta = ProtocoloBattleship.construirMensajeResultado("FALLO", mensaje.x, mensaje.y, null);
                Platform.runLater(() -> this.ui.mostrarMensaje("El oponente falló el disparo"));
            }

            // Enviar respuesta
            this.conexion.enviarMensaje(respuesta);

        } else if ("JUEGO_TERMINADO".equals(mensaje.comando)) {
            Platform.runLater(() -> this.ui.mostrarMensaje("¡🎉 FELICIDADES! ¡HAS GANADO! El oponente se ha rendido. 🎉"));
            juegoActivo = false;
            try {
                this.conexion.cerrar();
            } catch (IOException e) {
                Platform.runLater(() -> this.ui.mostrarError("Error cerrando conexión: " + e.getMessage()));
            }
            return false;
        }

        Platform.runLater(() -> this.actualizarTablerosGraficos());

        if (juegoActivo) {
            miTurno = true;
            Platform.runLater(() -> this.ui.mostrarMensaje("¡Tu turno! Haz clic en el tablero enemigo para disparar."));
        }

        return juegoActivo;
    }

    private void manejarVictoria() {
        new Thread(() -> {
            try {
                Thread.sleep(50);
                try {
                    this.conexion.enviarMensaje(ProtocoloBattleship.JUEGO_TERMINADO);
                } catch (IOException e) {
                    Platform.runLater(() -> this.ui.mostrarError("Error al notificar victoria: " + e.getMessage()));
                }
                try {
                    this.conexion.cerrar();
                } catch (IOException ignored) { }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void actualizarTablerosGraficos() {
        if (this.tableroPropio != null) this.tableroPropio.actualizarTodo();
        if (this.tableroEnemigo != null) this.tableroEnemigo.actualizarTodo();
    }

    private boolean todosBarcosEnemigosHundidos() {
        for (Boolean hundido : this.barcosEnemigosHundidos.values()) {
            if (!hundido) return false;
        }
        return true;
    }
} 