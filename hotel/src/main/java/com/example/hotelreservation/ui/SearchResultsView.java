package com.example.hotelreservation.ui;

import com.example.hotelreservation.data.HotelData;
import com.example.hotelreservation.model.Reservation;
import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.util.I18n;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class SearchResultsView {

    private static DateTimeFormatter shortFmt() {
        return DateTimeFormatter.ofPattern("dd MMM", I18n.isGreek() ? Locale.forLanguageTag("el") : Locale.ENGLISH);
    }

    private static DateTimeFormatter longFmt() {
        return DateTimeFormatter.ofPattern("dd MMM yyyy", I18n.isGreek() ? Locale.forLanguageTag("el") : Locale.ENGLISH);
    }

    private static final DateTimeFormatter INPUT =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static String modeOf(String q) {
        if (q.matches("(?i)r-?\\d+")) return "Id";
        if (q.matches(".*\\d.*[/.\\-].*\\d.*")) return "Dates";
        if (q.matches("\\d+")) return "Room";
        return "Client";
    }

    private static LocalDate parseDate(String q) {
        return LocalDate.parse(q.replace('.', '/').replace('-', '/'), INPUT);
    }

    private static List<Room> matchingRooms(String q) {
        List<Room> exact = new ArrayList<>();
        List<Room> partial = new ArrayList<>();
        for (Room room : HotelData.get().getRooms()) {
            if (room.getNumber().equals(q)) exact.add(room);
            else if (room.getNumber().contains(q)) partial.add(room);
        }
        return exact.isEmpty() ? partial : exact;
    }

    public static String problem(String q) {
        if (q == null || q.isBlank()) return I18n.t("search.empty");
        q = q.trim();
        switch (modeOf(q)) {
            case "Dates":
                try { parseDate(q); } catch (DateTimeParseException ex) { return I18n.t("search.baddate"); }
                return null;
            case "Room":
                if (q.length() > 4) return I18n.t("search.badroom");
                if (matchingRooms(q).isEmpty()) return I18n.f("search.noroom", q);
                return null;
            case "Id":
                return null;
            default:
                if (q.matches(".*\\d.*")) return I18n.t("search.badquery");
                if (q.length() < 2) return I18n.t("search.short");
                return null;
        }
    }

    public static Parent create(String mode, String query) {
        return create(query);
    }

    public static Parent create(String rawQuery) {
        String query = rawQuery == null ? "" : rawQuery.trim();
        String mode = modeOf(query);
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(Components.header(false, true, query, mode));

        List<Reservation> results = new ArrayList<>();
        List<Room> rooms = "Room".equals(mode) ? matchingRooms(query) : new ArrayList<>();
        String problem = problem(query);
        if (problem == null) {
            String q = query.toLowerCase(Locale.ROOT);
            LocalDate date = "Dates".equals(mode) ? parseDate(query) : null;
            String id = "Id".equals(mode) ? q.replace("r-", "").replace("r", "") : null;
            for (Reservation r : HotelData.get().getReservations()) {
                boolean match;
                switch (mode) {
                    case "Dates": match = r.coversDate(date); break;
                    case "Room": match = rooms.contains(r.getRoom()); break;
                    case "Id": match = r.getId().toLowerCase(Locale.ROOT).replace("r-", "").equals(id); break;
                    default: match = r.getFullName().toLowerCase(Locale.ROOT).contains(q); break;
                }
                if (match) results.add(r);
            }
        }

        Label title = new Label(I18n.t("search.title"));
        title.getStyleClass().add("page-title");
        String summaryText = problem != null ? problem
                : I18n.f("search.summary", I18n.t("mode." + mode), "\"" + query + "\"", results.size());
        Label summary = new Label(summaryText);
        summary.getStyleClass().add(problem != null ? "field-error" : "muted-small");

        FlowPane roomCards = new FlowPane(16, 16);
        for (Room room : rooms) roomCards.getChildren().add(roomCard(room, query));
        roomCards.setVisible(!rooms.isEmpty());
        roomCards.setManaged(!rooms.isEmpty());

        TableView<Reservation> table = new TableView<>(FXCollections.observableArrayList(results));
        table.getStyleClass().add("results-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setMinHeight(220);
        String noneText = I18n.t("search.none");
        if ("Room".equals(mode) && !rooms.isEmpty()) {
            List<String> numbers = new ArrayList<>();
            for (Room room : rooms) numbers.add(room.getNumber());
            noneText = I18n.f("search.room.none", String.join(", ", numbers));
        }
        table.setPlaceholder(new Label(noneText));
        addColumn(table, I18n.t("col.id"), 80, Reservation::getId);
        addColumn(table, I18n.t("col.client"), 180, Reservation::getShortName);
        addColumn(table, I18n.t("col.room"), 100, r -> r.getRoom().getNumber());
        addColumn(table, I18n.t("col.in"), 120, r -> r.getCheckIn().format(shortFmt()));
        addColumn(table, I18n.t("col.out"), 120, r -> r.getCheckOut().format(shortFmt()));
        TableColumn<Reservation, String> statusCol = new TableColumn<>(I18n.t("col.status"));
        statusCol.setPrefWidth(160);
        statusCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatus()));
        statusCol.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                setGraphic(empty || item == null ? null : Components.statusPill(item));
            }
        });
        table.getColumns().add(statusCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        Label detailsTitle = new Label(I18n.t("det.title"));
        detailsTitle.getStyleClass().add("card-title");
        String[] keys = {"det.name", "det.phone", "det.email", "det.booking", "det.room", "det.in", "det.out",
                "det.guests", "det.services", "det.status", "det.total"};
        Label[] values = new Label[keys.length];
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(9);
        for (int i = 0; i < keys.length; i++) {
            Label k = new Label(I18n.t(keys[i]));
            k.getStyleClass().add("muted");
            values[i] = new Label("–");
            values[i].setWrapText(true);
            grid.add(k, 0, i);
            grid.add(values[i], 1, i);
        }
        Button cancelRes = new Button(I18n.t("det.cancel"));
        cancelRes.getStyleClass().add("btn-danger");
        cancelRes.setMaxWidth(Double.MAX_VALUE);
        cancelRes.setDisable(true);
        Button confirmRes = Components.confirmButton();

        Runnable refresh = () -> {
            Reservation r = table.getSelectionModel().getSelectedItem();
            Components.showConfirm(confirmRes, r);
            if (r == null) {
                for (Label v : values) v.setText("–");
                cancelRes.setDisable(true);
                return;
            }
            values[0].setText(r.getFullName());
            values[1].setText(r.getPhone());
            values[2].setText(r.getEmail());
            values[3].setText(r.getId());
            values[4].setText(r.getRoom().getNumber() + " – " + I18n.t("type." + r.getRoom().getType()));
            values[5].setText(r.getCheckIn().format(longFmt()));
            values[6].setText(r.getCheckOut().format(longFmt()));
            values[7].setText(String.valueOf(r.getGuests()));
            values[8].setText(I18n.t("service." + r.getService()));
            values[9].setText(I18n.t("status." + r.getStatus()));
            values[10].setText(Components.money(r.getTotal()));
            cancelRes.setDisable(r.isCancelled());
        };
        table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> refresh.run());

        cancelRes.setOnAction(e -> {
            Reservation r = table.getSelectionModel().getSelectedItem();
            if (r == null) return;
            ButtonType yes = new ButtonType(I18n.t("yes"), ButtonType.YES.getButtonData());
            ButtonType no = new ButtonType(I18n.t("no"), ButtonType.NO.getButtonData());
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    I18n.f("det.cancel.q", r.getId(), r.getFullName()), yes, no);
            confirm.setTitle(I18n.t("confirm"));
            confirm.setHeaderText(I18n.t("det.cancel"));
            confirm.showAndWait().ifPresent(bt -> {
                if (bt == yes) {
                    r.setStatus("Cancelled");
                    table.refresh();
                    refresh.run();
                    Alert done = new Alert(Alert.AlertType.INFORMATION, I18n.f("det.cancel.done", r.getId()));
                    done.setTitle(I18n.t("info"));
                    done.setHeaderText(I18n.t("det.done"));
                    done.showAndWait();
                }
            });
        });

        confirmRes.setOnAction(e -> Components.confirmPending(table.getSelectionModel().getSelectedItem(), () -> {
            table.refresh();
            refresh.run();
        }));

        VBox details = new VBox(16, detailsTitle, grid, confirmRes, cancelRes);
        details.getStyleClass().add("card");
        details.setPadding(new Insets(20));
        details.setPrefWidth(410);
        details.setMinWidth(340);
        details.setMaxHeight(VBox.USE_PREF_SIZE);

        Button back = new Button(I18n.t("search.back"));
        back.getStyleClass().add("btn-secondary");
        back.setOnAction(e -> Navigator.show(DashboardView::create));
        Region titleSpacer = new Region();
        HBox.setHgrow(titleSpacer, Priority.ALWAYS);
        HBox titleRow = new HBox(16, title, titleSpacer, back);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        VBox left = new VBox(8, titleRow, summary, roomCards, table);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox body = new HBox(24, left, details);
        body.setPadding(new Insets(16, 40, 24, 40));
        root.setCenter(Components.scroll(body, 1000, 620));

        if (!results.isEmpty()) table.getSelectionModel().selectFirst();
        return root;
    }

    private static VBox roomCard(Room room, String query) {
        Label name = new Label(I18n.f("dash.room", room.getNumber()) + " · " + I18n.t("type." + room.getType()));
        name.getStyleClass().add("room-name");
        Label badge = new Label(I18n.t(room.isOccupied() ? "dash.occupied" : "dash.available"));
        badge.getStyleClass().add(room.isOccupied() ? "badge-occupied" : "badge-available");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox top = new HBox(10, name, sp, badge);
        top.setAlignment(Pos.CENTER_LEFT);

        int active = 0;
        for (Reservation r : HotelData.get().getReservations()) {
            if (r.getRoom() == room && !r.isCancelled()) active++;
        }
        Label price = new Label(I18n.f("dash.night", Components.money(room.getPricePerNight()))
                + "  ·  " + I18n.f("search.room.cap", room.getCapacity()));
        price.getStyleClass().add("room-price");
        List<String> fac = new ArrayList<>();
        for (String f : room.getFacilities()) fac.add(I18n.t("fac." + f));
        Label facilities = new Label(fac.isEmpty() ? "–" : String.join(" · ", fac));
        facilities.getStyleClass().add("muted-small");
        facilities.setWrapText(true);
        Label bookings = new Label(I18n.f("search.room.bookings", active));
        bookings.getStyleClass().add("muted-small");

        Button book = DashboardView.reserveButton(room, () -> SearchResultsView.create(query), "form.back.search");
        book.setMaxWidth(Region.USE_COMPUTED_SIZE);

        VBox card = new VBox(6, top, price, facilities, bookings, DashboardView.stayInfo(room), book);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(14, 16, 14, 16));
        card.setPrefWidth(340);
        return card;
    }

    private static void addColumn(TableView<Reservation> table, String name, double width,
                                  Function<Reservation, String> getter) {
        TableColumn<Reservation, String> col = new TableColumn<>(name);
        col.setPrefWidth(width);
        col.setCellValueFactory(cd -> new SimpleStringProperty(getter.apply(cd.getValue())));
        table.getColumns().add(col);
    }
}
