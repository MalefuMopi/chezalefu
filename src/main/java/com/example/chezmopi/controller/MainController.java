package com.example.chezmopi.controller;

import com.example.chezmopi.model.MenuData;
import com.example.chezmopi.model.MenuItem;
import com.example.chezmopi.model.Order;
import com.example.chezmopi.utils.DatabaseManager;
import com.example.chezmopi.utils.FileLogger;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CONTROLLER — Main POS screen.
 * Paired with main-view.fxml for the outer shell.
 * Menu cards are built programmatically for flexibility.
 */
public class MainController {

    // ── Model ────────────────────────────────────────────────────────────────
    private final Order order = new Order();

    // ── Session ──────────────────────────────────────────────────────────────
    private final Stage  stage;
    private final String cashier;
    private final String fullName;
    private int loyaltyPts;

    // ── UI state ─────────────────────────────────────────────────────────────
    private final Map<String, Label> qtyLabels = new LinkedHashMap<>();
    private final Map<String, VBox>  cardMap   = new LinkedHashMap<>();
    private final DecimalFormat df = new DecimalFormat("#,##0.00");

    // ── FXML injected ────────────────────────────────────────────────────────
    @FXML private Label     lblCashier;
    @FXML private Label     lblPoints;
    @FXML private Label     lblTime;
    @FXML private HBox      tabBar;
    @FXML private StackPane menuContent;
    @FXML private VBox      orderLines;
    @FXML private Label     lblSubtotal;
    @FXML private Label     lblTax;
    @FXML private Label     lblTotal;
    @FXML private TextField tfCash;
    @FXML private Label     lblChange;

    public MainController(Stage stage, String cashier, String fullName, int startPts) {
        this.stage      = stage;
        this.cashier    = cashier;
        this.fullName   = fullName;
        this.loyaltyPts = startPts;
    }

    public void show() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/chezmopi/main-view.fxml"));
            loader.setController(this);
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.setTitle("Chez Mopi  —  POS  [" + fullName + "]");
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize() {
        lblCashier.setText("👤  " + fullName);
        lblPoints.setText("⭐  " + loyaltyPts + " pts");
        buildTabs();
        showEmptyOrder();
        startClock();
        tfCash.textProperty().addListener((o, ov, nv) -> calcChange());
    }

