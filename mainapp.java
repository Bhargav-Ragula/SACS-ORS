package com.example.demo;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MainApp extends Application {
    private ArrayList<farm> farms;
    private ArrayList<dairy> dairies;
    private ArrayList<supplybatch> supplies;
    private ArrayList<delivery> deliveries;

    private ObservableList<farm> farmsObs;
    private ObservableList<dairy> dairiesObs;
    private ObservableList<delivery> deliveriesObs;
    private ObservableList<supplybatch> suppliesObs;

    private TextArea latestDeliveryArea;

    @Override
    public void start(Stage primaryStage) {
        // Load data (from datastore)
        farms = datastore.loadFarms();
        dairies = datastore.loadDairies();
        supplies = datastore.loadSupplies();
        deliveries = datastore.loadDeliveries();

        // Observable lists
        farmsObs = FXCollections.observableArrayList(farms);
        dairiesObs = FXCollections.observableArrayList(dairies);
        deliveriesObs = FXCollections.observableArrayList(deliveries);
        suppliesObs = FXCollections.observableArrayList(supplies);

        // Tabs
        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(
                createFarmsTab(),
                createDairiesTab(),
                createSuppliesTab(),
                createDeliveriesTab(),
                createStatisticsTab()
        );

        // Top box (latest delivery)
        VBox topBox = new VBox(8);
        topBox.setPadding(new Insets(8));
        Label topLabel = new Label("Latest Delivery (loaded on startup):");
        latestDeliveryArea = new TextArea();
        latestDeliveryArea.setEditable(false);
        latestDeliveryArea.setPrefRowCount(3);
        showLatestDelivery();
        topBox.getChildren().addAll(topLabel, latestDeliveryArea);

        // Root layout
        BorderPane root = new BorderPane();
        root.setTop(topBox);
        root.setCenter(tabs);
        root.setPadding(new Insets(8));

        // Scene
        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setTitle("SACS Operations Recording System (SACS-ORS)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ---------------------------
    // Placeholder tabs (can expand later)
    // ---------------------------
    private Tab createFarmsTab() {
        Tab tab = new Tab("Farms");
        tab.setContent(new Label("Farms tab content goes here"));
        tab.setClosable(false);
        return tab;
    }

    private Tab createDairiesTab() {
        Tab tab = new Tab("Dairies");
        tab.setContent(new Label("Dairies tab content goes here"));
        tab.setClosable(false);
        return tab;
    }

    private Tab createSuppliesTab() {
        Tab tab = new Tab("Supplies");
        tab.setContent(new Label("Supplies tab content goes here"));
        tab.setClosable(false);
        return tab;
    }

    // ---------------------------
    // Deliveries Tab with TableView and Save
    // ---------------------------
    private Tab createDeliveriesTab() {
        Tab tab = new Tab("Deliveries");
        tab.setClosable(false);

        TableView<delivery> table = new TableView<>();
        table.setPlaceholder(new Label("No deliveries"));

        // Columns (assumes delivery has these getters)
        TableColumn<delivery, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<delivery, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<delivery, String> dairyCol = new TableColumn<>("Dairy ID");
        dairyCol.setCellValueFactory(new PropertyValueFactory<>("dairyId"));

        TableColumn<delivery, Double> qtyCol = new TableColumn<>("Quantity (L)");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<delivery, String> tankerCol = new TableColumn<>("Tanker");
        tankerCol.setCellValueFactory(new PropertyValueFactory<>("tankerRegNumber"));

        table.getColumns().addAll(idCol, dateCol, dairyCol, qtyCol, tankerCol);

        // Bind observable list
        table.setItems(deliveriesObs);

        // Controls
        Button addBtn = new Button("Add test delivery");
        Button saveBtn = new Button("Save deliveries");

        HBox controls = new HBox(8, addBtn, saveBtn);
        controls.setPadding(new Insets(8));

        // Add creates a simple test delivery (you should replace with a proper dialog/form)
        addBtn.setOnAction(ev -> {
            // create a simple delivery — adapt constructor to your delivery class
            // We'll try to auto-generate an ID
            String newId = "D" + (deliveries.size() + 1);
            String dairyId = dairies.isEmpty() ? "UNKNOWN" : dairies.get(0).getId();
            LocalDate date = LocalDate.now();
            double qty = 100.0; // sample quantity
            String tanker = "TNK" + (deliveries.size() + 1);

            // You must adapt this to your delivery constructor
            delivery d = new delivery(newId, dairyId, date, qty, tanker);


            deliveries.add(d);
            deliveriesObs.add(d);
            showLatestDelivery();
        });

        // Save to file
        saveBtn.setOnAction(ev -> {
            datastore.saveDeliveries(deliveries);
            showAlert(Alert.AlertType.INFORMATION, "Saved", "Deliveries saved to file.");
        });

        VBox box = new VBox(8, table, controls);
        box.setPadding(new Insets(8));
        tab.setContent(box);
        return tab;
    }

    // ---------------------------
    // Statistics Tab: date picker + compute min/max/avg for supplies and deliveries
    // ---------------------------
    private Tab createStatisticsTab() {
        Tab tab = new Tab("Statistics");
        tab.setClosable(false);

        Label info = new Label("Select a date to compute min / max / avg for supplies and deliveries.");

        DatePicker dp = new DatePicker(LocalDate.now());

        Button computeSuppliesBtn = new Button("Compute Supplies Stats for Date");
        Button computeDeliveriesBtn = new Button("Compute Deliveries Stats for Date");

        TextArea out = new TextArea();
        out.setEditable(false);
        out.setPrefRowCount(10);

        computeSuppliesBtn.setOnAction(ev -> {
            LocalDate date = dp.getValue();
            String msg = computeStatsForSupplies(date);
            out.setText("Supplies stats for " + date + ":\n" + msg);
        });

        computeDeliveriesBtn.setOnAction(ev -> {
            LocalDate date = dp.getValue();
            String msg = computeStatsForDeliveries(date);
            out.setText("Deliveries stats for " + date + ":\n" + msg);
        });

        HBox buttons = new HBox(8, computeSuppliesBtn, computeDeliveriesBtn);
        VBox content = new VBox(8, info, dp, buttons, out);
        content.setPadding(new Insets(8));
        tab.setContent(content);
        return tab;
    }

    // ---------------------------
    // Helper: show latest delivery at top
    // ---------------------------
    private void showLatestDelivery() {
        if (deliveries == null || deliveries.isEmpty()) {
            latestDeliveryArea.setText("No deliveries recorded yet.");
            return;
        }
        // sort by date
        deliveries.sort(Comparator.comparing(delivery::getDate));
        delivery latest = deliveries.get(deliveries.size() - 1);
        String dairyName = dairies.stream()
                .filter(d -> d.getId().equals(latest.getDairyId()))
                .map(d -> d.getName())
                .findFirst()
                .orElse("Unknown dairy");

        latestDeliveryArea.setText(
                "ID: " + latest.getId()
                        + "\nDate: " + latest.getDate()
                        + "\nDairy: " + latest.getDairyId() + " (" + dairyName + ")"
                        + "\nQuantity: " + latest.getQuantity() + " L"
                        + "\nTanker: " + latest.getTankerRegNumber()
        );
    }

    // ---------------------------
    // Statistics calculation (min,max,avg) for supplies and deliveries
    // ---------------------------
    private String computeStatsForSupplies(LocalDate date) {
        if (supplies == null || supplies.isEmpty()) return "No supplies recorded.";
        // gather quantities for the selected day (assumes supplybatch.getDate() returns LocalDate)
        List<Double> qtys = supplies.stream()
                .filter(s -> s.getDate().equals(date))
                .map(s -> s.getQuantity())
                .collect(Collectors.toList());
        if (qtys.isEmpty()) return "No supplies on that date.";
        double min = qtys.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = qtys.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double avg = qtys.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        return String.format("Min: %.2f L\nMax: %.2f L\nAvg: %.2f L\nCount: %d", min, max, avg, qtys.size());
    }

    private String computeStatsForDeliveries(LocalDate date) {
        if (deliveries == null || deliveries.isEmpty()) return "No deliveries recorded.";
        List<Double> qtys = deliveries.stream()
                .filter(d -> d.getDate().equals(date))
                .map(d -> d.getQuantity())
                .collect(Collectors.toList());
        if (qtys.isEmpty()) return "No deliveries on that date.";
        double min = qtys.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = qtys.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double avg = qtys.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        return String.format("Min: %.2f L\nMax: %.2f L\nAvg: %.2f L\nCount: %d", min, max, avg, qtys.size());
    }

    // ---------------------------
    // Alerts / confirmations
    // ---------------------------
    void showAlert(Alert.AlertType t, String title, String msg) {
        Alert a = new Alert(t, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.setTitle(title);
        a.showAndWait();
    }

    private boolean confirmAction(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        a.setTitle(title);
        a.setHeaderText(null);
        Optional<ButtonType> res = a.showAndWait();
        return res.isPresent() && res.get() == ButtonType.YES;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
