package com.example.hotelreservation.ui;

import com.example.hotelreservation.util.I18n;
import javafx.beans.binding.Bindings;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import com.example.hotelreservation.data.HotelData;
import com.example.hotelreservation.model.Reservation;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Tooltip;
import javafx.scene.control.ScrollPane;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Components {

    private Components() {}

    public static String money(double v) {
        return String.format(Locale.ROOT, "€%.0f", v);
    }

    public static String date(LocalDate d) {
        return d.format(DateTimeFormatter.ofPattern("dd MMM yyyy",
                I18n.isGreek() ? Locale.forLanguageTag("el") : Locale.ENGLISH));
    }

    public static ScrollPane scroll(Region content, double minW, double minH) {
        content.setMinSize(minW, minH);
        ScrollPane s = new ScrollPane(content);
        s.setFitToWidth(true);
        s.setFitToHeight(true);
        s.getStyleClass().add("scroll");
        return s;
    }

    public static Button confirmButton() {
        Button b = new Button(I18n.t("det.confirm"));
        b.getStyleClass().add("btn-success");
        b.setMaxWidth(Double.MAX_VALUE);
        showConfirm(b, null);
        return b;
    }

    public static void showConfirm(Button b, Reservation r) {
        boolean pending = r != null && "Pending".equals(r.getStatus());
        b.setVisible(pending);
        b.setManaged(pending);
        boolean ended = pending && r.getCheckOut().isBefore(LocalDate.now());
        b.setDisable(ended);
        b.setTooltip(ended ? new Tooltip(I18n.f("det.confirm.past", r.getId())) : null);
    }

    public static void confirmPending(Reservation r, Runnable after) {
        if (r == null) return;
        if (r.isCancelled()) { showError(I18n.f("det.confirm.cancelled", r.getId())); return; }
        if (!"Pending".equals(r.getStatus())) { showError(I18n.f("det.confirm.already", r.getId())); return; }
        if (r.getCheckOut().isBefore(LocalDate.now())) { showError(I18n.f("det.confirm.past", r.getId())); return; }
        if (!HotelData.get().getRooms().contains(r.getRoom())) {
            showError(I18n.f("res.err.roomgone", r.getRoom().getNumber()));
            return;
        }
        ButtonType yes = new ButtonType(I18n.t("yes"), ButtonType.YES.getButtonData());
        ButtonType no = new ButtonType(I18n.t("no"), ButtonType.NO.getButtonData());
        Alert q = new Alert(Alert.AlertType.CONFIRMATION, I18n.f("det.confirm.q", r.getId(), r.getFullName()), yes, no);
        q.setTitle(I18n.t("confirm"));
        q.setHeaderText(I18n.t("det.confirm"));
        q.showAndWait().ifPresent(bt -> {
            if (bt != yes) return;
            r.setStatus("Confirmed");
            Alert done = new Alert(Alert.AlertType.INFORMATION, I18n.f("det.confirm.done", r.getId()));
            done.setTitle(I18n.t("info"));
            done.setHeaderText(I18n.t("det.done"));
            done.showAndWait();
            after.run();
        });
    }

    public static void showError(String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message);
        a.setTitle(I18n.t("error"));
        a.setHeaderText(I18n.t("error"));
        a.showAndWait();
    }

    public static HBox languageToggle() {
        Button en = new Button("EN");
        Button el = new Button("EL");
        en.getStyleClass().add("lang-btn");
        el.getStyleClass().add("lang-btn");
        (I18n.isGreek() ? el : en).getStyleClass().add("lang-active");
        en.setOnAction(e -> { I18n.setGreek(false); Navigator.reload(); });
        el.setOnAction(e -> { I18n.setGreek(true); Navigator.reload(); });
        HBox box = new HBox(2, en, el);
        box.getStyleClass().add("lang-box");
        box.setAlignment(Pos.CENTER);
        return box;
    }

    public static HBox header(boolean admin, boolean search, String query, String mode) {
        HBox bar = new HBox(16);
        bar.getStyleClass().add("header");
        bar.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("H");
        logo.getStyleClass().add("brand-logo");
        Label name = new Label(I18n.t("hotel.name"));
        name.getStyleClass().add("brand-name");
        HBox brand = new HBox(10, logo, name);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setCursor(Cursor.HAND);
        brand.setMinWidth(200);
        brand.setOnMouseClicked(e -> Navigator.show(
                Session.isAdmin() ? AdminView::create : DashboardView::create));

        Region left = new Region();
        Region right = new Region();
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        bar.getChildren().addAll(brand, left);

        if (search) {
            TextField field = new TextField(query);
            field.setPrefWidth(400);
            field.setPromptText(I18n.t("search.prompt"));
            Button go = new Button(I18n.t("search"));
            go.getStyleClass().add("btn-primary");
            go.disableProperty().bind(Bindings.createBooleanBinding(
                    () -> field.getText() == null || field.getText().isBlank(), field.textProperty()));

            Tooltip problemTip = new Tooltip();
            problemTip.setAutoHide(true);
            problemTip.getStyleClass().add("search-error-tip");
            field.textProperty().addListener((o, a, b) -> {
                field.getStyleClass().remove("field-invalid");
                problemTip.hide();
            });
            Runnable run = () -> {
                String q = field.getText() == null ? "" : field.getText().trim();
                String problem = SearchResultsView.problem(q);
                if (problem != null) {
                    if (!field.getStyleClass().contains("field-invalid")) field.getStyleClass().add("field-invalid");
                    problemTip.setText(problem);
                    Point2D p = field.localToScreen(0, field.getHeight() + 4);
                    if (p != null) problemTip.show(field, p.getX(), p.getY());
                    field.requestFocus();
                    return;
                }
                Navigator.show(() -> SearchResultsView.create(q));
            };
            go.setOnAction(e -> run.run());
            field.setOnAction(e -> run.run());
            Button reservations = new Button(I18n.t("res.button"));
            reservations.getStyleClass().add("btn-secondary");
            reservations.setOnAction(e -> Navigator.show(ReservationsView::create));
            HBox searchBar = new HBox(8, field, go, reservations);
            searchBar.setAlignment(Pos.CENTER);
            bar.getChildren().add(searchBar);
        }

        Label chip = new Label(I18n.t(admin ? "role.admin" : "role.user"));
        chip.getStyleClass().add("role-chip");
        Button logout = new Button(I18n.t("logout"));
        logout.getStyleClass().add("btn-secondary");
        logout.setOnAction(e -> {
            Session.setAdmin(false);
            Navigator.show(LoginView::create);
        });
        bar.getChildren().addAll(right, languageToggle(), chip, logout);
        return bar;
    }

    public static Label errorLabel() {
        Label l = new Label();
        l.getStyleClass().add("field-error");
        l.setWrapText(true);
        setError(l, null);
        return l;
    }

    public static void setError(Label l, String msg) {
        boolean has = msg != null;
        l.setText(has ? msg : "");
        l.setVisible(has);
        l.setManaged(has);
    }

    public static boolean check(Label err, String msg) {
        setError(err, msg);
        return msg == null;
    }

    public static VBox field(String label, Control control, Label err) {
        Label t = new Label(label);
        t.getStyleClass().add("field-label");
        control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(5, t, control, err);
    }

    public static Label statusPill(String status) {
        Label l = new Label(I18n.t("status." + status));
        l.getStyleClass().addAll("pill", "pill-" + status.toLowerCase(Locale.ROOT));
        return l;
    }
}
