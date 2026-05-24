package com.restaurant.controller;

import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.util.MenuData;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Primary controller — wires FXML nodes to business logic.
 */
public class MainController implements Initializable {

    // ── FXML nodes ─────────────────────────────────────────────────────────────

    @FXML private TextField       searchField;
    @FXML private Spinner<Integer> tableSpinner;

    @FXML private HBox            categoryBar;
    @FXML private FlowPane        menuGrid;
    @FXML private ScrollPane      menuScroll;

    @FXML private Button          cartToggleBtn;
    @FXML private Label           cartCountLabel;

    @FXML private TextField       customerNameField;

    @FXML private TableView<OrderItem>        orderTable;
    @FXML private TableColumn<OrderItem,String> colName;
    @FXML private TableColumn<OrderItem,String> colQty;
    @FXML private TableColumn<OrderItem,String> colPrice;
    @FXML private TableColumn<OrderItem,String> colActions;

    @FXML private TextArea        orderNotesField;

    @FXML private Label           subtotalLabel;
    @FXML private Label           taxLabel;
    @FXML private Label           totalLabel;
    @FXML private Label           tipLabel;

    @FXML private Label           statusLabel;
    @FXML private Label           orderIdLabel;
    @FXML private Label           timeLabel;

    // ── State ───────────────────────────────────────────────────────────────────

    private Order currentOrder;
    private String activeCategory = "All";

