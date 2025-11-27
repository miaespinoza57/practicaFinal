package com.example.battleship_con_interfaz;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.Objects;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ConexionSocketTest {
    @Test
    void iniciarServidor() {
        ConexionSocket con = new ConexionSocket(new DummyUI(), true);
        Assertions.assertDoesNotThrow(() -> con.iniciarServidor());
    }

    @Test
    void conectarCliente() {
        ConexionSocket con = new ConexionSocket(new DummyUI(), true);
        Assertions.assertDoesNotThrow(() -> con.conectarCliente("localhost"));
    }

    @Test
    void enviarMensaje() {
        ConexionSocket con = new ConexionSocket(new DummyUI(), true);
        Assertions.assertDoesNotThrow(() -> con.enviarMensaje("HOLA"));
    }

    @Test
    void recibirMensaje() throws IOException {
        ConexionSocket con = new ConexionSocket(new DummyUI(), true);
        Assertions.assertEquals("TEST", con.recibirMensaje());
    }

    @Test
    void cerrar() {
        ConexionSocket con = new ConexionSocket(new DummyUI(), true);
        Objects.requireNonNull(con);
        Assertions.assertDoesNotThrow(con::cerrar);
    }

    @Test
    void intercambiarNombres() {
        ConexionSocket con = new ConexionSocket(new DummyUI(), true);
        Assertions.assertDoesNotThrow(() -> con.intercambiarNombres("Jugador1", false));
    }
}
