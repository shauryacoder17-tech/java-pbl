package com.javapbl.ui;

import com.javapbl.controller.DashboardController;
import com.javapbl.model.*;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.text.NumberFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * UI: Dashboard Screen — shows live portfolio data.
 *
 * Loading strategy:
 *  1. DB data loads instantly (synchronous) → shown immediately.
 *  2. A background Task fetches live prices from CoinGecko + Yahoo Finance.
 *  3. On success, holdings list and total-value card update in place.
 *  4. A Refresh button lets the user re-trigger the live fetch.
 */
public class DashboardScreen {

    private static final DashboardController CTRL = new DashboardController();
    private static final NumberFormat INR =
        NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
    private static final DateTimeFormatter TIME_FMT =
        DateTimeFormatter.ofPattern("HH:mm:ss");

    // ── Screen builder ────────────────────────────────────────────────────────
    public static Node build() {
        User   user       = CTRL.getDefaultUser();
        List<Investment> dbInvs = CTRL.getInvestments();
        double invested   = dbInvs.stream().mapToDouble(Investment::getAmount).sum();

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #0a0e1a; -fx-background-color: #0a0e1a; -fx-border-color: transparent;");

        VBox page = new VBox(26);
        page.setPadding(new Insets(34, 36, 34, 36));
        page.setStyle("-fx-background-color: #0a0e1a;");

        // ── Live total-value label (updated by background task) ───────────────
        Label liveValueLabel = new Label(INR.format(invested));
        liveValueLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; " +
                                "-fx-text-fill: #3b82f6; -fx-font-family: 'Segoe UI';");
        Label changeBadge = new Label("⟳  Fetching live prices...");
        changeBadge.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");

        // ── Live holdings container (shows spinner until data arrives) ─────────
        VBox holdingsBox = new VBox(10);
        holdingsBox.setPadding(new Insets(20));
        holdingsBox.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 14;");

        Label holdTitle = sectionTitle("Portfolio Holdings");
        holdingsBox.getChildren().addAll(holdTitle, buildLoadingRow("Contacting market APIs..."));

        // ── Assemble page ─────────────────────────────────────────────────────
        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 10px; -fx-font-family: 'Segoe UI';");

        page.getChildren().addAll(
            buildHeader(user, dbInvs, holdingsBox, liveValueLabel, changeBadge, invested, statusLabel),
            buildMetricRow(user, liveValueLabel, changeBadge, invested),
            buildBottomRow(dbInvs, holdingsBox),
            statusLabel
        );

        // ── Kick off background live-data fetch ───────────────────────────────
        startliveFetch(invested, holdingsBox, liveValueLabel, changeBadge, statusLabel);

