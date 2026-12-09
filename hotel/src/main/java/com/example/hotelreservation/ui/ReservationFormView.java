package com.example.hotelreservation.ui;

import com.example.hotelreservation.data.HotelData;
import com.example.hotelreservation.model.Reservation;
import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.util.I18n;
import com.example.hotelreservation.util.Validator;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.function.Supplier;

public class ReservationFormView {

    public static Parent create(Room room) {
        return create(room, null, DashboardView::create);
    }

    public static Parent create(Room room, LocalDate suggestedIn, Supplier<Parent> backTo) {
        boolean fromDashboard = room != null && suggestedIn == null;
        return create(room, suggestedIn, backTo, fromDashboard ? "form.back" : "form.back.res");
    }

    public static Parent create(Room room, LocalDate suggestedIn, Supplier<Parent> backTo, String backKey) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(Components.header(false, false, "", "Client"));

        Button back = new Button(I18n.t(backKey));
        back.getStyleClass().add("btn-secondary");
        back.setOnAction(e -> Navigator.show(backTo));

        ComboBox<Room> roomBox = new ComboBox<>(FXCollections.observableArrayList(HotelData.get().getRooms()));
        roomBox.setPromptText(I18n.t("form.room.prompt"));
        roomBox.setPlaceholder(new Label(I18n.t("form.room.none")));
        roomBox.setConverter(new StringConverter<>() {
            @Override public String toString(Room r) {
                return r == null ? "" : I18n.f("form.room.option", r.getNumber(), I18n.t("type." + r.getType()),
                        Components.money(r.getPricePerNight()), r.getCapacity());
            }
            @Override public Room fromString(String s) { return null; }
        });
        if (room != null && HotelData.get().getRooms().contains(room)) roomBox.setValue(room);

        TextField firstName = new TextField();
        firstName.setPromptText(I18n.t("form.eg.first"));
        TextField lastName = new TextField();
        lastName.setPromptText(I18n.t("form.eg.last"));
        TextField phone = new TextField();
        phone.setPromptText("+30 690 000 0000");
        TextField email = new TextField();
        email.setPromptText("name@example.com");

