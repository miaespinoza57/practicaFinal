package com.example.battleship_con_interfaz;


import java.io.IOException;

public interface InterfazRed {
    void iniciarServidor() throws Exception;

    void conectarCliente(String var1) throws Exception;

    void enviarMensaje(String var1) throws IOException;

    String recibirMensaje() throws IOException;

    void cerrar() throws IOException;
    boolean estaConectado();


    void intercambiarNombres(String var1, boolean var2) throws IOException;
}