        scroll.setContent(page);
        return scroll;
    }

    // ── Header with Refresh button ────────────────────────────────────────────
    private static Node buildHeader(User user, List<Investment> dbInvs,
                                    VBox holdingsBox, Label liveValueLabel,
                                    Label changeBadge, double invested,
                                    Label statusLabel) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);

        VBox text = new VBox(4);
        Label title = new Label("Dashboard Overview");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; " +
                       "-fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");
        Label sub = new Label("Live portfolio for " + user.getName());
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280; -fx-font-family: 'Segoe UI';");
        text.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refresh = new Button("🔄  Refresh Live Data");
        refresh.setStyle("-fx-background-color: #1f2937; -fx-text-fill: #3b82f6; " +
                         "-fx-font-size: 12px; -fx-font-family: 'Segoe UI'; " +
                         "-fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 10 16 10 16;");
        refresh.setOnAction(e -> {
            changeBadge.setText("⟳  Fetching live prices...");
            changeBadge.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
            holdingsBox.getChildren().setAll(sectionTitle("Portfolio Holdings"),
                buildLoadingRow("Refreshing market data..."));
            startliveFetch(invested, holdingsBox, liveValueLabel, changeBadge, statusLabel);
        });

        row.getChildren().addAll(text, spacer, refresh);
        return row;
    }

    // ── Metric cards row ──────────────────────────────────────────────────────
    private static Node buildMetricRow(User user, Label liveValueLabel,
                                       Label changeBadge, double invested) {
        // Portfolio value card — uses live labels passed in
        VBox portfolioCard = new VBox(8);
        portfolioCard.setPadding(new Insets(22, 20, 22, 20));
        portfolioCard.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 14; " +
                               "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 12, 0, 0, 5);");
        Label pTitle = new Label("💰  Portfolio Value");
        pTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #9ca3af; -fx-font-family: 'Segoe UI';");
        portfolioCard.getChildren().addAll(pTitle, liveValueLabel, changeBadge);

        HBox row = new HBox(16);
        row.getChildren().addAll(
            portfolioCard,
            staticCard("📈  Annual Income",  INR.format(user.getIncome()),  "#10b981", "Gross annual income"),
            staticCard("🪙  Credit Score",   String.valueOf(user.getCreditScore()), "#8b5cf6", "CIBIL Credit Rating"),
            staticCard("🏦  Loan Outstanding", INR.format(user.getLoanAmount()), "#f59e0b", "Total loan amount")
        );
        row.getChildren().forEach(c -> HBox.setHgrow(c, Priority.ALWAYS));
        return row;
    }

    private static VBox staticCard(String title, String value, String color, String sub) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(22, 20, 22, 20));
        card.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 14; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 12, 0, 0, 5);");
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 11px; -fx-text-fill: #9ca3af; -fx-font-family: 'Segoe UI';");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + color +
                   "; -fx-font-family: 'Segoe UI';");
        v.setWrapText(true);
        Label s = new Label(sub);
        s.setStyle("-fx-font-size: 10px; -fx-text-fill: #4b5563; -fx-font-family: 'Segoe UI';");
        card.getChildren().addAll(t, v, s);
        return card;
    }

    // ── Bottom row: pie chart + holdings ──────────────────────────────────────
    private static Node buildBottomRow(List<Investment> dbInvs, VBox holdingsBox) {
        HBox row = new HBox(20);
        HBox.setHgrow(holdingsBox, Priority.ALWAYS);
        row.getChildren().addAll(buildPieCard(dbInvs), holdingsBox);
        return row;
    }

    private static Node buildPieCard(List<Investment> investments) {
        VBox card = new VBox(14);
        card.setPadding(new Insets(22, 20, 22, 20));
        card.setPrefWidth(350);
        card.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 14;");

        Label title = new Label("Investment Distribution");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; " +
                       "-fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");

        // Aggregate by type
        Map<String, Double> byType = new LinkedHashMap<>();
        for (Investment inv : investments)
            byType.merge(inv.getType(), inv.getAmount(), Double::sum);

        PieChart pie = new PieChart();
        pie.setLegendVisible(true);
        pie.setLabelsVisible(false);
        pie.setPrefHeight(260);
        pie.setStyle("-fx-background-color: transparent;");
        byType.forEach((type, amt) ->
            pie.getData().add(new PieChart.Data(type + " (" + INR.format(amt) + ")", amt)));

        card.getChildren().addAll(title, pie);
        VBox.setVgrow(pie, Priority.ALWAYS);
        return card;
    }

    // ── Live data background task ─────────────────────────────────────────────
    private static void startliveFetch(double totalInvested, VBox holdingsBox,
                                        Label liveValueLabel, Label changeBadge,
                                        Label statusLabel) {
        Task<List<LiveInvestment>> task = new Task<>() {
            @Override protected List<LiveInvestment> call() {
                return CTRL.getLiveInvestments();
            }
        };

        task.setOnSucceeded(e -> {
            List<LiveInvestment> live = task.getValue();
            double currentTotal = CTRL.getTotalCurrentValue(live);
            double profit       = currentTotal - totalInvested;
            double profitPct    = totalInvested > 0 ? (profit / totalInvested) * 100 : 0;

            // Update portfolio value card
            liveValueLabel.setText(INR.format(currentTotal));
            String arrow = profit >= 0 ? "▲" : "▼";
            String clr   = profit >= 0 ? "#10b981" : "#ef4444";
            changeBadge.setText(String.format("%s %s (%.1f%%)",
                arrow, INR.format(Math.abs(profit)), Math.abs(profitPct)));
            changeBadge.setStyle("-fx-text-fill: " + clr +
                                 "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");

            // Rebuild holdings list with live data
            List<Node> nodes = new ArrayList<>();
            nodes.add(sectionTitle("Portfolio Holdings"));

            Label ts = new Label("🟢 LIVE  •  Updated " + LocalTime.now().format(TIME_FMT));
            ts.setStyle("-fx-text-fill: #10b981; -fx-font-size: 10px; -fx-font-family: 'Segoe UI';");
            nodes.add(ts);

            for (LiveInvestment li : live) nodes.add(buildLiveRow(li));
            holdingsBox.getChildren().setAll(nodes);

            statusLabel.setText("Market data sourced from Yahoo Finance & CoinGecko  •  " +
                                LocalTime.now().format(TIME_FMT));
        });

        task.setOnFailed(e -> {
            changeBadge.setText("⚠  Live data unavailable — showing invested values");
            changeBadge.setStyle("-fx-text-fill: #f59e0b; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");

            Label warn = new Label("⚠  Could not reach market APIs. Check internet connection.");
            warn.setStyle("-fx-text-fill: #f59e0b; -fx-font-size: 12px; -fx-font-family: 'Segoe UI';");
            holdingsBox.getChildren().setAll(sectionTitle("Portfolio Holdings"), warn);
        });

        Thread t = new Thread(task, "LiveDataFetcher");
        t.setDaemon(true);
        t.start();
    }

    // ── Live holding row ──────────────────────────────────────────────────────
    private static HBox buildLiveRow(LiveInvestment live) {
        Investment inv = live.getInvestment();
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 14, 12, 14));
        row.setStyle("-fx-background-color: #111827; -fx-background-radius: 10;");

        // Type dot
        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + typeColor(inv.getType()) + "; -fx-font-size: 17px;");

        // Name + type + symbol
        VBox info = new VBox(3);
        Label name = new Label(inv.getName());
        name.setStyle("-fx-text-fill: #f9fafb; -fx-font-size: 12px; " +
                      "-fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        String sym = inv.getSymbol() != null ? "  •  " + inv.getSymbol() : "";
        Label sub  = new Label(inv.getType() + sym);
        sub.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 10px; -fx-font-family: 'Segoe UI';");
        info.getChildren().addAll(name, sub);
        HBox.setHgrow(info, Priority.ALWAYS);

        // Values column
        VBox right = new VBox(4);
        right.setAlignment(Pos.CENTER_RIGHT);

        if (live.isLiveDataAvailable()) {
            // Current value
            Label curVal = new Label(INR.format(live.getCurrentValue()));
            curVal.setStyle("-fx-text-fill: #f9fafb; -fx-font-size: 12px; " +
                            "-fx-font-weight: bold; -fx-font-family: 'Segoe UI';");

            // P&L
            double pl  = live.getProfitLossPercent();
            String plArrow = pl >= 0 ? "▲" : "▼";
            String plColor = pl >= 0 ? "#10b981" : "#ef4444";
            Label plLabel = new Label(String.format("%s %.1f%% (24h: %+.1f%%)",
                                      plArrow, Math.abs(live.getProfitLossPercent()),
                                      live.getChange24hPercent()));
            plLabel.setStyle("-fx-text-fill: " + plColor +
                             "; -fx-font-size: 10px; -fx-font-family: 'Segoe UI';");

            // LIVE badge
            Label liveBadge = new Label("LIVE");
            liveBadge.setStyle("-fx-font-size: 8px; -fx-text-fill: #10b981; " +
                               "-fx-background-color: #10b98122; -fx-background-radius: 3; " +
                               "-fx-padding: 1 5 1 5; -fx-font-family: 'Segoe UI';");

            right.getChildren().addAll(curVal, plLabel, liveBadge);
        } else {
            // Fallback: show invested amount
            Label invested = new Label(INR.format(inv.getAmount()));
            invested.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 12px; " +
                              "-fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
            Label badge = new Label(inv.getRiskLevel() + " Risk");
            String rc = riskColor(inv.getRiskLevel() + " Risk");
            badge.setStyle("-fx-text-fill: " + rc + "; -fx-font-size: 9px; " +
                           "-fx-background-color: " + rc + "22; -fx-background-radius: 3; " +
                           "-fx-padding: 1 6 1 6; -fx-font-family: 'Segoe UI';");
            right.getChildren().addAll(invested, badge);
        }

        row.getChildren().addAll(dot, info, right);
        return row;
    }

    // ── Loading placeholder ───────────────────────────────────────────────────
    private static HBox buildLoadingRow(String msg) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(20));
        ProgressIndicator pi = new ProgressIndicator();
        pi.setPrefSize(24, 24);
        pi.setStyle("-fx-accent: #3b82f6;");
        Label lbl = new Label(msg);
        lbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px; -fx-font-family: 'Segoe UI';");
        row.getChildren().addAll(pi, lbl);
        return row;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static Label sectionTitle(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; " +
                   "-fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");
        return l;
    }

    public static String riskColor(String category) {
        if (category.contains("Low"))    return "#10b981";
        if (category.contains("Medium")) return "#f59e0b";
        if (category.contains("High"))   return "#ef4444";
        return "#6b7280";
    }

    private static String typeColor(String type) {
        switch (type) {
            case "Stocks":     return "#3b82f6";
            case "Crypto":     return "#f59e0b";
            case "Bonds":      return "#10b981";
            case "Index Fund": return "#8b5cf6";
            default:           return "#6b7280";
        }
    }
}
