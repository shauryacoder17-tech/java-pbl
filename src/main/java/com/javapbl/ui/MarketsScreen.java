package com.javapbl.ui;

import com.javapbl.api.MacroDataService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.text.NumberFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * UI: Markets Screen — Live macro-economic indicators.
 *
 * Shows real-time data for:
 *  - Equity indices: Nifty 50, Sensex, India VIX
 *  - Commodities: Gold (INR/gram)
 *  - Currency: USD/INR
 *  - Crypto: Bitcoin, Ethereum
 *
 * Data fetched asynchronously from Yahoo Finance and CoinGecko.
 */
public class MarketsScreen {

    private static final MacroDataService MACRO = new MacroDataService();
    private static final NumberFormat INR =
        NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
    private static final DateTimeFormatter TIME_FMT =
        DateTimeFormatter.ofPattern("HH:mm:ss");

    // Icon per market
    private static final Map<String, String> ICONS;
    static {
        ICONS = new LinkedHashMap<>();
        ICONS.put("Nifty 50",    "📈");
        ICONS.put("BSE Sensex",  "📊");
        ICONS.put("India VIX",   "⚡");
        ICONS.put("Gold (₹/g)",  "🥇");
        ICONS.put("USD/INR",     "💵");
        ICONS.put("Bitcoin",     "₿");
        ICONS.put("Ethereum",    "Ξ");
    }

    // ── Screen builder ────────────────────────────────────────────────────────
    public static Node build() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #0a0e1a; -fx-background-color: #0a0e1a; -fx-border-color: transparent;");

        VBox page = new VBox(26);
        page.setPadding(new Insets(34, 36, 34, 36));
        page.setStyle("-fx-background-color: #0a0e1a;");

