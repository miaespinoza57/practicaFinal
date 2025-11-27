package com.example.battleship_con_interfaz;

import com.example.battleship_con_interfaz.InterfazRed;
import com.example.battleship_con_interfaz.InterfazUsuario;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Stub para InterfazRed
class StubConexion implements InterfazRed {
    private boolean conectado = true;
    private List<String> mensajesEnviados = new ArrayList<>();
    private List<String> mensajesParaRecibir = new ArrayList<>();
    private int indiceRecibir = 0;

    public void agregarMensajeParaRecibir(String msg) {
        mensajesParaRecibir.add(msg);
    }

    @Override
    public boolean estaConectado() {
        return conectado;
    }

    @Override
    public void intercambiarNombres(String var1, boolean var2) throws IOException {

    }

    @Override
    public void iniciarServidor() throws Exception {

    }

    @Override
    public void conectarCliente(String var1) throws Exception {

    }

    @Override
    public void enviarMensaje(String msg) {
        mensajesEnviados.add(msg);
    }

    @Override
    public String recibirMensaje() {
        if (indiceRecibir < mensajesParaRecibir.size()) {
            return mensajesParaRecibir.get(indiceRecibir++);
        }
        return null;
    }

    @Override
    public void cerrar() {
        conectado = false;
    }

    public List<String> getMensajesEnviados() {
        return mensajesEnviados;
    }
}

// Stub para InterfazUsuario
class StubUI implements InterfazUsuario {
    List<String> mensajes = new ArrayList<>();
    List<String> errores = new ArrayList<>();

    @Override
    public void mostrarMensaje(String msg) {
        mensajes.add(msg);
        System.out.println("MSG: " + msg);
    }

    @Override
    public void mostrarError(String msg) {
        errores.add(msg);
        System.err.println("ERR: " + msg);
    }

    @Override
    public String leerLinea(String var1) {
        return "";
    }

    @Override
    public String leerOpcion(String var1, String var2) {
        return "";
    }
}
