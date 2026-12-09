package com.example.hotelreservation.ui;

import com.example.hotelreservation.data.HotelData;
import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.util.I18n;
import com.example.hotelreservation.util.Validator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class AdminView {

    private static final List<String> TYPES = List.of("Single", "Double", "Twin", "Family", "Suite", "Deluxe");
    private static final List<String> FACILITIES = List.of("Wi-Fi", "AC", "Room service", "Sea view", "Parking", "Breakfast");

    private static Room editing;

    public static Parent create() {
        editing = null;
        HotelData data = HotelData.get();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(Components.header(true, false, "", "Client"));

        Label title = new Label(I18n.t("admin.title"));
        title.getStyleClass().add("page-title");
        Label roomsLabel = new Label(I18n.t("admin.rooms"));
        roomsLabel.getStyleClass().add("card-title");
        Button newRoom = new Button(I18n.t("admin.new"));
        newRoom.getStyleClass().add("btn-primary");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox tableHead = new HBox(roomsLabel, sp, newRoom);
        tableHead.setAlignment(Pos.CENTER_LEFT);

        ObservableList<Room> items = FXCollections.observableArrayList(data.getRooms());
        TableView<Room> table = new TableView<>(items);
        table.getStyleClass().add("results-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        col(table, I18n.t("admin.col.number"), 80, Room::getNumber);
        col(table, I18n.t("admin.col.type"), 110, r -> I18n.t("type." + r.getType()));
        col(table, I18n.t("admin.col.price"), 110, r -> Components.money(r.getPricePerNight()));
        col(table, I18n.t("admin.col.cap"), 70, r -> String.valueOf(r.getCapacity()));
        col(table, I18n.t("admin.col.fac"), 220, r -> {
            List<String> n = new ArrayList<>();
            for (String f : r.getFacilities()) n.add(I18n.t("fac." + f));
            return String.join(", ", n);
        });
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox left = new VBox(10, title, tableHead, table);
        HBox.setHgrow(left, Priority.ALWAYS);

        Label editorTitle = new Label(I18n.t("admin.add"));
        editorTitle.getStyleClass().add("card-title");
        TextField number = new TextField();
        number.setPromptText("e.g. 301");
        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList(TYPES));
        type.setConverter(new StringConverter<>() {
            @Override public String toString(String v) { return v == null ? "" : I18n.t("type." + v); }
            @Override public String fromString(String s) { return s; }
        });
        type.setValue("Double");
        TextField price = new TextField();
        price.setPromptText("85");
        TextField capacity = new TextField();
        capacity.setPromptText("2");
        Label eNumber = Components.errorLabel();
        Label ePrice = Components.errorLabel();
        Label eCap = Components.errorLabel();

        FlowPane facBox = new FlowPane(12, 8);
        Map<String, CheckBox> checks = new LinkedHashMap<>();
        for (String f : FACILITIES) {
            CheckBox cb = new CheckBox(I18n.t("fac." + f));
            checks.put(f, cb);
            facBox.getChildren().add(cb);
        }
        Label facLabel = new Label(I18n.t("admin.facilities"));
        facLabel.getStyleClass().add("field-label");

        Button save = new Button(I18n.t("admin.save"));
        save.getStyleClass().add("btn-primary");
        Button delete = new Button(I18n.t("admin.delete"));
        delete.getStyleClass().add("btn-danger");
        delete.setDisable(true);
        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);
        HBox editorButtons = new HBox(10, delete, sp2, save);
        editorButtons.setAlignment(Pos.CENTER_RIGHT);

        HBox row1 = new HBox(12,
                Components.field(I18n.t("admin.number"), number, eNumber),
                Components.field(I18n.t("admin.type"), type, new Label()));
        HBox row2 = new HBox(12,
                Components.field(I18n.t("admin.price"), price, ePrice),
                Components.field(I18n.t("admin.cap"), capacity, eCap));
        for (HBox r : new HBox[]{row1, row2}) {
            for (javafx.scene.Node n : r.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        }

        VBox editor = new VBox(12, editorTitle, row1, row2, new VBox(6, facLabel, facBox), editorButtons);
        editor.getStyleClass().add("card");
        editor.setPadding(new Insets(20));

        Runnable loadForm = () -> {
            Components.setError(eNumber, null);
            Components.setError(ePrice, null);
            Components.setError(eCap, null);
            if (editing == null) {
                editorTitle.setText(I18n.t("admin.add"));
                number.clear(); number.setDisable(false);
                type.setValue("Double");
                price.clear(); capacity.clear();
                for (CheckBox cb : checks.values()) cb.setSelected(false);
                delete.setDisable(true);
            } else {
                editorTitle.setText(I18n.t("admin.edit") + " " + editing.getNumber());
                number.setText(editing.getNumber()); number.setDisable(true);
                type.setValue(editing.getType());
                price.setText(String.valueOf((int) editing.getPricePerNight() == editing.getPricePerNight()
                        ? String.valueOf((int) editing.getPricePerNight()) : String.valueOf(editing.getPricePerNight())));
                capacity.setText(String.valueOf(editing.getCapacity()));
                for (Map.Entry<String, CheckBox> en : checks.entrySet())
                    en.getValue().setSelected(editing.getFacilities().contains(en.getKey()));
                delete.setDisable(false);
            }
        };
        table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> {
            editing = b;
            loadForm.run();
        });
        newRoom.setOnAction(e -> {
            table.getSelectionModel().clearSelection();
            editing = null;
            loadForm.run();
        });

        save.setOnAction(e -> {
            boolean ok = true;
            String num = number.getText().trim();
            if (editing == null) {
                if (!Validator.roomNumber(num)) {
                    Components.setError(eNumber, I18n.t("admin.err.number")); ok = false;
                } else if (data.findRoom(num) != null) {
                    Components.setError(eNumber, I18n.f("admin.err.dup", num)); ok = false;
                } else Components.setError(eNumber, null);
            }
            Double p = Validator.positivePrice(price.getText(), false);
            ok &= Components.check(ePrice, p == null ? I18n.t("admin.err.price") : null);
            Integer cap = Validator.capacity(capacity.getText());
            ok &= Components.check(eCap, cap == null ? I18n.t("admin.err.cap") : null);
            if (!ok) return;

            List<String> chosen = new ArrayList<>();
            for (Map.Entry<String, CheckBox> en : checks.entrySet())
                if (en.getValue().isSelected()) chosen.add(en.getKey());

            String msg;
            if (editing == null) {
                Room r = new Room(num, type.getValue(), p, cap, false);
                r.setFacilities(chosen);
                data.addRoom(r);
                msg = I18n.f("admin.added", num);
            } else {
                editing.setType(type.getValue());
                editing.setPricePerNight(p);
                editing.setCapacity(cap);
                editing.setFacilities(chosen);
                msg = I18n.f("admin.saved", editing.getNumber());
            }
            info(msg);
            Navigator.show(AdminView::create);
        });

        delete.setOnAction(e -> {
            if (editing == null) return;
            Room r = editing;
            if (data.hasActiveReservations(r)) {
                Alert a = new Alert(Alert.AlertType.WARNING, I18n.f("admin.delete.blocked", r.getNumber()));
                a.setTitle(I18n.t("info"));
                a.setHeaderText(I18n.t("admin.delete"));
                a.showAndWait();
                return;
            }
            ButtonType yes = new ButtonType(I18n.t("yes"), ButtonType.YES.getButtonData());
            ButtonType no = new ButtonType(I18n.t("no"), ButtonType.NO.getButtonData());
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, I18n.f("admin.delete.q", r.getNumber()), yes, no);
            confirm.setTitle(I18n.t("confirm"));
            confirm.setHeaderText(I18n.t("admin.delete"));
            confirm.showAndWait().ifPresent(bt -> {
                if (bt == yes) {
                    data.removeRoom(r);
                    info(I18n.f("admin.deleted", r.getNumber()));
                    Navigator.show(AdminView::create);
                }
            });
        });

        Label svcTitle = new Label(I18n.t("admin.services"));
        svcTitle.getStyleClass().add("card-title");
        VBox svcList = new VBox(6);
        TextField svcName = new TextField();
        svcName.setPromptText(I18n.t("admin.svc.name"));
        TextField svcPrice = new TextField();
        svcPrice.setPromptText("10");
        svcPrice.setPrefWidth(90);
        Label eSvc = Components.errorLabel();
        Button svcSave = new Button(I18n.t("admin.svc.add"));
        svcSave.getStyleClass().add("btn-secondary");

        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            svcList.getChildren().clear();
            for (Map.Entry<String, Double> en : HotelData.SERVICES.entrySet()) {
                if (en.getKey().equals("None")) continue;
                Label n = new Label(serviceName(en.getKey()));
                Label pr = new Label(Components.money(en.getValue()));
                pr.getStyleClass().add("room-price");
                Region s = new Region();
                HBox.setHgrow(s, Priority.ALWAYS);
                Button rm = new Button("✕");
                rm.getStyleClass().add("btn-danger");
                rm.setTooltip(new javafx.scene.control.Tooltip(I18n.t("admin.svc.remove")));
                rm.setOnAction(ev -> {
                    HotelData.SERVICES.remove(en.getKey());
                    info(I18n.f("admin.svc.removed", serviceName(en.getKey())));
                    rebuild[0].run();
                });
                n.setOnMouseClicked(ev -> { svcName.setText(en.getKey()); svcPrice.setText(String.valueOf(en.getValue().intValue())); });
                HBox r = new HBox(10, n, s, pr, rm);
                r.setAlignment(Pos.CENTER_LEFT);
                r.getStyleClass().add("svc-row");
                svcList.getChildren().add(r);
            }
        };
        rebuild[0].run();
        svcSave.setOnAction(e -> {
            String n = svcName.getText().trim();
            Double p = Validator.positivePrice(svcPrice.getText(), true);
            String err = null;
            if (n.length() < 2 || n.length() > 30) err = I18n.t("admin.svc.err.name");
            else if (p == null) err = I18n.t("admin.svc.err.price");
            if (!Components.check(eSvc, err)) return;
            HotelData.SERVICES.put(n, p);
            info(I18n.f("admin.svc.saved", serviceName(n)));
            svcName.clear(); svcPrice.clear();
            rebuild[0].run();
        });
        HBox svcForm = new HBox(8, svcName, svcPrice, svcSave);
        HBox.setHgrow(svcName, Priority.ALWAYS);
        VBox services = new VBox(12, svcTitle, svcList, svcForm, eSvc);
        services.getStyleClass().add("card");
        services.setPadding(new Insets(20));

        VBox right = new VBox(16, editor, services);
        right.setPrefWidth(430);
        right.setMinWidth(380);

        HBox body = new HBox(24, left, right);
        body.setPadding(new Insets(16, 40, 24, 40));
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("scroll");
        root.setCenter(scroll);
        table.setMinHeight(420);
        return root;
    }

    private static String serviceName(String key) {
        String t = I18n.t("service." + key);
        return t.equals("service." + key) ? key : t;
    }

    private static void info(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg);
        a.setTitle(I18n.t("info"));
        a.setHeaderText(I18n.t("det.done"));
        a.showAndWait();
    }

    private static void col(TableView<Room> table, String name, double w, Function<Room, String> g) {
        TableColumn<Room, String> c = new TableColumn<>(name);
        c.setPrefWidth(w);
        c.setCellValueFactory(cd -> new SimpleStringProperty(g.apply(cd.getValue())));
        table.getColumns().add(c);
    }
}
