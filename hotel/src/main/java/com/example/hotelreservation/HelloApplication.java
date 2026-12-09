package com.example.hotelreservation;

import com.example.hotelreservation.ui.LoginView;
import com.example.hotelreservation.ui.Navigator;
import com.example.hotelreservation.util.I18n;
import javafx.application.Application;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle(I18n.t("app.title"));
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        Navigator.init(stage);
        Navigator.show(LoginView::create);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
