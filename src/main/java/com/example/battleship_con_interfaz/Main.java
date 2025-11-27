package com.example.battleship_con_interfaz;

import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        System.out.println("Selecciona interfaz:");
        System.out.println("1. Consola");
        System.out.println("2. Gráfica");
        Scanner sc = new Scanner(System.in);
        String op = sc.nextLine();

        if (op.equals("1")) {
            UIConsola ui = new UIConsola();
            JuegoBattleship juego = new JuegoBattleship();
            ConexionSocket conexion = new ConexionSocket(ui);

            try {
                String rol = ui.leerOpcion("Eres servidor (s) o cliente (c)?", "s,c");
                boolean esServidor = rol.equalsIgnoreCase("s");
                String nombre = ui.leerLinea("Escribe tu nombre: ");

                if (esServidor) {
                    ui.mostrarMensaje("Iniciando servidor...");
                    conexion.iniciarServidor();
                } else {
                    String ip = ui.leerLinea("Escribe la IP del servidor: ");
                    ui.mostrarMensaje("Conectando a " + ip + "...");
                    conexion.conectarCliente(ip);
                }

                conexion.intercambiarNombres(nombre, esServidor);

                // Pasar esServidor al controlador
                ControladorJuego controlador = new ControladorJuego(juego, conexion, ui, esServidor);
                controlador.iniciar();
            } catch (Exception e) {
                ui.mostrarError("Error: " + e.getMessage());
                e.printStackTrace();
            }

        } else {
            AplicacionGrafica.launch(AplicacionGrafica.class);
        }
    }
}