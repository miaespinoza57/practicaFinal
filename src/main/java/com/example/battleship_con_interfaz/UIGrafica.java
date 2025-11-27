package com.example.battleship_con_interfaz;

import javafx.application.Platform;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;

public class UIGrafica implements InterfazUsuario {
    private TextArea areaMensajes;

    public UIGrafica(TextArea areaMensajes) {
        this.areaMensajes = areaMensajes;
    }

    public void mostrarMensaje(String mensaje) {
        Platform.runLater(() -> this.areaMensajes.appendText(mensaje + "\n"));
    }

    public void mostrarError(String mensaje) {
        Platform.runLater(() -> this.areaMensajes.appendText("[ERROR] " + mensaje + "\n"));
    }

    public String leerLinea(String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Entrada requerida");
        dialog.setHeaderText(prompt);
        return (String)dialog.showAndWait().orElse("");
    }

    public String leerOpcion(String prompt, String opcionesValidas) {
        ChoiceDialog<String> dialog = new ChoiceDialog();
        dialog.setTitle("Seleccionar Opción");
        dialog.setHeaderText(prompt);

        for(String op : opcionesValidas.split(",")) {
            dialog.getItems().add(op.trim());
        }

        return (String)dialog.showAndWait().orElse("");
    }
}
