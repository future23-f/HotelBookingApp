package com.example.hotelreservation.ui;

import com.example.hotelreservation.util.I18n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginView {

    public static Parent create() {
        Label logo = new Label("H");
        logo.getStyleClass().add("login-logo");
        Label title = new Label(I18n.t("app.title"));
        title.getStyleClass().add("page-title");
        Label subtitle = new Label(I18n.t("login.subtitle"));
        subtitle.getStyleClass().add("muted");
        VBox heading = new VBox(6, logo, title, subtitle);
        heading.setAlignment(Pos.CENTER);

        Label roleLabel = new Label(I18n.t("login.signinas"));
        roleLabel.getStyleClass().add("field-label");
        ToggleGroup roles = new ToggleGroup();
        ToggleButton userBtn = new ToggleButton(I18n.t("login.user") + "\n" + I18n.t("login.user.sub"));
        ToggleButton adminBtn = new ToggleButton(I18n.t("login.admin") + "\n" + I18n.t("login.admin.sub"));
        for (ToggleButton b : new ToggleButton[]{userBtn, adminBtn}) {
            b.setToggleGroup(roles);
            b.getStyleClass().add("role-btn");
            b.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(b, Priority.ALWAYS);
        }
        userBtn.setSelected(true);
        roles.selectedToggleProperty().addListener((o, oldT, newT) -> {
            if (newT == null) oldT.setSelected(true);
        });
        HBox roleRow = new HBox(12, userBtn, adminBtn);

        TextField username = new TextField();
        username.setPromptText(I18n.t("login.username.prompt"));
        PasswordField password = new PasswordField();
        password.setPromptText(I18n.t("login.password.prompt"));
        Label error = new Label();
        error.getStyleClass().add("error-box");
        error.setMaxWidth(Double.MAX_VALUE);
        error.setWrapText(true);
        Components.setError(error, null);

        Button login = new Button(I18n.t("login.button"));
        login.getStyleClass().add("btn-primary");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setPrefHeight(44);
        login.setDefaultButton(true);

        Label hint = new Label(I18n.t("login.hint"));
        hint.getStyleClass().add("muted-small");
        hint.setWrapText(true);

        login.setOnAction(e -> {
            String u = username.getText().trim();
            String p = password.getText();
            if (u.isEmpty() || p.isEmpty()) {
                Components.setError(error, I18n.t("login.empty"));
                return;
            }
            Toggle selected = roles.getSelectedToggle();
            boolean admin = selected == adminBtn;
            boolean ok = admin ? (u.equals("admin") && p.equals("1234"))
                               : (u.equals("user") && p.equals("1234"));
            if (!ok) {
                Components.setError(error, I18n.t("login.wrong"));
                return;
            }
            Session.setAdmin(admin);
            Navigator.show(admin ? AdminView::create : DashboardView::create);
        });

        VBox card = new VBox(14,
                heading,
                roleLabel, roleRow,
                Components.field(I18n.t("login.username"), username, new Label()),
                Components.field(I18n.t("login.password"), password, new Label()),
                error, login, hint);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(32));
        card.setMaxWidth(420);
        card.setMaxHeight(VBox.USE_PREF_SIZE);

        StackPane content = new StackPane(card, corner());
        content.getStyleClass().add("app-root");
        BorderPane root = new BorderPane(Components.scroll(content, 520, 640));
        root.getStyleClass().add("app-root");
        return root;
    }

    private static HBox corner() {
        HBox t = Components.languageToggle();
        t.setMaxSize(HBox.USE_PREF_SIZE, HBox.USE_PREF_SIZE);
        StackPane.setAlignment(t, Pos.TOP_RIGHT);
        StackPane.setMargin(t, new Insets(20, 24, 0, 0));
        return t;
    }
}
