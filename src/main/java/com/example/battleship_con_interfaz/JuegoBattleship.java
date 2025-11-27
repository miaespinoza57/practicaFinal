package com.example.battleship_con_interfaz;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class JuegoBattleship {
    private static final int TAM = 10;
    char[][] tableroPropio = new char[TAM][TAM];
    char[][] tableroEnemigo = new char[TAM][TAM];
    Map<String, Integer> tamanios;
    private Map<String, Integer> impactos;
    private Random rand = new Random();

    public JuegoBattleship() {
        this.inicializarTablero(this.tableroPropio);
        this.inicializarTablero(this.tableroEnemigo);
        this.tamanios = new HashMap<>();
        this.tamanios.put("PORTAAVIONES", 5);
        this.tamanios.put("ACORAZADO", 4);
        this.tamanios.put("SUBMARINO", 3);
        this.tamanios.put("CRUCERO", 3);
        this.tamanios.put("DESTRUCTOR", 2);
        this.impactos = new HashMap<>();
        this.tamanios.keySet().forEach((b) -> this.impactos.put(b, 0));
    }

    private void inicializarTablero(char[][] t) {
        for (int i = 0; i < TAM; ++i) {
            Arrays.fill(t[i], '~');
        }
    }

    public void colocarBarcosAutomaticamente() {
        for (Map.Entry<String, Integer> entry : this.tamanios.entrySet()) {
            String nombre = entry.getKey();
            int size = entry.getValue();
            this.colocarBarco(nombre, size);
        }
    }

    private void colocarBarco(String nombre, int size) {
        boolean colocado = false;
        while (!colocado) {
            int fila = this.rand.nextInt(TAM);
            int col = this.rand.nextInt(TAM);
            boolean horizontal = this.rand.nextBoolean();
            if (this.puedeColocar(fila, col, size, horizontal)) {
                for (int i = 0; i < size; ++i) {
                    int f = fila + (horizontal ? 0 : i);
                    int c = col + (horizontal ? i : 0);
                    this.tableroPropio[f][c] = nombre.charAt(0);
                }
                colocado = true;
            }
        }
    }

    private boolean puedeColocar(int fila, int col, int size, boolean horiz) {
        for (int i = 0; i < size; ++i) {
            int f = fila + (horiz ? 0 : i);
            int c = col + (horiz ? i : 0);
            if (f >= TAM || c >= TAM) {
                return false;
            }
            if (this.tableroPropio[f][c] != '~') {
                return false;
            }
        }
        return true;
    }

    public boolean yaDisparado(int f, int c) {
        return this.tableroEnemigo[f][c] == 'X' || this.tableroEnemigo[f][c] == 'O' || this.tableroEnemigo[f][c] == 'H';
    }

    public void registrarImpacto(int f, int c) {
        this.tableroEnemigo[f][c] = 'X';
    }

    public void registrarFallo(int f, int c) {
        this.tableroEnemigo[f][c] = 'O';
    }

    public boolean recibirDisparo(int f, int c) {
        char casilla = this.tableroPropio[f][c];

        // Si ya fue disparado aquí, no hacer nada
        if (casilla == 'X' || casilla == 'O' || casilla == 'H') {
            return false;
        }

        if (casilla == '~') {
            this.tableroPropio[f][c] = 'O'; // Fallo
            return false;
        } else { // Es un barco (P, A, S, C, D)
            this.tableroPropio[f][c] = 'X'; // Impacto
            String barco = this.obtenerTipoBarcoPorLetra(casilla);
            if (!"DESCONOCIDO".equals(barco)) {
                this.impactos.put(barco, this.impactos.get(barco) + 1);
            }
            return true;
        }
    }

    public String obtenerTipoBarcoPorLetra(char letra) {
        for (String b : this.tamanios.keySet()) {
            if (b.charAt(0) == letra) {
                return b;
            }
        }
        return "DESCONOCIDO";
    }

    /**
     * Método MEJORADO para obtener el tipo de barco en una posición
     */
    public String obtenerTipoBarcoEn(int f, int c) {
        char letraActual = this.tableroPropio[f][c];

        // Si es una letra de barco original, devolver el tipo
        if (letraActual == 'P' || letraActual == 'A' || letraActual == 'S' ||
                letraActual == 'C' || letraActual == 'D') {
            return this.obtenerTipoBarcoPorLetra(letraActual);
        }

        // Si es un impacto ('X'), buscar en las casillas adyacentes
        if (letraActual == 'X') {
            // Buscar en todas las direcciones para encontrar la letra original del barco
            int[][] direcciones = {{-1,0}, {1,0}, {0,-1}, {0,1}, {-1,-1}, {-1,1}, {1,-1}, {1,1}};
            for (int[] dir : direcciones) {
                int newF = f + dir[0];
                int newC = c + dir[1];
                if (newF >= 0 && newF < TAM && newC >= 0 && newC < TAM) {
                    char ady = this.tableroPropio[newF][newC];
                    if (ady == 'P' || ady == 'A' || ady == 'S' || ady == 'C' || ady == 'D') {
                        return this.obtenerTipoBarcoPorLetra(ady);
                    }
                }
            }

            // Si no encontramos en adyacentes, buscar en todo el tablero por el patrón
            return this.buscarTipoBarcoPorPosicion(f, c);
        }

        return "DESCONOCIDO";
    }

    /**
     * Método NUEVO para buscar el tipo de barco analizando el patrón de impactos
     */
    private String buscarTipoBarcoPorPosicion(int f, int c) {
        // Revisar todos los tipos de barcos
        for (String tipoBarco : this.tamanios.keySet()) {
            char letraBarco = tipoBarco.charAt(0);
            int tamano = this.tamanios.get(tipoBarco);

            // Verificar horizontalmente
            for (int offset = 0; offset < tamano; offset++) {
                boolean encontrado = true;
                // Verificar si esta posición podría ser parte del barco horizontal
                for (int i = 0; i < tamano; i++) {
                    int checkCol = c - offset + i;
                    if (checkCol < 0 || checkCol >= TAM) {
                        encontrado = false;
                        break;
                    }
                    char celda = this.tableroPropio[f][checkCol];
                    // La celda debe ser 'X' o la letra original del barco
                    if (celda != 'X' && celda != letraBarco) {
                        encontrado = false;
                        break;
                    }
                }
                if (encontrado && c >= offset && c < offset + tamano) {
                    return tipoBarco;
                }
            }

            // Verificar verticalmente
            for (int offset = 0; offset < tamano; offset++) {
                boolean encontrado = true;
                // Verificar si esta posición podría ser parte del barco vertical
                for (int i = 0; i < tamano; i++) {
                    int checkFila = f - offset + i;
                    if (checkFila < 0 || checkFila >= TAM) {
                        encontrado = false;
                        break;
                    }
                    char celda = this.tableroPropio[checkFila][c];
                    // La celda debe ser 'X' o la letra original del barco
                    if (celda != 'X' && celda != letraBarco) {
                        encontrado = false;
                        break;
                    }
                }
                if (encontrado && f >= offset && f < offset + tamano) {
                    return tipoBarco;
                }
            }
        }

        return "DESCONOCIDO";
    }

    /**
     * Método MEJORADO para verificar si un barco está completamente hundido
     */
    public boolean estaBarcoCompletamenteHundido(String tipoBarco) {
        char letraBarco = tipoBarco.charAt(0);
        int tamanoEsperado = this.tamanios.get(tipoBarco);
        int contadorImpactos = 0;

        // Contar todos los impactos ('X') que pertenecen a este barco
        for (int f = 0; f < TAM; f++) {
            for (int c = 0; c < TAM; c++) {
                char celda = this.tableroPropio[f][c];
                if (celda == 'X') {
                    String tipoEnCelda = this.obtenerTipoBarcoEn(f, c);
                    if (tipoBarco.equals(tipoEnCelda)) {
                        contadorImpactos++;
                    }
                } else if (celda == letraBarco) {
                    // Si todavía hay una casilla con la letra original, el barco no está hundido
                    return false;
                }
            }
        }

        // El barco está hundido si tenemos el número correcto de impactos
        return contadorImpactos >= tamanoEsperado;
    }

    /**
     * Metodo para verificar hundimiento
     */
    public boolean estaBarcoHundido(String tipoBarco) {
        return this.estaBarcoCompletamenteHundido(tipoBarco);
    }

    public boolean todosBarcosHundidos() {
        for (String barco : this.tamanios.keySet()) {
            if (!this.estaBarcoCompletamenteHundido(barco)) {
                return false;
            }
        }
        return true;
    }

    public java.util.Set<String> obtenerNombresBarcos() {
        return this.tamanios.keySet();
    }

    /**
     *  barcos enemigos hundidos
     */
    public void marcarBarcoHundidoEnemigo(String tipoBarco, int f, int c) {
        int size = this.tamanios.getOrDefault(tipoBarco, 0);
        if (size <= 0) return;

        // Marcar la casilla inicial
        this.tableroEnemigo[f][c] = 'H';

        // Buscar y marcar todas las casillas horizontales del barco
        boolean horizontal = true;
        int count = 1;

        // Buscar a la izquierda
        for (int col = c - 1; col >= 0 && count < size; col--) {
            if (this.tableroEnemigo[f][col] == 'X' || this.tableroEnemigo[f][col] == 'H') {
                this.tableroEnemigo[f][col] = 'H';
                count++;
            } else {
                break;
            }
        }

        // Buscar a la derecha
        for (int col = c + 1; col < TAM && count < size; col++) {
            if (this.tableroEnemigo[f][col] == 'X' || this.tableroEnemigo[f][col] == 'H') {
                this.tableroEnemigo[f][col] = 'H';
                count++;
            } else {
                break;
            }
        }

        // Si no encontramos suficientes casillas horizontalmente, intentar verticalmente
        if (count < size) {
            // Resetear el contador y probar vertical
            count = 1;
            this.tableroEnemigo[f][c] = 'H'; // Asegurar que la inicial esté marcada

            // Buscar hacia arriba
            for (int row = f - 1; row >= 0 && count < size; row--) {
                if (this.tableroEnemigo[row][c] == 'X' || this.tableroEnemigo[row][c] == 'H') {
                    this.tableroEnemigo[row][c] = 'H';
                    count++;
                } else {
                    break;
                }
            }

            // Buscar hacia abajo
            for (int row = f + 1; row < TAM && count < size; row++) {
                if (this.tableroEnemigo[row][c] == 'X' || this.tableroEnemigo[row][c] == 'H') {
                    this.tableroEnemigo[row][c] = 'H';
                    count++;
                } else {
                    break;
                }
            }
        }
    }

    // Métodos auxiliares para debugging
    public void mostrarEstadoBarcos() {
        System.out.println("=== ESTADO DE BARCOS ===");
        for (String barco : this.tamanios.keySet()) {
            boolean hundido = this.estaBarcoCompletamenteHundido(barco);
            System.out.println(barco + ": " + (hundido ? "HUNDIDO" : "A FLOTE"));
        }
        System.out.println("Todos hundidos: " + this.todosBarcosHundidos());
    }

    public void mostrarTableroPropio() {
        this.mostrar(this.tableroPropio);
    }

    public void mostrarTableroEnemigo() {
        this.mostrar(this.tableroEnemigo);
    }

    private void mostrar(char[][] t) {
        System.out.println("  0 1 2 3 4 5 6 7 8 9");
        for (int i = 0; i < TAM; i++) {
            System.out.print(i + " ");
            for (int j = 0; j < TAM; j++) {
                System.out.print(t[i][j] + " ");
            }
            System.out.println();
        }
    }
}