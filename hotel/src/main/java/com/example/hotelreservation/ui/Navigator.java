package com.example.hotelreservation.ui;

import com.example.hotelreservation.util.I18n;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.function.Supplier;

public final class Navigator {
    private static Stage stage;
    private static Supplier<Parent> current;

    private Navigator() {}

    public static void init(Stage s) { stage = s; }

    public static void show(Supplier<Parent> screen) {
        current = screen;
        Parent root = screen.get();
        if (stage.getScene() == null) {
            Scene scene = new Scene(root, 1280, 800);
            scene.getStylesheets().add(
                    Navigator.class.getResource("/com/example/hotelreservation/styles.css").toExternalForm());
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
        }
        stage.setTitle(I18n.t("app.title"));
    }

    public static void reload() {
        if (current != null) show(current);
    }
}