    // ── TABS ──────────────────────────────────────────────────────────────────
    private void buildTabs() {
        String[] labels = {"🥗  Starters", "🍽  Mains", "🍰  Desserts", "🥂  Drinks"};
        List<MenuItem>[] data = new List[]{
                MenuData.STARTERS, MenuData.MAINS, MenuData.DESSERTS, MenuData.DRINKS};

        ScrollPane[] pages   = new ScrollPane[labels.length];
        Button[]     tabBtns = new Button[labels.length];

        for (int i = 0; i < labels.length; i++) {
            pages[i] = buildMenuPage(data[i]);
        }
        menuContent.getChildren().add(pages[0]);

        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button btn = new Button(labels[i]);
            btn.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
            btn.setPrefHeight(50);
            btn.setPrefWidth(200);
            btn.setCursor(Cursor.HAND);
            tabBtns[i] = btn;
            styleTab(btn, i == 0);
            btn.setOnAction(e -> {
                menuContent.getChildren().setAll(pages[idx]);
                for (int j = 0; j < tabBtns.length; j++) {
                    styleTab(tabBtns[j], j == idx);
                }
            });
            tabBar.getChildren().add(btn);
        }
    }

    private void styleTab(Button btn, boolean active) {
        if (active) {
            btn.setStyle(
                    "-fx-background-color:#2C3E50;" +
                            "-fx-text-fill:#FFFFFF;" +
                            "-fx-background-radius:0;" +
                            "-fx-padding:14 20;" +
                            "-fx-cursor:hand;");
        } else {
            btn.setStyle(
                    "-fx-background-color:#D5DCE8;" +
                            "-fx-text-fill:#3D3D3D;" +
                            "-fx-background-radius:0;" +
                            "-fx-padding:14 20;" +
                            "-fx-cursor:hand;");
        }
    }

    // ── MENU CARDS ────────────────────────────────────────────────────────────
    private ScrollPane buildMenuPage(List<MenuItem> items) {
        FlowPane flow = new FlowPane();
        flow.setHgap(18);
        flow.setVgap(18);
        flow.setPadding(new Insets(22, 24, 22, 24));
        flow.setStyle("-fx-background-color:#F5F0E8;");
        for (MenuItem m : items) {
            flow.getChildren().add(buildCard(m));
        }
        ScrollPane sp = new ScrollPane(flow);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background:#F5F0E8;-fx-background-color:#F5F0E8;");
        return sp;
    }

    private VBox buildCard(MenuItem m) {
        VBox card = new VBox(8);
        card.setPrefWidth(235);
        card.setPadding(new Insets(16, 16, 14, 16));
        card.setStyle(cardBase());
        card.setCursor(Cursor.HAND);
        card.setEffect(new DropShadow(6, Color.web("#000000", 0.08)));

        Label nameLbl = new Label(m.getName());
        nameLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        nameLbl.setTextFill(Color.web("#1A1A1A"));
        nameLbl.setWrapText(true);

        Label descLbl = new Label(m.getDescription());
        descLbl.setFont(Font.font("Georgia", FontPosture.ITALIC, 13));
        descLbl.setTextFill(Color.web("#5A5A5A"));
        descLbl.setWrapText(true);

        Label priceLbl = new Label("M " + df.format(m.getPrice()));
        priceLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        priceLbl.setTextFill(Color.web("#2980B9"));

        Button minus = circleBtn("−");
        Label qtyLbl = new Label("0");
        qtyLbl.setFont(Font.font("Courier New", FontWeight.BOLD, 15));
        qtyLbl.setTextFill(Color.web("#5A5A5A"));
        qtyLbl.setMinWidth(26);
        qtyLbl.setAlignment(Pos.CENTER);
        Button plus = circleBtn("+");

        qtyLabels.put(m.getName(), qtyLbl);
        cardMap.put(m.getName(), card);

        plus.setOnAction(e  -> changeQty(m, card, qtyLbl,  1));
        minus.setOnAction(e -> changeQty(m, card, qtyLbl, -1));

        HBox controls = new HBox(8, minus, qtyLbl, plus);
        controls.setAlignment(Pos.CENTER);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bottom = new HBox(priceLbl, spacer, controls);
        bottom.setAlignment(Pos.CENTER_LEFT);

        card.setOnMouseEntered(e -> {
            if (order.getQuantity(m.getName()) == 0) card.setStyle(cardHover());
        });
        card.setOnMouseExited(e -> {
            if (order.getQuantity(m.getName()) == 0) card.setStyle(cardBase());
        });

        card.getChildren().addAll(nameLbl, descLbl, bottom);
        return card;
    }

    private void changeQty(MenuItem m, VBox card, Label qtyLbl, int delta) {
        if (delta > 0) order.increment(m.getName());
        else           order.decrement(m.getName());
        int q = order.getQuantity(m.getName());
        qtyLbl.setText(String.valueOf(q));
        qtyLbl.setTextFill(q > 0 ? Color.web("#2980B9") : Color.web("#5A5A5A"));
        card.setStyle(q > 0 ? cardSelected() : cardBase());
        recalc();
    }

    private Button circleBtn(String txt) {
        Button btn = new Button(txt);
        btn.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        btn.setPrefSize(30, 30);
        btn.setStyle(
                "-fx-background-color:#EEF2F7;" +
                        "-fx-text-fill:#2980B9;" +
                        "-fx-background-radius:15;" +
                        "-fx-border-color:#C8D0D8;" +
                        "-fx-border-radius:15;" +
                        "-fx-cursor:hand;" +
                        "-fx-padding:0;");
        return btn;
    }

    private String cardBase() {
        return "-fx-background-color:#FFFFFF;" +
                "-fx-background-radius:12;" +
                "-fx-border-color:#C8D0D8;" +
                "-fx-border-radius:12;" +
                "-fx-border-width:1.5;";
    }

    private String cardHover() {
        return "-fx-background-color:#EBF4FB;" +
                "-fx-background-radius:12;" +
                "-fx-border-color:#7FB3D3;" +
                "-fx-border-radius:12;" +
                "-fx-border-width:1.5;";
    }

    private String cardSelected() {
        return "-fx-background-color:#EAF6EE;" +
                "-fx-background-radius:12;" +
                "-fx-border-color:#27AE60;" +
                "-fx-border-radius:12;" +
                "-fx-border-width:2;";
    }

    // ── ORDER PANEL ───────────────────────────────────────────────────────────
    private void recalc() {
        lblSubtotal.setText("M " + df.format(order.getSubtotal()));
        lblTax.setText("M "      + df.format(order.getTax()));
        lblTotal.setText("M "    + df.format(order.getTotal()));
        calcChange();
        refreshOrderLines();
    }

    private void calcChange() {
        try {
            double cash  = Double.parseDouble(tfCash.getText().replaceAll("[^0-9.]", ""));
            double total = order.getTotal();
            double ch    = cash - total;
            lblChange.setText("M " + df.format(Math.abs(ch)));
            lblChange.setTextFill(ch >= 0 ? Color.web("#27AE60") : Color.web("#C0392B"));
        } catch (NumberFormatException e) {
            lblChange.setText("M 0.00");
            lblChange.setTextFill(Color.web("#5A5A5A"));
        }
    }

    private void refreshOrderLines() {
        orderLines.getChildren().clear();
        boolean any = false;

        for (MenuItem m : MenuData.allItems()) {
            int q = order.getQuantity(m.getName());
            if (q <= 0) continue;
            any = true;

            HBox line = new HBox(10);
            line.setPadding(new Insets(11, 16, 11, 16));
            line.setAlignment(Pos.CENTER_LEFT);
            line.setStyle(
                    "-fx-background-color:#FFFFFF;" +
                            "-fx-border-color:transparent transparent #D0D7E0 transparent;" +
                            "-fx-border-width:0 0 1 0;");

            Label qLbl = new Label(q + "×");
            qLbl.setFont(Font.font("Courier New", FontWeight.BOLD, 13));
            qLbl.setTextFill(Color.web("#2980B9"));
            qLbl.setMinWidth(26);

            Label nLbl = new Label(m.getName());
            nLbl.setFont(Font.font("Georgia", 15));
            nLbl.setTextFill(Color.web("#1A1A1A"));
            nLbl.setWrapText(true);
            HBox.setHgrow(nLbl, Priority.ALWAYS);

            Label pLbl = new Label("M" + df.format(m.getPrice() * q));
            pLbl.setFont(Font.font("Courier New", 13));
            pLbl.setTextFill(Color.web("#3D3D3D"));

            line.getChildren().addAll(qLbl, nLbl, pLbl);
            line.setOpacity(0);

            // ── FIXED: no anonymous subclass ─────────────────────────────────
            FadeTransition ft = new FadeTransition(Duration.millis(160), line);
            ft.setToValue(1);
            ft.play();
            // ─────────────────────────────────────────────────────────────────

            orderLines.getChildren().add(line);
        }

        if (!any) showEmptyOrder();
    }

    private void showEmptyOrder() {
        orderLines.getChildren().clear();
        Label lbl = new Label("No items yet.\n\nBrowse the menu\nand press  +  to add.");
        lbl.setFont(Font.font("Georgia", FontPosture.ITALIC, 15));
        lbl.setTextFill(Color.web("#9AABB8"));
        lbl.setAlignment(Pos.CENTER);
        lbl.setMaxWidth(Double.MAX_VALUE);
        lbl.setPadding(new Insets(36, 16, 36, 16));
        orderLines.getChildren().add(lbl);
    }

    // ── FOOTER ACTIONS ────────────────────────────────────────────────────────
    @FXML
    public void onConfirmClick() {
        if (order.isEmpty()) {
            alert(Alert.AlertType.WARNING, "Empty Order", "Add at least one item.");
            return;
        }
        String cashStr = tfCash.getText().replaceAll("[^0-9.]", "");
        if (cashStr.isEmpty()) {
            alert(Alert.AlertType.WARNING, "Cash Required", "Please enter the cash amount.");
            return;
        }

        double cash, total;
        try {
            cash  = Double.parseDouble(cashStr);
            total = order.getTotal();
        } catch (NumberFormatException e) {
            alert(Alert.AlertType.ERROR, "Invalid Amount", "Enter a valid number.");
            return;
        }

        if (cash < total) {
            alert(Alert.AlertType.ERROR, "Insufficient Payment",
                    "Total Due:  M" + df.format(total) +
                            "\nCash Paid:  M" + df.format(cash) +
                            "\nShortfall:  M" + df.format(total - cash));
            return;
        }

        int earned = (int)(total / 10);
        loyaltyPts += earned;
        lblPoints.setText("⭐  " + loyaltyPts + " pts");

        String ref = "CM-" + System.currentTimeMillis();
        List<String[]> dbItems = new ArrayList<>();
        for (MenuItem m : MenuData.allItems()) {
            int q = order.getQuantity(m.getName());
            for (int i = 0; i < q; i++) {
                dbItems.add(new String[]{m.getCategory(), m.getName(), String.valueOf(m.getPrice())});
            }
        }

        DatabaseManager.saveOrder(ref, cashier, total, cash, cash - total, earned, dbItems);
        String receipt = buildReceipt(ref, total, cash, cash - total, earned);
        FileLogger.save(receipt);

        Alert ok = new Alert(Alert.AlertType.INFORMATION);
        ok.setTitle("Order Confirmed");
        ok.setHeaderText("Thank you! Enjoy your meal.");
        ok.setContentText(receipt + "\nSaved to MySQL  (Ref: " + ref + ")\nSaved to commandes.txt");
        ok.showAndWait();
        onClearClick();
    }

    @FXML
    public void onClearClick() {
        order.reset();
        qtyLabels.forEach((k, lbl) -> {
            lbl.setText("0");
            lbl.setTextFill(Color.web("#5A5A5A"));
        });
        cardMap.forEach((k, card) -> card.setStyle(cardBase()));
        tfCash.clear();
        lblSubtotal.setText("M 0.00");
        lblTax.setText("M 0.00");
        lblTotal.setText("M 0.00");
        lblChange.setText("M 0.00");
        lblChange.setTextFill(Color.web("#5A5A5A"));
        showEmptyOrder();
    }

    @FXML
    public void onSignOutClick() {
        Alert c = new Alert(Alert.AlertType.CONFIRMATION);
        c.setTitle("Sign Out");
        c.setHeaderText("Sign out of Chez Mopi?");
        c.setContentText("All data is saved to MySQL.");
        c.showAndWait().ifPresent(b -> {
            if (b == ButtonType.OK) stage.close();
        });
    }

    // ── RECEIPT ───────────────────────────────────────────────────────────────
    private String buildReceipt(String ref, double total, double paid, double change, int pts) {
        String time = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss"));
        double sub = total / 1.10;
        double tax = total - sub;
        StringBuilder sb = new StringBuilder();
        sb.append("============================================\n");
        sb.append("         C H E Z   M O P I\n");
        sb.append("       The Art of Fine Dining\n");
        sb.append("============================================\n");
        sb.append(String.format("  Ref     : %s%n", ref));
        sb.append(String.format("  Cashier : %s%n", fullName));
        sb.append(String.format("  Date    : %s%n", time));
        sb.append("--------------------------------------------\n");
        for (MenuItem m : MenuData.allItems()) {
            int q = order.getQuantity(m.getName());
            if (q > 0) {
                sb.append(String.format("  %-24s x%d  M%s%n",
                        m.getName(), q, df.format(m.getPrice() * q)));
            }
        }
        sb.append("--------------------------------------------\n");
        sb.append(String.format("  Subtotal  : M%s%n", df.format(sub)));
        sb.append(String.format("  Tax (10%%) : M%s%n", df.format(tax)));
        sb.append(String.format("  TOTAL     : M%s%n", df.format(total)));
        sb.append(String.format("  Cash Paid : M%s%n", df.format(paid)));
        sb.append(String.format("  Change    : M%s%n", df.format(change)));
        sb.append(String.format("  Points    : +%d pts  (Total: %d)%n", pts, loyaltyPts));
        sb.append("============================================\n");
        sb.append("   Thank you for dining at Chez Mopi!\n");
        sb.append("============================================\n\n");
        return sb.toString();
    }

    // ── CLOCK ─────────────────────────────────────────────────────────────────
    private void startClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE dd MMM  HH:mm:ss");
        Timeline t = new Timeline(new KeyFrame(Duration.seconds(1),
                e -> lblTime.setText("🕐  " + LocalDateTime.now().format(fmt))));
        t.setCycleCount(Animation.INDEFINITE);
        t.play();
        lblTime.setText("🕐  " + LocalDateTime.now().format(fmt));
    }

    // ── ALERT HELPER ──────────────────────────────────────────────────────────
    private void alert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }
}