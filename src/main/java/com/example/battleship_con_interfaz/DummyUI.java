package com.example.battleship_con_interfaz;

public class DummyUI implements InterfazUsuario {
    public void mostrarMensaje(String mensaje) {
    }

    public void mostrarError(String mensaje) {
    }

    public String leerLinea(String prompt) {
        return "TEST";
    }

    public String leerOpcion(String prompt, String opcionesValidas) {
        return "test";
    }
}

