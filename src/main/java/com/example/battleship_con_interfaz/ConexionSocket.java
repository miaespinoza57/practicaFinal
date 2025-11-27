package com.example.battleship_con_interfaz;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class ConexionSocket implements InterfazRed {
    private static final int PUERTO = 12345;
    private static final int TIMEOUT_CONEXION = 30000; // 30 segundos
    private static final int TIMEOUT_LECTURA = 60000; // 60 segundos

    private ServerSocket serverSocket;
    private Socket socket;
    private PrintWriter salida;
    private BufferedReader entrada;
    private InterfazUsuario ui;
    private boolean modoTest = false;
    private boolean conexionExitosa = false;

    public ConexionSocket(InterfazUsuario ui) {
        this.ui = ui;
    }

    // *** CORRECCIÓN EN CONSTRUCTOR PARA MODO TEST ***
    public ConexionSocket(InterfazUsuario ui, boolean modoTest) {
        this.ui = ui;
        this.modoTest = modoTest;
        if (modoTest) {
            this.conexionExitosa = true; // Asumimos conexión exitosa en modo test
        }
    }

    public void iniciarServidor() throws IOException {
        try {
            this.ui.mostrarMensaje("Iniciando servidor en puerto " + PUERTO + "...");
            this.serverSocket = new ServerSocket(PUERTO);
            this.serverSocket.setSoTimeout(TIMEOUT_CONEXION); // Timeout para accept()

            this.ui.mostrarMensaje("Esperando conexión de otro jugador...");
            this.socket = this.serverSocket.accept();
            this.socket.setSoTimeout(TIMEOUT_LECTURA); // Timeout para lectura

            this.ui.mostrarMensaje("Jugador conectado desde: " + this.socket.getInetAddress());
            this.configurarFlujos();
            this.conexionExitosa = true;

        } catch (SocketTimeoutException e) {
            this.ui.mostrarError("Timeout: No se recibió conexión en " + (TIMEOUT_CONEXION/1000) + " segundos");
            this.cerrarRecursos();
            throw new IOException("Timeout esperando conexión", e);
        } catch (IOException e) {
            this.ui.mostrarError("ERROR: No se pudo iniciar el servidor: " + e.getMessage());
            this.cerrarRecursos();
            throw e;
        }
    }

    public void conectarCliente(String ip) throws IOException {
        if (ip == null || ip.trim().isEmpty()) {
            throw new IOException("La dirección IP no puede estar vacía");
        }

        try {
            this.ui.mostrarMensaje("Conectando a " + ip + ":" + PUERTO + "...");
            this.socket = new Socket();
            this.socket.connect(new InetSocketAddress(ip, PUERTO), TIMEOUT_CONEXION);
            this.socket.setSoTimeout(TIMEOUT_LECTURA);

            this.ui.mostrarMensaje("¡Conectado exitosamente!");
            this.configurarFlujos();
            this.conexionExitosa = true;

        } catch (IOException e) {
            this.ui.mostrarError("ERROR: No se pudo conectar con " + ip + ": " + e.getMessage());
            this.cerrarRecursos();
            throw e;
        }
    }

    private void configurarFlujos() throws IOException {
        if (this.socket == null || !this.socket.isConnected()) {
            throw new IOException("Socket no está conectado");
        }

        if (!this.modoTest) {
            this.salida = new PrintWriter(this.socket.getOutputStream(), true);
            this.entrada = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
        }
    }

    private void cerrarRecursos() {
        try {
            if (this.entrada != null) {
                this.entrada.close();
            }
        } catch (IOException e) {
            // Ignorar
        }

        try {
            if (this.salida != null) {
                this.salida.close();
            }
        } catch (Exception e) {
            // Ignorar
        }

        try {
            if (this.socket != null) {
                this.socket.close();
            }
        } catch (IOException e) {
            // Ignorar
        }

        try {
            if (this.serverSocket != null) {
                this.serverSocket.close();
            }
        } catch (IOException e) {
            // Ignorar
        }

        this.socket = null;
        this.serverSocket = null;
        this.salida = null;
        this.entrada = null;
        this.conexionExitosa = false;
    }

    public void enviarMensaje(String msg) throws IOException {
        if (!this.estaConectado()) {
            throw new IOException("No hay conexión activa para enviar mensajes");
        }

        if (this.modoTest) {
            this.ui.mostrarMensaje("TEST: enviarMensaje(" + msg + ")");
        } else if (this.salida != null) {
            this.salida.println(msg);
            // Verificar si hubo error en el envío
            if (this.salida.checkError()) {
                throw new IOException("Error al enviar mensaje a través del socket");
            }
        } else {
            throw new IOException("Salida no está inicializada.");
        }
    }

    public String recibirMensaje() throws IOException {
        if (!this.estaConectado()) {
            throw new IOException("No hay conexión activa para recibir mensajes");
        }

        if (this.modoTest) {
            this.ui.mostrarMensaje("TEST: recibirMensaje()");
            return "TEST";
        } else if (this.entrada != null) {
            String mensaje = this.entrada.readLine();
            if (mensaje == null) {
                throw new IOException("Conexión cerrada por el oponente");
            }
            return mensaje;
        } else {
            throw new IOException("Entrada no está inicializada.");
        }
    }

    public void cerrar() throws IOException {
        if (this.modoTest) {
            this.ui.mostrarMensaje("TEST: cerrar()");
        } else {
            this.cerrarRecursos();
        }
    }

    // *** CORRECCIÓN EN estaConectado() ***
    @Override
    public boolean estaConectado() {
        if (this.modoTest) {
            return this.conexionExitosa;
        } else {
            return this.conexionExitosa &&
                    this.socket != null &&
                    this.socket.isConnected() &&
                    !this.socket.isClosed() &&
                    this.salida != null &&
                    this.entrada != null;
        }
    }

    public void intercambiarNombres(String miNombre, boolean esServidor) throws IOException {
        if (!this.estaConectado()) {
            throw new IOException("No hay conexión establecida. No se pueden intercambiar nombres.");
        }

        if (this.modoTest) {
            this.ui.mostrarMensaje("TEST: intercambiarNombres(" + miNombre + ")");
            return;
        }

        try {
            if (esServidor) {
                // Servidor: primero recibe, luego envía
                this.ui.mostrarMensaje("Esperando nombre del oponente...");
                String nombreOponente = this.recibirMensaje();
                this.ui.mostrarMensaje("Recibido nombre: " + nombreOponente);

                this.ui.mostrarMensaje("Enviando mi nombre...");
                this.enviarMensaje(miNombre);
                this.ui.mostrarMensaje("Jugando contra: " + nombreOponente);
            } else {
                // Cliente: primero envía, luego recibe
                this.ui.mostrarMensaje("Enviando mi nombre...");
                this.enviarMensaje(miNombre);

                this.ui.mostrarMensaje("Esperando nombre del oponente...");
                String nombreOponente = this.recibirMensaje();
                this.ui.mostrarMensaje("Jugando contra: " + nombreOponente);
            }
        } catch (IOException e) {
            this.ui.mostrarError("Error durante intercambio de nombres: " + e.getMessage());
            throw e;
        }
    }
}