        // ── Header ────────────────────────────────────────────────────────────
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Live Markets");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");
        Label sub = new Label("Real-time indices, commodities, currency & crypto from Yahoo Finance & CoinGecko");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280; -fx-font-family: 'Segoe UI';");
        titleBox.getChildren().addAll(title, sub);
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        // Refresh button
        Button refresh = new Button("🔄  Refresh");
        refresh.setStyle("-fx-background-color: #1f2937; -fx-text-fill: #3b82f6; " +
                         "-fx-font-size: 12px; -fx-font-family: 'Segoe UI'; " +
                         "-fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 10 16 10 16;");

        headerRow.getChildren().addAll(titleBox, sp, refresh);

        // ── Market cards grid ─────────────────────────────────────────────────
        TilePane grid = new TilePane();
        grid.setHgap(16); grid.setVgap(16);
        grid.setPrefColumns(4);
        grid.setTileAlignment(Pos.TOP_LEFT);

        // Placeholder cards while loading
        for (String name : ICONS.keySet()) {
            grid.getChildren().add(buildMarketCard(name, ICONS.get(name), "Loading...", 0, false));
        }

        // ── Bar chart: 24h Changes ────────────────────────────────────────────
        VBox chartCard = new VBox(14);
        chartCard.setPadding(new Insets(22, 20, 22, 20));
        chartCard.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 14;");
        Label chartTitle = new Label("24h % Change — All Markets");
        chartTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis   yAxis = new NumberAxis();
        xAxis.setStyle("-fx-text-fill: #9ca3af; -fx-font-family: 'Segoe UI';");
        yAxis.setStyle("-fx-text-fill: #9ca3af; -fx-font-family: 'Segoe UI';");
        yAxis.setLabel("Change (%)");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setStyle("-fx-background-color: transparent;");
        barChart.setLegendVisible(false);
        barChart.setPrefHeight(220);
        barChart.setAnimated(true);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        barChart.getData().add(series);

        Label statusLbl = new Label("⟳  Fetching live market data...");
        statusLbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");

        chartCard.getChildren().addAll(chartTitle, barChart, statusLbl);

        // ── VIX Gauge description ─────────────────────────────────────────────
        VBox vixBox = buildVixExplainer();

        page.getChildren().addAll(headerRow, grid, chartCard, vixBox);
        scroll.setContent(page);

        // ── Start fetch ───────────────────────────────────────────────────────
        Runnable fetchAction = () -> startFetch(grid, series, statusLbl);
        fetchAction.run();
        refresh.setOnAction(e -> {
            statusLbl.setText("⟳  Refreshing...");
            for (int i = 0; i < grid.getChildren().size(); i++) {
                String name = (String) ICONS.keySet().toArray()[i];
                grid.getChildren().set(i, buildMarketCard(name, ICONS.get(name), "Loading...", 0, false));
            }
            fetchAction.run();
        });

        return scroll;
    }

    // ── Live fetch ────────────────────────────────────────────────────────────
    private static void startFetch(TilePane grid, XYChart.Series<String, Number> series,
                                   Label statusLbl) {
        Task<Map<String, double[]>> task = new Task<>() {
            @Override protected Map<String, double[]> call() {
                return MACRO.fetchAll();
            }
        };

        task.setOnSucceeded(e -> {
            Map<String, double[]> data = task.getValue();
            String[] names = ICONS.keySet().toArray(new String[0]);

            // Update cards
            for (int i = 0; i < names.length; i++) {
                String name  = names[i];
                double[]  d  = data.getOrDefault(name, new double[]{0, 0});
                grid.getChildren().set(i,
                    buildMarketCard(name, ICONS.get(name), formatValue(name, d[0]), d[1], true));
            }

            // Update bar chart
            series.getData().clear();
            for (String name : names) {
                double[] d = data.getOrDefault(name, new double[]{0, 0});
                if (d[0] > 0) {
                    XYChart.Data<String, Number> bar = new XYChart.Data<>(name, d[1]);
                    series.getData().add(bar);
                }
            }

            // Color bars
            javafx.application.Platform.runLater(() -> {
                for (XYChart.Data<String, Number> bar : series.getData()) {
                    String color = bar.getYValue().doubleValue() >= 0 ? "#10b981" : "#ef4444";
                    if (bar.getNode() != null)
                        bar.getNode().setStyle("-fx-bar-fill: " + color + ";");
                }
            });

            statusLbl.setText("🟢 LIVE  •  Updated " + LocalTime.now().format(TIME_FMT)
                              + "  •  Source: Yahoo Finance & CoinGecko");
            statusLbl.setStyle("-fx-text-fill: #10b981; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
        });

        task.setOnFailed(e -> {
            statusLbl.setText("⚠  Cannot reach market APIs. Check internet.");
            statusLbl.setStyle("-fx-text-fill: #f59e0b; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
        });

        Thread t = new Thread(task, "MarketsFetcher");
        t.setDaemon(true);
        t.start();
    }

    // ── Individual market card ────────────────────────────────────────────────
    private static VBox buildMarketCard(String name, String icon,
                                        String valueStr, double changePct,
                                        boolean live) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(18, 16, 18, 16));
        card.setMinWidth(210);
        card.setPrefWidth(210);
        card.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 14; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 4);");

        // Icon + name
        HBox top = new HBox(8);
        top.setAlignment(Pos.CENTER_LEFT);
        Label ico = new Label(icon);
        ico.setStyle("-fx-font-size: 18px;");
        Label nm = new Label(name);
        nm.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
        top.getChildren().addAll(ico, nm);

        // Value
        Label valLbl = new Label(valueStr);
        valLbl.setStyle("-fx-text-fill: #f9fafb; -fx-font-size: 18px; " +
                        "-fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        valLbl.setWrapText(true);

        // Change badge
        HBox bottomRow = new HBox(8);
        bottomRow.setAlignment(Pos.CENTER_LEFT);
        if (live && changePct != 0) {
            String arrow = changePct >= 0 ? "▲" : "▼";
            String clr   = changePct >= 0 ? "#10b981" : "#ef4444";
            Label chg = new Label(String.format("%s %.2f%%", arrow, Math.abs(changePct)));
            chg.setStyle("-fx-text-fill: " + clr + "; -fx-font-size: 11px; " +
                         "-fx-font-family: 'Segoe UI'; -fx-background-color: " + clr + "1a; " +
                         "-fx-background-radius: 4; -fx-padding: 2 8 2 8;");
            Label badge = new Label("24h");
            badge.setStyle("-fx-text-fill: #4b5563; -fx-font-size: 9px; -fx-font-family: 'Segoe UI';");
            bottomRow.getChildren().addAll(chg, badge);
        } else if (!live) {
            Label loading = new Label("⟳ loading");
            loading.setStyle("-fx-text-fill: #4b5563; -fx-font-size: 10px; -fx-font-family: 'Segoe UI';");
            bottomRow.getChildren().add(loading);
        }

        card.getChildren().addAll(top, valLbl, bottomRow);
        return card;
    }

    // ── VIX explainer card ────────────────────────────────────────────────────
    private static VBox buildVixExplainer() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(22, 20, 22, 20));
        card.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 14;");

        Label t = new Label("⚡  Understanding India VIX");
        t.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");

        HBox levels = new HBox(16);
        levels.getChildren().addAll(
            vixLevel("< 15", "🟢 Low Volatility", "Markets calm. Suitable for equity exposure.", "#10b981"),
            vixLevel("15–25", "🟡 Moderate", "Normal market conditions. Balance risk/reward.", "#f59e0b"),
            vixLevel("> 25", "🔴 High Volatility", "Fear in markets. Consider defensive assets.", "#ef4444")
        );

        Label note = new Label("India VIX measures expected market volatility over the next 30 days, computed from Nifty option prices.");
        note.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
        note.setWrapText(true);

        card.getChildren().addAll(t, levels, note);
        return card;
    }

    private static VBox vixLevel(String range, String label, String desc, String color) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(14));
        box.setStyle("-fx-background-color: " + color + "15; -fx-background-radius: 10; " +
                     "-fx-border-color: " + color + "44; -fx-border-radius: 10;");
        HBox.setHgrow(box, Priority.ALWAYS);

        Label r = new Label("VIX " + range);
        r.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px; " +
                   "-fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: #e5e7eb; -fx-font-size: 12px; -fx-font-family: 'Segoe UI';");
        Label d = new Label(desc);
        d.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 10px; -fx-font-family: 'Segoe UI';");
        d.setWrapText(true);

        box.getChildren().addAll(r, l, d);
        return box;
    }

    // ── Format helpers ────────────────────────────────────────────────────────
    private static String formatValue(String name, double val) {
        if (val == 0) return "—";
        if (name.equals("India VIX"))  return String.format("%.2f", val);
        if (name.equals("USD/INR"))    return String.format("₹%.2f", val);
        if (name.equals("Gold (₹/g)")) return String.format("₹%.0f/g", val);
        if (name.equals("Bitcoin") || name.equals("Ethereum"))
            return INR.format(val);
        // Indices (Nifty, Sensex)
        return String.format("%.0f", val);
    }
}
