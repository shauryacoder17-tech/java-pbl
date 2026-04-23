package com.javapbl.ui;

import com.javapbl.db.UserRepository;
import com.javapbl.model.User;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;

/**
 * UI: Main application window.
 *
 * Four screens accessible via sidebar:
 *  1. Dashboard  — live portfolio overview
 *  2. Risk Analyzer — personal risk calculator
 *  3. Markets    — live macro indicators
 *  4. News       — live financial headlines
 */
public class MainApp extends Application {

    private StackPane contentArea;

    // ── Button style constants ─────────────────────────────────────────────────
    private static final String BTN_ACTIVE =
        "-fx-background-color: #1e3a5f; -fx-text-fill: #3b82f6; " +
        "-fx-font-size: 13px; -fx-font-family: 'Segoe UI'; -fx-cursor: hand; " +
        "-fx-background-radius: 0; -fx-border-color: transparent transparent transparent #3b82f6; " +
        "-fx-border-width: 0 0 0 3;";

    private static final String BTN_IDLE =
        "-fx-background-color: transparent; -fx-text-fill: #9ca3af; " +
        "-fx-font-size: 13px; -fx-font-family: 'Segoe UI'; -fx-cursor: hand; " +
        "-fx-background-radius: 0;";

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0a0e1a;");
        root.setLeft(buildSidebar());

        contentArea = new StackPane();
        root.setCenter(contentArea);
        showDashboard();

        Scene scene = new Scene(root, 1200, 740);
        URL css = getClass().getResource("/styles.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());

        stage.setTitle("Financial Risk Modeling – FinRisk Pro");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.show();
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(240);
        sidebar.setStyle("-fx-background-color: #111827;");

        // Brand
        VBox brand = new VBox(5);
        brand.setPadding(new Insets(28, 20, 26, 20));
        brand.setStyle("-fx-background-color: #0d1520;");
        Label icon = new Label("⚡");
        icon.setStyle("-fx-font-size: 30px;");
        Label appName = new Label("FinRisk Pro");
        appName.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; " +
                         "-fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");
        Label tagline = new Label("Financial Risk Modeling");
        tagline.setStyle("-fx-font-size: 10px; -fx-text-fill: #6b7280; -fx-font-family: 'Segoe UI';");
        brand.getChildren().addAll(icon, appName, tagline);

        // Nav section label
        Label navLabel = new Label("N A V I G A T I O N");
        navLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #374151; " +
                          "-fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        navLabel.setPadding(new Insets(22, 20, 8, 20));

        // Nav buttons
        Button dashBtn    = navBtn("📊   Dashboard");
        Button riskBtn    = navBtn("🧮   Risk Analyzer");
        Button marketsBtn = navBtn("📈   Live Markets");
        Button newsBtn    = navBtn("🗞️   Market News");

        dashBtn.setStyle(BTN_ACTIVE); // default active

        dashBtn.setOnAction(e -> { showDashboard();    setActive(dashBtn, riskBtn, marketsBtn, newsBtn); });
        riskBtn.setOnAction(e -> { showRiskAnalyzer(); setActive(riskBtn, dashBtn, marketsBtn, newsBtn); });
        marketsBtn.setOnAction(e -> { showMarkets();   setActive(marketsBtn, dashBtn, riskBtn, newsBtn); });
        newsBtn.setOnAction(e -> { showNews();         setActive(newsBtn, dashBtn, riskBtn, marketsBtn); });

        // Spacer + user card
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        VBox userCard = buildUserCard();
        VBox.setMargin(userCard, new Insets(0, 16, 24, 16));

        sidebar.getChildren().addAll(
            brand, navLabel, dashBtn, riskBtn, marketsBtn, newsBtn, spacer, userCard);
        return sidebar;
    }

    private Button navBtn(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPadding(new Insets(14, 20, 14, 20));
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle(BTN_IDLE);
        return btn;
    }

    private void setActive(Button active, Button... others) {
        active.setStyle(BTN_ACTIVE);
        for (Button b : others) b.setStyle(BTN_IDLE);
    }

    private VBox buildUserCard() {
        String userName = "Portfolio Holder";
        try {
            User u = new UserRepository().findFirst();
            if (u != null) userName = u.getName();
        } catch (SQLException ignored) {}

        VBox card = new VBox(5);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 10;");
        Label n = new Label("👤  " + userName);
        n.setStyle("-fx-text-fill: #d1d5db; -fx-font-size: 12px; -fx-font-family: 'Segoe UI';");
        Label r = new Label("Portfolio Holder  •  Active");
        r.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 10px; -fx-font-family: 'Segoe UI';");
        card.getChildren().addAll(n, r);
        return card;
    }

    // ── Screen routing ────────────────────────────────────────────────────────
    private void showDashboard()    { contentArea.getChildren().setAll(DashboardScreen.build()); }
    private void showRiskAnalyzer() { contentArea.getChildren().setAll(RiskAnalyzerScreen.build()); }
    private void showMarkets()      { contentArea.getChildren().setAll(MarketsScreen.build()); }
    private void showNews()         { contentArea.getChildren().setAll(NewsScreen.build()); }
}
