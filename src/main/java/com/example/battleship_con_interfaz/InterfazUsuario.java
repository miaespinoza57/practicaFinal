package com.example.battleship_con_interfaz;

public interface InterfazUsuario {
    void mostrarMensaje(String var1);

    void mostrarError(String var1);

    String leerLinea(String var1);

    String leerOpcion(String var1, String var2);
}
