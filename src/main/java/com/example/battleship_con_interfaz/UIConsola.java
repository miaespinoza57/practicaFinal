package com.example.battleship_con_interfaz;

import java.util.Scanner;

public class UIConsola implements InterfazUsuario {
    private Scanner scanner;

    public UIConsola() {
        this.scanner = new Scanner(System.in);
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    public void mostrarError(String mensaje) {
        System.err.println(mensaje);
    }

    public String leerLinea(String prompt) {
        System.out.print(prompt);
        return this.scanner.nextLine();
    }

    public String leerOpcion(String prompt, String opcionesValidas) {
        while(true) {
            System.out.println(prompt);
            String entrada = this.scanner.nextLine();

            for(String op : opcionesValidas.split("")) {
                if (op.equals(entrada)) {
                    return entrada;
                }
            }

            System.out.println("Opción inválida, intenta de nuevo.");
        }
    }
}
