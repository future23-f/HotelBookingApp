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
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class ReservationsView {

    private static final String[] FILTERS = {"All", "Confirmed", "Pending", "Cancelled"};
    private static String filter = "All";

    public static Parent create() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(Components.header(false, true, "", "Client"));

        List<Reservation> all = new ArrayList<>(HotelData.get().getReservations());
        all.sort(Comparator.comparing(Reservation::getCheckIn).thenComparing(Reservation::getId));

        Label title = new Label(I18n.t("res.title"));
        title.getStyleClass().add("page-title");
        Label summary = new Label(I18n.f("res.summary", all.size(),
                count(all, "Confirmed"), count(all, "Pending"), count(all, "Cancelled")));
        summary.getStyleClass().add("muted-small");
        VBox titleBox = new VBox(2, title, summary);

        Button back = new Button(I18n.t("search.back"));
        back.getStyleClass().add("btn-secondary");
        back.setOnAction(e -> Navigator.show(DashboardView::create));
        Button make = new Button(I18n.t("res.make"));
        make.getStyleClass().add("btn-primary");
        make.setOnAction(e -> Navigator.show(
                () -> ReservationFormView.create(null, null, ReservationsView::create)));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox titleRow = new HBox(12, titleBox, spacer, back, make);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        HBox filters = new HBox(2);
        filters.getStyleClass().add("lang-box");
        filters.setMaxWidth(HBox.USE_PREF_SIZE);
        for (String f : FILTERS) {
            int n = "All".equals(f) ? all.size() : count(all, f);
            String label = I18n.t("All".equals(f) ? "res.filter.All" : "status." + f) + " (" + n + ")";
            Button b = new Button(label);
            b.getStyleClass().add("lang-btn");
            if (f.equals(filter)) b.getStyleClass().add("lang-active");
            b.setOnAction(e -> { filter = f; Navigator.reload(); });
            filters.getChildren().add(b);
        }

        List<Reservation> shown = new ArrayList<>();
        for (Reservation r : all) {
            if ("All".equals(filter) || filter.equals(r.getStatus())) shown.add(r);
        }

        TableView<Reservation> table = new TableView<>(FXCollections.observableArrayList(shown));
        table.getStyleClass().add("results-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label(all.isEmpty() ? I18n.t("res.none")
                : I18n.f("res.none.filter", I18n.t("status." + filter))));
        addColumn(table, I18n.t("col.id"), 70, Reservation::getId);
        addColumn(table, I18n.t("col.client"), 150, Reservation::getFullName);
        addColumn(table, I18n.t("col.phone"), 130, Reservation::getPhone);
        addColumn(table, I18n.t("col.email"), 190, Reservation::getEmail);
        addColumn(table, I18n.t("col.room"), 110,
                r -> r.getRoom().getNumber() + " · " + I18n.t("type." + r.getRoom().getType()));
        addColumn(table, I18n.t("col.in"), 105, r -> Components.date(r.getCheckIn()));
        addColumn(table, I18n.t("col.out"), 105, r -> Components.date(r.getCheckOut()));
        addColumn(table, I18n.t("col.nights"), 60, r -> String.valueOf(r.getNights()));
        addColumn(table, I18n.t("col.guests"), 60, r -> String.valueOf(r.getGuests()));
        addColumn(table, I18n.t("col.service"), 120, r -> I18n.t("service." + r.getService()));
        addColumn(table, I18n.t("col.total"), 70, r -> Components.money(r.getTotal()));
        TableColumn<Reservation, String> statusCol = new TableColumn<>(I18n.t("col.status"));
        statusCol.setPrefWidth(110);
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
        Label hint = new Label(I18n.t("res.select"));
        hint.getStyleClass().add("muted-small");

        String[] keys = {"det.booking", "det.name", "det.phone", "det.email", "det.room", "det.in",
                "det.out", "det.nights", "det.guests", "det.services", "det.total", "det.requests"};
        Label[] values = new Label[keys.length];
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(8);
        for (int c = 0; c < 3; c++) {
            ColumnConstraints k = new ColumnConstraints();
            k.setMinWidth(100);
            ColumnConstraints v = new ColumnConstraints();
            v.setHgrow(Priority.ALWAYS);
            v.setPercentWidth(24);
            grid.getColumnConstraints().addAll(k, v);
        }
        for (int i = 0; i < keys.length; i++) {
            Label k = new Label(I18n.t(keys[i]));
            k.getStyleClass().add("muted");
            values[i] = new Label("–");
            values[i].setWrapText(true);
            grid.add(k, (i / 4) * 2, i % 4);
            grid.add(values[i], (i / 4) * 2 + 1, i % 4);
        }

        Button confirmRes = Components.confirmButton();
        Button bookAfter = new Button(I18n.t("res.after"));
        bookAfter.getStyleClass().add("btn-primary");
        bookAfter.setMaxWidth(Double.MAX_VALUE);
        Button cancelRes = new Button(I18n.t("det.cancel"));
        cancelRes.getStyleClass().add("btn-danger");
        cancelRes.setMaxWidth(Double.MAX_VALUE);
        VBox actions = new VBox(10, confirmRes, bookAfter, cancelRes);
        actions.setMinWidth(280);
        actions.setAlignment(Pos.TOP_CENTER);

        Runnable refresh = () -> {
            Reservation r = table.getSelectionModel().getSelectedItem();
            boolean none = r == null;
            hint.setVisible(none);
            hint.setManaged(none);
            Components.showConfirm(confirmRes, r);
            if (none) {
                for (Label v : values) v.setText("–");
                bookAfter.setDisable(true);
                cancelRes.setDisable(true);
                bookAfter.setTooltip(null);
                cancelRes.setTooltip(null);
                return;
            }
            values[0].setText(r.getId() + "  ·  " + I18n.t("status." + r.getStatus()));
            values[1].setText(r.getFullName());
            values[2].setText(r.getPhone());
            values[3].setText(r.getEmail());
            values[4].setText(r.getRoom().getNumber() + " – " + I18n.t("type." + r.getRoom().getType()));
            values[5].setText(Components.date(r.getCheckIn()));
            values[6].setText(Components.date(r.getCheckOut()));
            values[7].setText(String.valueOf(r.getNights()));
            values[8].setText(String.valueOf(r.getGuests()));
            values[9].setText(I18n.t("service." + r.getService()));
            values[10].setText(Components.money(r.getTotal()));
            values[11].setText(r.getRequests() == null || r.getRequests().isBlank() ? "–" : r.getRequests());

            bookAfter.setDisable(r.isCancelled());
            bookAfter.setTooltip(r.isCancelled() ? new Tooltip(I18n.f("res.err.cancelled", r.getId())) : null);
            boolean ended = r.getCheckOut().isBefore(LocalDate.now());
            cancelRes.setDisable(r.isCancelled() || ended);
            cancelRes.setTooltip(r.isCancelled() ? new Tooltip(I18n.f("res.err.already", r.getId()))
                    : ended ? new Tooltip(I18n.f("res.err.past", r.getId())) : null);
        };
        table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> refresh.run());

        confirmRes.setOnAction(e -> Components.confirmPending(
                table.getSelectionModel().getSelectedItem(), Navigator::reload));

        bookAfter.setOnAction(e -> {
            Reservation r = table.getSelectionModel().getSelectedItem();
            if (r == null) return;
            if (r.isCancelled()) {
                Components.showError(I18n.f("res.err.cancelled", r.getId()));
                return;
            }
            Room room = r.getRoom();
            if (!HotelData.get().getRooms().contains(room)) {
                Components.showError(I18n.f("res.err.roomgone", room.getNumber()));
                return;
            }
            Navigator.show(() -> ReservationFormView.create(room, r.getCheckOut(), ReservationsView::create));
        });

        cancelRes.setOnAction(e -> {
            Reservation r = table.getSelectionModel().getSelectedItem();
            if (r == null) return;
            if (r.isCancelled()) {
                Components.showError(I18n.f("res.err.already", r.getId()));
                return;
            }
            if (r.getCheckOut().isBefore(LocalDate.now())) {
                Components.showError(I18n.f("res.err.past", r.getId()));
                return;
            }
            ButtonType yes = new ButtonType(I18n.t("yes"), ButtonType.YES.getButtonData());
            ButtonType no = new ButtonType(I18n.t("no"), ButtonType.NO.getButtonData());
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    I18n.f("det.cancel.q", r.getId(), r.getFullName()), yes, no);
            confirm.setTitle(I18n.t("confirm"));
            confirm.setHeaderText(I18n.t("det.cancel"));
            confirm.showAndWait().ifPresent(bt -> {
                if (bt != yes) return;
                r.setStatus("Cancelled");
                Alert done = new Alert(Alert.AlertType.INFORMATION, I18n.f("det.cancel.done", r.getId()));
                done.setTitle(I18n.t("info"));
                done.setHeaderText(I18n.t("det.done"));
                done.showAndWait();
                Navigator.reload();
            });
        });

        VBox info = new VBox(10, detailsTitle, hint, grid);
        HBox.setHgrow(info, Priority.ALWAYS);
        HBox details = new HBox(24, info, actions);
        details.getStyleClass().add("card");
        details.setPadding(new Insets(18, 20, 18, 20));

        VBox content = new VBox(12, titleRow, filters, table, details);
        content.setPadding(new Insets(16, 40, 24, 40));
        table.setMinHeight(280);
        root.setCenter(Components.scroll(content, 1100, 720));

        if (!shown.isEmpty()) table.getSelectionModel().selectFirst();
        else refresh.run();
        return root;
    }

    private static int count(List<Reservation> list, String status) {
        int n = 0;
        for (Reservation r : list) if (status.equals(r.getStatus())) n++;
        return n;
    }

    private static void addColumn(TableView<Reservation> table, String name, double width,
                                  Function<Reservation, String> getter) {
        TableColumn<Reservation, String> col = new TableColumn<>(name);
        col.setPrefWidth(width);
        col.setCellValueFactory(cd -> new SimpleStringProperty(getter.apply(cd.getValue())));
        table.getColumns().add(col);
    }
}
