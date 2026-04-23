package com.javapbl.ui;

import com.javapbl.api.NewsApiService;
import com.javapbl.api.NewsApiService.NewsItem;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * UI: News Screen — Live financial news headlines.
 *
 * Fetches the latest headlines from Economic Times, Moneycontrol,
 * and Yahoo Finance RSS feeds using {@link NewsApiService}.
 * No API key required.
 */
public class NewsScreen {

    private static final NewsApiService NEWS_API = new NewsApiService();
    private static final DateTimeFormatter TIME_FMT =
        DateTimeFormatter.ofPattern("HH:mm:ss");

    // Source badge colors
    private static String sourceColor(String source) {
        switch (source) {
            case "Economic Times": return "#f59e0b";
            case "Moneycontrol":   return "#3b82f6";
            default:               return "#8b5cf6";
        }
    }

    // ── Screen builder ────────────────────────────────────────────────────────
    public static Node build() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #0a0e1a; -fx-background-color: #0a0e1a; -fx-border-color: transparent;");

        VBox page = new VBox(24);
        page.setPadding(new Insets(34, 36, 34, 36));
        page.setStyle("-fx-background-color: #0a0e1a;");

        // ── Header ────────────────────────────────────────────────────────────
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Market News");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; " +
                       "-fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");
        Label sub = new Label("Live headlines from Economic Times, Moneycontrol & Yahoo Finance");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280; -fx-font-family: 'Segoe UI';");
        titleBox.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refresh = new Button("🔄  Refresh");
        refresh.setStyle("-fx-background-color: #1f2937; -fx-text-fill: #3b82f6; " +
                         "-fx-font-size: 12px; -fx-font-family: 'Segoe UI'; " +
                         "-fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 10 16 10 16;");
        headerRow.getChildren().addAll(titleBox, spacer, refresh);

        // ── News container ────────────────────────────────────────────────────
        VBox newsContainer = new VBox(10);
        newsContainer.getChildren().add(loadingPlaceholder());

        // Status bar
        Label statusLbl = new Label("⟳  Fetching news from RSS feeds...");
        statusLbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");

        page.getChildren().addAll(headerRow, newsContainer, statusLbl);
        scroll.setContent(page);

        // ── Start fetch ───────────────────────────────────────────────────────
        Runnable fetchAction = () -> startFetch(newsContainer, statusLbl);
        fetchAction.run();
        refresh.setOnAction(e -> {
            newsContainer.getChildren().setAll(loadingPlaceholder());
            statusLbl.setText("⟳  Refreshing news...");
            statusLbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
            fetchAction.run();
        });

        return scroll;
    }

    // ── Live fetch ────────────────────────────────────────────────────────────
    private static void startFetch(VBox container, Label statusLbl) {
        Task<List<NewsItem>> task = new Task<>() {
            @Override protected List<NewsItem> call() {
                return NEWS_API.fetchHeadlines();
            }
        };

        task.setOnSucceeded(e -> {
            List<NewsItem> items = task.getValue();
            container.getChildren().clear();

            if (items.isEmpty()) {
                Label warn = new Label("⚠  No news available. Check internet connection.");
                warn.setStyle("-fx-text-fill: #f59e0b; -fx-font-size: 13px; -fx-font-family: 'Segoe UI';");
                container.getChildren().add(warn);
            } else {
                for (NewsItem item : items) {
                    container.getChildren().add(newsCard(item));
                }
            }

            statusLbl.setText("🟢 LIVE  •  " + items.size() + " headlines  •  Updated "
                              + LocalTime.now().format(TIME_FMT));
            statusLbl.setStyle("-fx-text-fill: #10b981; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
        });

        task.setOnFailed(e -> {
            container.getChildren().setAll(errorPlaceholder());
            statusLbl.setText("⚠  RSS feed unavailable. Try refreshing.");
            statusLbl.setStyle("-fx-text-fill: #f59e0b; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
        });

        Thread t = new Thread(task, "NewsFetcher");
        t.setDaemon(true);
        t.start();
    }

    // ── News article card ─────────────────────────────────────────────────────
    private static HBox newsCard(NewsItem item) {
        HBox card = new HBox(16);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(16, 18, 16, 18));
        card.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 12; " +
                      "-fx-cursor: hand;");

        // Hover effect
        card.setOnMouseEntered(e ->
            card.setStyle("-fx-background-color: #263244; -fx-background-radius: 12; -fx-cursor: hand;"));
        card.setOnMouseExited(e ->
            card.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 12; -fx-cursor: hand;"));

        // Left: source dot
        String clr = sourceColor(item.source);
        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + clr + "; -fx-font-size: 20px;");
        dot.setMinWidth(20);

        // Center: title + source + date
        VBox content = new VBox(5);
        HBox.setHgrow(content, Priority.ALWAYS);

        Label headlineLabel = new Label(item.title);
        headlineLabel.setStyle("-fx-text-fill: #f1f5f9; -fx-font-size: 13px; " +
                               "-fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        headlineLabel.setWrapText(true);

        HBox meta = new HBox(10);
        meta.setAlignment(Pos.CENTER_LEFT);

        Label srcBadge = new Label(item.source);
        srcBadge.setStyle("-fx-background-color: " + clr + "22; -fx-text-fill: " + clr + "; " +
                          "-fx-font-size: 9px; -fx-font-family: 'Segoe UI'; " +
                          "-fx-background-radius: 4; -fx-padding: 2 8 2 8;");

        Label dateLabel = new Label(item.pubDate.isEmpty() ? "Recent" : item.pubDate);
        dateLabel.setStyle("-fx-text-fill: #4b5563; -fx-font-size: 10px; -fx-font-family: 'Segoe UI';");

        meta.getChildren().addAll(srcBadge, dateLabel);
        content.getChildren().addAll(headlineLabel, meta);

        // Right: arrow
        Label arrow = new Label("›");
        arrow.setStyle("-fx-text-fill: #374151; -fx-font-size: 20px;");

        card.getChildren().addAll(dot, content, arrow);
        return card;
    }

    // ── Placeholders ──────────────────────────────────────────────────────────
    private static HBox loadingPlaceholder() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(30));
        ProgressIndicator pi = new ProgressIndicator();
        pi.setPrefSize(28, 28);
        pi.setStyle("-fx-accent: #3b82f6;");
        Label l = new Label("Fetching latest financial news from RSS feeds...");
        l.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13px; -fx-font-family: 'Segoe UI';");
        row.getChildren().addAll(pi, l);
        return row;
    }

    private static VBox errorPlaceholder() {
        VBox box = new VBox(8);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(20));
        Label icon = new Label("⚠");
        icon.setStyle("-fx-font-size: 28px; -fx-text-fill: #f59e0b;");
        Label msg = new Label("Could not connect to news feeds.");
        msg.setStyle("-fx-text-fill: #f59e0b; -fx-font-size: 13px; -fx-font-family: 'Segoe UI';");
        Label hint = new Label("Check your internet connection and try refreshing.");
        hint.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
        box.getChildren().addAll(icon, msg, hint);
        return box;
    }
}
