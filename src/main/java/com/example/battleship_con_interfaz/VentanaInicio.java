package com.example.battleship_con_interfaz;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class VentanaInicio {
    private String nombre;
    private boolean esServidor;
    private String ip;

    public void mostrar(Runnable callback) {
        Stage stage = new Stage();
        stage.setTitle("Tipo de Partida");

        // Título principal
        Label lblTitulo = new Label("Elije el tipo de partida");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Etiqueta para el nombre (NUEVA)
        Label lblNombre = new Label("Ingresa tu nombre:");
        lblNombre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre del jugador");

        Button btnServidor = new Button("Crear partida (Servidor)");
        Button btnCliente = new Button("Unirse (Cliente)");
        btnServidor.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCliente.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        btnServidor.setPrefWidth((double)160.0F);
        btnCliente.setPrefWidth((double)160.0F);

        HBox filaBotones = new HBox((double)15.0F, new Node[]{btnServidor, btnCliente});
        filaBotones.setAlignment(Pos.CENTER);

        // Etiqueta para la IP (NUEVA)
        Label lblIP = new Label("IP del servidor:");
        lblIP.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        TextField txtIP = new TextField();
        txtIP.setPromptText("Ejemplo: 192.168.1.100");
        txtIP.setDisable(true);

        btnServidor.setOnAction((e) -> {
            this.esServidor = true;
            txtIP.setDisable(true);
            lblIP.setDisable(true); // También deshabilitar la etiqueta
        });

        btnCliente.setOnAction((e) -> {
            this.esServidor = false;
            txtIP.setDisable(false);
            lblIP.setDisable(false); // Habilitar la etiqueta
        });

        Button btnIniciar = new Button("Iniciar");
        btnIniciar.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;");
        btnIniciar.setPrefWidth((double)120.0F);

        btnIniciar.setOnAction((e) -> {
            this.nombre = txtNombre.getText().trim();
            this.ip = txtIP.getText().trim();
            if (this.nombre.isEmpty()) {
                (new Alert(AlertType.ERROR, "Escribe un nombre", new ButtonType[0])).show();
            } else if (!this.esServidor && this.ip.isEmpty()) {
                (new Alert(AlertType.ERROR, "Escribe la IP para conectarte", new ButtonType[0])).show();
            } else {
                stage.close();
                callback.run();
            }
        });

        // Layout modificado con las nuevas etiquetas
        VBox root = new VBox((double)15.0F, new Node[]{
                lblTitulo,
                lblNombre,  // Etiqueta para nombre
                txtNombre,
                filaBotones,
                lblIP,      // Etiqueta para IP
                txtIP,
                btnIniciar
        });
        root.setPadding(new Insets((double)25.0F));
        root.setAlignment(Pos.TOP_CENTER);

        Scene escena = new Scene(root, (double)450.0F, (double)350.0F); // Aumenté un poco el tamaño
        stage.setScene(escena);
        stage.showAndWait();
    }

    public String getNombre() {
        return this.nombre;
    }

    public boolean esServidor() {
        return this.esServidor;
    }

    public String getIP() {
        return this.ip;
    }
}