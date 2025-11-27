module com.example.battleship_con_interfaz {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.battleship_con_interfaz to javafx.fxml;
    exports com.example.battleship_con_interfaz;
}