    // ── Initialise ──────────────────────────────────────────────────────────────

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        SpinnerValueFactory<Integer> svf =
            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 30, 1);
        tableSpinner.setValueFactory(svf);

        currentOrder = new Order(tableSpinner.getValue(), "");

        buildCategoryBar();
        buildTableColumns();
        displayMenu(MenuData.getAllItems());
        bindOrder();
        startClock();

        // Live search
        searchField.textProperty().addListener((obs, o, query) -> {
            if (query == null || query.isBlank()) {
                handleCategorySelect(activeCategory);
            } else {
                displayMenu(MenuData.search(query));
                activeCategory = "";
                updateCategoryHighlight("");
            }
        });

        // Table number sync
        tableSpinner.valueProperty().addListener((obs, o, n) ->
            currentOrder.setTableNumber(n));

        updateTotals();
        orderIdLabel.setText("Order #" + currentOrder.getOrderId());

        // Placeholder for empty table
        orderTable.setPlaceholder(new Label("Your order is empty — browse the menu!"));
        orderTable.getPlaceholder().setStyle(
            "-fx-text-fill: #7a6040; -fx-font-style: italic; -fx-font-family: 'Georgia', serif;");
    }

    // ── Category bar ────────────────────────────────────────────────────────────

    private void buildCategoryBar() {
        categoryBar.getChildren().clear();

        Button allBtn = createCategoryButton("All", true);
        categoryBar.getChildren().add(allBtn);

        for (String cat : MenuData.getCategories()) {
            Button btn = createCategoryButton(cat, false);
            categoryBar.getChildren().add(btn);
        }

        Button popularBtn = createCategoryButton("⭐ Popular", false);
        categoryBar.getChildren().add(popularBtn);
    }

    private Button createCategoryButton(String label, boolean active) {
        Button btn = new Button(label);
        btn.getStyleClass().add("category-btn");
        if (active) btn.getStyleClass().add("category-btn-active");
        btn.setOnAction(e -> handleCategorySelect(label));
        return btn;
    }

    private void handleCategorySelect(String category) {
        activeCategory = category;
        searchField.clear();
        updateCategoryHighlight(category);

        if ("All".equals(category)) {
            displayMenu(MenuData.getAllItems());
        } else if ("⭐ Popular".equals(category)) {
            displayMenu(MenuData.getPopularItems());
        } else {
            displayMenu(MenuData.getByCategory(category));
        }
    }

    private void updateCategoryHighlight(String category) {
        categoryBar.getChildren().forEach(node -> {
            if (node instanceof Button btn) {
                btn.getStyleClass().remove("category-btn-active");
                if (btn.getText().equals(category)) {
                    btn.getStyleClass().add("category-btn-active");
                }
            }
        });
    }

    // ── Menu grid ───────────────────────────────────────────────────────────────

    private void displayMenu(List<MenuItem> items) {
        menuGrid.getChildren().clear();

        if (items.isEmpty()) {
            Label empty = new Label("No items found.");
            empty.setStyle("-fx-text-fill: #7a6040; -fx-font-style:italic; -fx-font-size:14px;");
            menuGrid.getChildren().add(empty);
            return;
        }

        for (MenuItem item : items) {
            menuGrid.getChildren().add(buildMenuCard(item));
        }
    }

    private VBox buildMenuCard(MenuItem item) {
        VBox card = new VBox(0);
        card.getStyleClass().add("menu-card");
        card.setPrefWidth(240);
        card.setMaxWidth(260);

        // Card body
        VBox body = new VBox(6);
        body.setPadding(new Insets(14, 14, 10, 14));

        // Emoji row
        HBox emojiRow = new HBox(8);
        emojiRow.setAlignment(Pos.CENTER_LEFT);
        Label emoji = new Label(item.getEmoji());
        emoji.getStyleClass().add("card-emoji");
        emojiRow.getChildren().add(emoji);
        if (item.isPopular()) {
            Label badge = new Label("POPULAR");
            badge.getStyleClass().add("card-popular-badge");
            emojiRow.getChildren().add(badge);
        }
        body.getChildren().add(emojiRow);

        // Name
        Label name = new Label(item.getName());
        name.getStyleClass().add("card-name");
        name.setWrapText(true);
        body.getChildren().add(name);

        // Description
        Label desc = new Label(item.getDescription());
        desc.getStyleClass().add("card-description");
        desc.setWrapText(true);
        desc.setMaxWidth(Double.MAX_VALUE);
        body.getChildren().add(desc);

        // Footer
        HBox footer = new HBox(0);
        footer.getStyleClass().add("card-footer");
        footer.setAlignment(Pos.CENTER_LEFT);

        Label price = new Label(item.getFormattedPrice());
        price.getStyleClass().add("card-price");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("+");
        addBtn.getStyleClass().add("add-btn");
        addBtn.setOnAction(e -> handleAddToOrder(item));

        footer.getChildren().addAll(price, spacer, addBtn);

        card.getChildren().addAll(body, footer);

        // Whole card also clickable
        card.setOnMouseClicked(e -> {
            if (e.getTarget() != addBtn) {
                handleAddToOrder(item);
            }
        });

        return card;
    }

    // ── Order management ─────────────────────────────────────────────────────────

    private void handleAddToOrder(MenuItem item) {
        currentOrder.addItem(item);
        updateTotals();
        updateCartBadge();
        setStatus("Added "" + item.getName() + "" to order.");
    }

    @FXML
    private void handleClearOrder() {
        if (currentOrder.isEmpty()) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Clear Order");
        alert.setHeaderText("Clear the entire order?");
        alert.setContentText("All items will be removed.");
        styleAlert(alert);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            currentOrder.clearItems();
            updateTotals();
            updateCartBadge();
            setStatus("Order cleared.");
        }
    }

    @FXML
    private void handlePlaceOrder() {
        if (currentOrder.isEmpty()) {
            showInfo("Empty Order", "Please add at least one item before placing your order.");
            return;
        }

        currentOrder.setCustomerName(customerNameField.getText().trim());
        currentOrder.setNotes(orderNotesField.getText().trim());
        currentOrder.setTableNumber(tableSpinner.getValue());
        currentOrder.setStatus(Order.Status.SUBMITTED);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Order Placed!");
        alert.setHeaderText("🎉  Order #" + currentOrder.getOrderId() + " submitted!");
        alert.setContentText(buildOrderSummaryText());
        styleAlert(alert);
        alert.showAndWait();

        setStatus("Order #" + currentOrder.getOrderId() + " submitted — thank you!");

        // Reset for next order
        currentOrder = new Order(tableSpinner.getValue(), "");
        customerNameField.clear();
        orderNotesField.clear();
        bindOrder();
        updateTotals();
        updateCartBadge();
        orderIdLabel.setText("Order #" + currentOrder.getOrderId());
    }

    @FXML
    private void handlePrintBill() {
        if (currentOrder.isEmpty()) {
            showInfo("Empty Order", "There is nothing to print yet.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Bill");
        alert.setHeaderText("La Tavola — Bill for Table " + currentOrder.getTableNumber());
        alert.setContentText(buildReceiptText());
        styleAlert(alert);
        alert.showAndWait();
    }

    @FXML
    private void handleCartToggle() {
        // Scroll the right panel into view (already visible in split-pane)
        setStatus("Order panel updated — " + currentOrder.getTotalItemCount() + " items.");
    }

    // ── Table columns ────────────────────────────────────────────────────────────

    private void buildTableColumns() {
        colName.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getName()));

        colQty.setCellFactory(col -> new TableCell<>() {
            private final Button minus = new Button("−");
            private final Label  qty   = new Label();
            private final Button plus  = new Button("+");
            private final HBox   box   = new HBox(6, minus, qty, plus);
            {
                minus.getStyleClass().add("qty-minus-btn");
                plus.getStyleClass().add("qty-plus-btn");
                box.setAlignment(Pos.CENTER);
                qty.setStyle("-fx-text-fill:#f5ead5; -fx-font-size:13px; -fx-min-width:20; -fx-alignment:center;");

                minus.setOnAction(e -> {
                    OrderItem item = getTableView().getItems().get(getIndex());
                    currentOrder.decrementItem(item);
                    updateTotals();
                    updateCartBadge();
                    getTableView().refresh();
                });
                plus.setOnAction(e -> {
                    OrderItem item = getTableView().getItems().get(getIndex());
                    item.setQuantity(item.getQuantity() + 1);
                    updateTotals();
                    updateCartBadge();
                    getTableView().refresh();
                });
            }
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                } else {
                    qty.setText(String.valueOf(
                        getTableView().getItems().get(getIndex()).getQuantity()));
                    setGraphic(box);
                }
            }
        });

        colPrice.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getFormattedSubtotal()));

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button del = new Button("✕");
            {
                del.getStyleClass().add("remove-row-btn");
                del.setOnAction(e -> {
                    OrderItem item = getTableView().getItems().get(getIndex());
                    currentOrder.removeItem(item);
                    updateTotals();
                    updateCartBadge();
                });
            }
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                setGraphic(empty ? null : del);
            }
        });
    }

    private void bindOrder() {
        orderTable.setItems(currentOrder.getItems());
    }

    // ── Totals / badge ────────────────────────────────────────────────────────────

    private void updateTotals() {
        subtotalLabel.setText(currentOrder.getFormattedSubtotal());
        taxLabel.setText(currentOrder.getFormattedTax());
        totalLabel.setText(currentOrder.getFormattedTotal());
        tipLabel.setText(currentOrder.getFormattedSuggestedTip());
    }

    private void updateCartBadge() {
        int count = currentOrder.getTotalItemCount();
        cartCountLabel.setText(String.valueOf(count));
        cartCountLabel.setVisible(count > 0);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────────

    private String buildOrderSummaryText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Table ").append(currentOrder.getTableNumber());
        if (!currentOrder.getCustomerName().isEmpty())
            sb.append(" — ").append(currentOrder.getCustomerName());
        sb.append("\n\n");
        for (OrderItem i : currentOrder.getItems())
            sb.append(i.getQuantity()).append(" × ").append(i.getName())
              .append("  ").append(i.getFormattedSubtotal()).append("\n");
        sb.append("\nTotal: ").append(currentOrder.getFormattedTotal());
        return sb.toString();
    }

    private String buildReceiptText() {
        StringBuilder sb = new StringBuilder();
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("       LA TAVOLA\n");
        sb.append("   Fine Italian Dining\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        sb.append("Order : #").append(currentOrder.getOrderId()).append("\n");
        sb.append("Table : ").append(currentOrder.getTableNumber()).append("\n");
        if (!currentOrder.getCustomerName().isEmpty())
            sb.append("Guest : ").append(currentOrder.getCustomerName()).append("\n");
        sb.append("Time  : ").append(currentOrder.getFormattedCreatedAt()).append("\n");
        sb.append("\n───────────────────────────\n");
        for (OrderItem i : currentOrder.getItems())
            sb.append(String.format("%-22s %6s%n",
                i.getQuantity() + " × " + i.getName(),
                i.getFormattedSubtotal()));
        sb.append("───────────────────────────\n");
        sb.append(String.format("%-22s %6s%n", "Subtotal", currentOrder.getFormattedSubtotal()));
        sb.append(String.format("%-22s %6s%n", "Tax (8%)", currentOrder.getFormattedTax()));
        sb.append(String.format("%-22s %6s%n", "TOTAL", currentOrder.getFormattedTotal()));
        sb.append("\n");
        sb.append(String.format("Suggested tip (15%%): %s%n", currentOrder.getFormattedSuggestedTip()));
        if (!currentOrder.getNotes().isEmpty())
            sb.append("\nNotes: ").append(currentOrder.getNotes()).append("\n");
        sb.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("   Thank you for dining\n");
        sb.append("        with us!\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        return sb.toString();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        styleAlert(alert);
        alert.showAndWait();
    }

    private void styleAlert(Alert alert) {
        alert.getDialogPane().setStyle(
            "-fx-background-color: #2d2010;" +
            "-fx-border-color: #4a3520;" +
            "-fx-font-family: 'Georgia', serif;");
        alert.getDialogPane().lookup(".content.label") != null &&
            alert.getDialogPane().getContent() instanceof Label lbl
            ? lbl.setStyle("-fx-text-fill: #f5ead5; -fx-font-family: 'Georgia', serif;")
            : false;
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void startClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, MMM d  •  hh:mm a");
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() {
                String text = LocalDateTime.now().format(fmt);
                Platform.runLater(() -> timeLabel.setText(text));
            }
        }, 0, 30_000);
    }
}