        DatePicker checkIn = new DatePicker();
        DatePicker checkOut = new DatePicker();
        for (DatePicker dp : new DatePicker[]{checkIn, checkOut}) {
            dp.setEditable(false);
            dp.setPromptText(I18n.t("form.selectdate"));
            dp.setMaxWidth(Double.MAX_VALUE);
        }
        checkIn.setDayCellFactory(p -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("booked-day");
                if (empty || item == null) { setDisable(true); return; }
                Room r = roomBox.getValue();
                boolean booked = r != null && !item.isBefore(LocalDate.now())
                        && (HotelData.get().isBookedNight(r, item)
                            || (r.isOccupied() && item.equals(LocalDate.now())));
                if (booked) getStyleClass().add("booked-day");
                setDisable(item.isBefore(LocalDate.now()) || booked);
            }
        });
        checkOut.setDayCellFactory(p -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setDisable(true); return; }
                LocalDate in = checkIn.getValue();
                Room r = roomBox.getValue();
                setDisable(item.isBefore(LocalDate.now())
                        || (in != null && !item.isAfter(in))
                        || (in != null && ChronoUnit.DAYS.between(in, item) > Validator.MAX_NIGHTS)
                        || (in != null && r != null && item.isAfter(in)
                            && HotelData.get().findConflict(r, in, item) != null));
            }
        });
        checkIn.valueProperty().addListener((o, a, in) -> {
            LocalDate out = checkOut.getValue();
            if (in != null && (out == null || !out.isAfter(in))) checkOut.setValue(in.plusDays(1));
        });

        ComboBox<Integer> guests = new ComboBox<>();
        ComboBox<String> service = new ComboBox<>(
                FXCollections.observableArrayList(HotelData.SERVICES.keySet()));
        service.setConverter(new StringConverter<>() {
            @Override public String toString(String v) { return v == null ? "" : I18n.t("service." + v); }
            @Override public String fromString(String s) { return s; }
        });
        service.setValue("None");
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("Confirmed", "Pending"));
        status.setConverter(new StringConverter<>() {
            @Override public String toString(String v) { return v == null ? "" : I18n.t("status." + v); }
            @Override public String fromString(String s) { return s; }
        });
        status.setValue("Confirmed");
        Label statusHint = new Label();
        statusHint.getStyleClass().add("muted-small");
        statusHint.setWrapText(true);
        Runnable statusText = () -> Components.setError(statusHint,
                "Pending".equals(status.getValue()) ? I18n.t("form.status.pending.hint") : null);
        status.valueProperty().addListener((o, a, b) -> statusText.run());
        statusText.run();
        Label eStatus = Components.errorLabel();

        TextArea requests = new TextArea();
        requests.setPromptText(I18n.t("form.optional"));
        requests.setPrefRowCount(2);

        Label eRoom = Components.errorLabel();
        Label eFirst = Components.errorLabel();
        Label eLast = Components.errorLabel();
        Label ePhone = Components.errorLabel();
        Label eEmail = Components.errorLabel();
        Label eIn = Components.errorLabel();
        Label eOut = Components.errorLabel();
        Label eGuests = Components.errorLabel();
        Label eRequests = Components.errorLabel();

        GridPane form = new GridPane();
        form.setHgap(20);
        form.setVgap(14);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(50);
            form.getColumnConstraints().add(cc);
        }
        form.add(Components.field(I18n.t("form.room"), roomBox, eRoom), 0, 0, 2, 1);
        form.add(Components.field(I18n.t("form.first"), firstName, eFirst), 0, 1);
        form.add(Components.field(I18n.t("form.last"), lastName, eLast), 1, 1);
        form.add(Components.field(I18n.t("form.phone"), phone, ePhone), 0, 2);
        form.add(Components.field(I18n.t("form.email"), email, eEmail), 1, 2);
        VBox checkInField = Components.field(I18n.t("form.checkin"), checkIn, eIn);
        Label calendarHint = new Label(I18n.t("form.calendar.hint"));
        calendarHint.getStyleClass().add("muted-small");
        calendarHint.setWrapText(true);
        checkInField.getChildren().add(calendarHint);
        form.add(checkInField, 0, 3);
        form.add(Components.field(I18n.t("form.checkout"), checkOut, eOut), 1, 3);
        form.add(Components.field(I18n.t("form.guests"), guests, eGuests), 0, 4);
        form.add(Components.field(I18n.t("form.services"), service, new Label()), 1, 4);
        VBox statusField = Components.field(I18n.t("form.status"), status, eStatus);
        statusField.getChildren().add(statusHint);
        form.add(statusField, 0, 5);
        form.add(Components.field(I18n.t("form.requests"), requests, eRequests), 0, 6, 2, 1);

        Label selected = new Label();
        selected.getStyleClass().add("selected-room");
        selected.setMaxWidth(Double.MAX_VALUE);
        Label afterHint = new Label();
        afterHint.getStyleClass().add("muted-small");
        afterHint.setWrapText(true);
        Components.setError(afterHint, null);
        Label formError = new Label();
        formError.getStyleClass().add("error-box");
        formError.setMaxWidth(Double.MAX_VALUE);
        formError.setWrapText(true);
        Components.setError(formError, null);

        Label nightsVal = new Label("–");
        Label rateVal = new Label("–");
        Label serviceVal = new Label(Components.money(0));
        Label totalVal = new Label("–");
        totalVal.getStyleClass().add("total-value");
        Label roomLine = new Label();
        roomLine.getStyleClass().add("muted");
        Runnable update = () -> {
            Room r = roomBox.getValue();
            LocalDate in = checkIn.getValue();
            LocalDate out = checkOut.getValue();
            long nights = (in != null && out != null && out.isAfter(in)) ? ChronoUnit.DAYS.between(in, out) : 0;
            double svc = HotelData.SERVICES.getOrDefault(service.getValue(), 0.0);
            nightsVal.setText(nights > 0 ? String.valueOf(nights) : "–");
            rateVal.setText(r == null ? "–" : Components.money(r.getPricePerNight()));
            serviceVal.setText(Components.money(svc));
            totalVal.setText(nights > 0 && r != null ? Components.money(nights * r.getPricePerNight() + svc) : "–");
            roomLine.setText(r == null ? I18n.t("form.noroom")
                    : I18n.f("dash.room", r.getNumber()) + " · " + I18n.t("type." + r.getType()));
            selected.setText(r == null ? I18n.t("form.noroom")
                    : I18n.f("form.selected", r.getNumber(), I18n.t("type." + r.getType()),
                             Components.money(r.getPricePerNight())));
        };

        Runnable liveAvailability = () -> {
            Room r = roomBox.getValue();
            LocalDate in = checkIn.getValue();
            LocalDate out = checkOut.getValue();
            if (r != null && in != null) {
                Components.setError(eIn, r.isOccupied() && in.equals(LocalDate.now())
                        ? I18n.f("form.occupied.today.free", r.getNumber(),
                                 Components.date(HotelData.get().freeFrom(r)))
                        : null);
            }
            if (r == null || in == null || out == null || !out.isAfter(in)) return;
            Components.setError(eOut, conflictMessage(r, in, out));
        };

        Runnable fillGuests = () -> {
            Room r = roomBox.getValue();
            Integer prev = guests.getValue();
            guests.getItems().clear();
            if (r == null) {
                guests.setDisable(true);
                guests.setValue(null);
                return;
            }
            for (int i = 1; i <= r.getCapacity(); i++) guests.getItems().add(i);
            guests.setDisable(false);
            guests.setValue(prev != null && prev <= r.getCapacity() ? prev : 1);
        };

        roomBox.valueProperty().addListener((o, a, b) -> {
            Components.setError(eRoom, null);
            Components.setError(eGuests, null);
            fillGuests.run();
            update.run();
            liveAvailability.run();
        });
        checkIn.valueProperty().addListener((o, a, b) -> { Components.setError(eIn, null); update.run(); liveAvailability.run(); });
        checkOut.valueProperty().addListener((o, a, b) -> { Components.setError(eOut, null); update.run(); liveAvailability.run(); });
        service.valueProperty().addListener((o, a, b) -> update.run());
        fillGuests.run();
        update.run();

        if (suggestedIn != null && roomBox.getValue() != null) {
            LocalDate start = suggestedIn.isBefore(LocalDate.now()) ? LocalDate.now() : suggestedIn;
            if (roomBox.getValue().isOccupied() && start.equals(LocalDate.now())) start = start.plusDays(1);
            start = HotelData.get().nextFreeDate(roomBox.getValue(), start);
            checkIn.setValue(start);
            afterHint.setText(I18n.f("form.after.hint", Components.date(start), roomBox.getValue().getNumber()));
            afterHint.setVisible(true);
            afterHint.setManaged(true);
        }

        Label summaryTitle = new Label(I18n.t("sum.title"));
        summaryTitle.getStyleClass().add("card-title");
        VBox summary = new VBox(12, summaryTitle, roomLine,
                row(I18n.t("sum.nights"), nightsVal), row(I18n.t("sum.rate"), rateVal),
                row(I18n.t("sum.services"), serviceVal), row(I18n.t("sum.total"), totalVal));
        summary.getStyleClass().add("card");
        summary.setPadding(new Insets(20));
        summary.setPrefWidth(400);
        summary.setMinWidth(340);
        summary.setMaxHeight(VBox.USE_PREF_SIZE);

        Button cancel = new Button(I18n.t("form.cancel"));
        cancel.getStyleClass().add("btn-secondary");
        cancel.setOnAction(e -> Navigator.show(backTo));
        Button confirm = new Button(I18n.t("form.confirm"));
        confirm.getStyleClass().add("btn-primary");
        confirm.setOnAction(e -> {
            Room r = roomBox.getValue();
            boolean ok = true;
            ok &= Components.check(eRoom, r == null ? I18n.t("v.room.empty") : null);
            ok &= Components.check(eFirst, Validator.name(firstName.getText(), I18n.t("form.first")));
            ok &= Components.check(eLast, Validator.name(lastName.getText(), I18n.t("form.last")));
            ok &= Components.check(ePhone, Validator.phone(phone.getText()));
            ok &= Components.check(eEmail, Validator.email(email.getText()));
            ok &= Components.check(eIn, Validator.checkIn(checkIn.getValue()));
            ok &= Components.check(eOut, Validator.checkOut(checkIn.getValue(), checkOut.getValue()));
            ok &= Components.check(eGuests, Validator.guests(guests.getValue(), r));
            ok &= Components.check(eRequests, Validator.requests(requests.getText()));
            ok &= Components.check(eStatus, status.getValue() == null ? I18n.t("v.status.empty") : null);

            if (r != null && !HotelData.get().getRooms().contains(r)) {
                Components.setError(eRoom, I18n.t("form.room.gone"));
                ok = false;
            }
            if (r != null && r.isOccupied() && LocalDate.now().equals(checkIn.getValue())) {
                Components.setError(eIn, I18n.f("form.occupied.today.free", r.getNumber(),
                        Components.date(HotelData.get().freeFrom(r))));
                ok = false;
            }
            if (r != null && checkIn.getValue() != null && !checkIn.getValue().isBefore(LocalDate.now())
                    && HotelData.get().isBookedNight(r, checkIn.getValue()) && ok) {
                Components.setError(eIn, I18n.f("form.in.booked", r.getNumber(),
                        Components.date(checkIn.getValue())));
                ok = false;
            }
            if (ok) {
                String conflict = conflictMessage(r, checkIn.getValue(), checkOut.getValue());
                if (conflict != null) {
                    Components.setError(eOut, conflict);
                    ok = false;
                }
            }
            Components.setError(formError, ok ? null : I18n.t("form.fix"));
            if (!ok) return;

            Reservation res;
            try {
                res = HotelData.get().addReservation(
                        firstName.getText().trim(), lastName.getText().trim(),
                        phone.getText().trim(), email.getText().trim(), r,
                        checkIn.getValue(), checkOut.getValue(), guests.getValue(),
                        service.getValue() == null ? "None" : service.getValue(), requests.getText().trim(),
                        status.getValue());
            } catch (RuntimeException ex) {
                Components.showError(I18n.f("form.save.failed", ex.getMessage()));
                return;
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(I18n.t("done.window"));
            alert.setHeaderText(I18n.t(res.getStatus().equals("Pending") ? "done.title.pending" : "done.title"));
            alert.setContentText(I18n.f("done.body", res.getId(), r.getNumber(),
                    Components.date(res.getCheckIn()), Components.date(res.getCheckOut()),
                    res.getNights(), Components.money(res.getTotal())));
            alert.showAndWait();
            Navigator.show(backTo);
        });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttons = new HBox(12, spacer, cancel, confirm);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Label formTitle = new Label(I18n.t("form.title"));
        formTitle.getStyleClass().add("page-title");

        VBox formCard = new VBox(16, formTitle, selected, afterHint, formError, form, buttons);
        formCard.getStyleClass().add("card");
        formCard.setPadding(new Insets(24));
        HBox.setHgrow(formCard, Priority.ALWAYS);

        HBox body = new HBox(24, formCard, summary);
        body.setAlignment(Pos.TOP_LEFT);
        VBox content = new VBox(14, back, body);
        content.setPadding(new Insets(16, 40, 24, 40));
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll");
        root.setCenter(scroll);
        return root;
    }

    private static String conflictMessage(Room r, LocalDate in, LocalDate out) {
        Reservation c = HotelData.get().findConflict(r, in, out);
        if (c == null) return null;
        LocalDate free = HotelData.get().nextFreeDate(r, in);
        return I18n.f("form.conflict", r.getNumber(), Components.date(c.getCheckIn()),
                Components.date(c.getCheckOut()), c.getId(), Components.date(free));
    }

    private static HBox row(String label, Label value) {
        Label l = new Label(label);
        l.getStyleClass().add("muted");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return new HBox(8, l, spacer, value);
    }
}
