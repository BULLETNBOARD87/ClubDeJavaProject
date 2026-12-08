module com.mycompany.clubdejava {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.almasb.fxgl.all;

    opens com.mycompany.clubdejava to javafx.fxml, com.almasb.fxgl.core;
    opens assets.sounds to com.almasb.fxgl.all;
    opens assets.music to com.almasb.fxgl.all;
    exports com.mycompany.clubdejava;
}
