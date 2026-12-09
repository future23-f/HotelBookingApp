package com.example.hotelreservation.ui;

import com.example.hotelreservation.data.HotelData;
import com.example.hotelreservation.model.Reservation;
import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.util.I18n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.function.Supplier;
import java.util.List;

public class DashboardView {

    public static Parent create() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(Components.header(false, true, "", "Client"));

        Label title = new Label(I18n.t("dash.title"));
        title.getStyleClass().add("page-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(16, title, spacer,
                legend(I18n.t("dash.available"), "dot-available"),
                legend(I18n.t("dash.occupied"), "dot-occupied"));
        top.setAlignment(Pos.CENTER_LEFT);

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        for (int i = 0; i < 5; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(20);
            grid.getColumnConstraints().add(cc);
        }
        int i = 0;
        for (Room room : HotelData.get().getRooms()) {
            grid.add(card(room), i % 5, i / 5);
            i++;
        }

        VBox content = new VBox(16, top, grid);
        content.setPadding(new Insets(16, 40, 24, 40));
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll");
        root.setCenter(scroll);
        return root;
    }

    private static HBox legend(String text, String dotClass) {
        Circle dot = new Circle(6);
        dot.getStyleClass().add(dotClass);
        Label l = new Label(text);
        l.getStyleClass().add("muted-small");
        HBox box = new HBox(6, dot, l);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    static String facilitiesShort(Room r) {
        List<String> names = new ArrayList<>();
        for (String f : r.getFacilities()) names.add(I18n.t("fac." + f));
        return String.join(" · ", names.subList(0, Math.min(2, names.size())));
    }

    private static VBox card(Room r) {
        Label photo = new Label(I18n.t("type." + r.getType()));
        photo.getStyleClass().add(r.isOccupied() ? "room-photo-occupied" : "room-photo");
        photo.setMaxWidth(Double.MAX_VALUE);
        photo.setPrefHeight(100);
        photo.setAlignment(Pos.CENTER);

        Label name = new Label(I18n.f("dash.room", r.getNumber()));
        name.getStyleClass().add("room-name");
        Label type = new Label(I18n.t("type." + r.getType()) + " · " + r.getCapacity() + " ☺");
        type.getStyleClass().add("muted-small");
        Label price = new Label(I18n.f("dash.night", Components.money(r.getPricePerNight())));
        price.getStyleClass().add("room-price");

        Label badge = new Label(I18n.t(r.isOccupied() ? "dash.occupied" : "dash.available"));
        badge.getStyleClass().add(r.isOccupied() ? "badge-occupied" : "badge-available");
        Label fac = new Label(facilitiesShort(r));
        fac.getStyleClass().add("muted-small");
        VBox badgeBox = new VBox(4, badge, fac);
        badgeBox.setAlignment(Pos.CENTER_LEFT);

        Button reserve = reserveButton(r, DashboardView::create, "form.back");

        Button availability = new Button(I18n.t(r.isOccupied() ? "dash.markAvailable" : "dash.markOccupied"));
        availability.getStyleClass().add("btn-secondary");
        availability.setMaxWidth(Double.MAX_VALUE);
        availability.setOnAction(e -> {
            r.setOccupied(!r.isOccupied());
            Navigator.reload();
        });

        VBox info = new VBox(6, name, type, price, badgeBox, stayInfo(r), reserve, availability);
        info.setPadding(new Insets(12, 16, 16, 16));
        VBox.setMargin(reserve, new Insets(6, 0, 0, 0));

        VBox card = new VBox(photo, info);
        card.getStyleClass().add("card");
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    static VBox stayInfo(Room r) {
        VBox box = new VBox(3);
        if (!r.isOccupied()) {
            box.setVisible(false);
            box.setManaged(false);
            return box;
        }
        box.getStyleClass().add("stay-box");
        LocalDate today = LocalDate.now();
        Reservation stay = HotelData.get().currentStay(r, today);
        if (stay != null) {
            Label guest = new Label(I18n.f("dash.stay.guest", stay.getShortName(), stay.getId()));
            guest.getStyleClass().add("stay-strong");
            Label in = new Label(I18n.f("dash.stay.in", Components.date(stay.getCheckIn())));
            Label out = new Label(stay.getCheckOut().equals(today)
                    ? I18n.f("dash.stay.out.today", Components.date(stay.getCheckOut()))
                    : I18n.f("dash.stay.out", Components.date(stay.getCheckOut())));
            in.getStyleClass().add("stay-text");
            out.getStyleClass().add("stay-text");
            box.getChildren().addAll(guest, in, out);
        }

        List<Reservation> upcoming = new ArrayList<>(HotelData.get().bookedStays(r, today));
        upcoming.remove(stay);
        if (!upcoming.isEmpty()) {
            Label head = new Label(I18n.t("dash.stay.booked"));
            head.getStyleClass().add("stay-strong");
            box.getChildren().add(head);
            int shown = Math.min(3, upcoming.size());
            for (int i = 0; i < shown; i++) {
                Reservation u = upcoming.get(i);
                Label line = new Label("• " + Components.date(u.getCheckIn()) + " → "
                        + Components.date(u.getCheckOut()) + "  (" + u.getId() + ")");
                line.getStyleClass().add("stay-text");
                box.getChildren().add(line);
            }
            if (upcoming.size() > shown) {
                Label more = new Label(I18n.f("dash.stay.more", upcoming.size() - shown));
                more.getStyleClass().add("stay-text");
                box.getChildren().add(more);
            }
        }

        if (stay == null && upcoming.isEmpty()) {
            Label none = new Label(I18n.t("dash.stay.unknown"));
            none.getStyleClass().add("stay-text");
            none.setWrapText(true);
            box.getChildren().add(none);
        }
        Label free = new Label(I18n.f("dash.stay.free", Components.date(HotelData.get().freeFrom(r))));
        free.getStyleClass().add("stay-free");
        box.getChildren().add(free);
        return box;
    }

    static Button reserveButton(Room r, Supplier<Parent> backTo, String backKey) {
        Button reserve = new Button(r.isOccupied()
                ? I18n.f("dash.reserve.from", Components.date(HotelData.get().freeFrom(r)))
                : I18n.t("dash.reserve"));
        reserve.getStyleClass().add("btn-primary");
        reserve.setMaxWidth(Double.MAX_VALUE);
        reserve.setOnAction(e -> {
            if (!HotelData.get().getRooms().contains(r)) {
                Components.showError(I18n.f("res.err.roomgone", r.getNumber()));
                Navigator.reload();
                return;
            }
            LocalDate suggested = r.isOccupied() ? HotelData.get().freeFrom(r) : null;
            Navigator.show(() -> ReservationFormView.create(r, suggested, backTo, backKey));
        });
        return reserve;
    }
}
