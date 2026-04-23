package com.javapbl.ui;

import com.javapbl.controller.RiskAnalyzerController;
import com.javapbl.model.RiskResult;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

/**
 * UI: Risk Analyzer Screen.
 *
 * Provides a form for:
 *   • Annual Income
 *   • Loan Amount
 *   • Credit Score
 *   • Market Volatility (slider)
 *
 * Calculates and displays the risk score with a color-coded card,
 * score breakdown, and a personalized recommendation.
 */
public class RiskAnalyzerScreen {

    private static final RiskAnalyzerController ctrl = new RiskAnalyzerController();

    // Common label style
    private static final String FIELD_LABEL =
        "-fx-text-fill: #9ca3af; -fx-font-size: 11px; -fx-font-family: 'Segoe UI';";

    // ── Screen builder ────────────────────────────────────────────────────────
    public static Node build() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0a0e1a; -fx-background-color: #0a0e1a; -fx-border-color: transparent;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox page = new VBox(28);
        page.setPadding(new Insets(34, 36, 34, 36));
        page.setStyle("-fx-background-color: #0a0e1a;");

        // ── Page header ───────────────────────────────────────────────────────
        VBox header = new VBox(4);
        Label pageTitle = new Label("Risk Analyzer");
        pageTitle.setStyle(
            "-fx-font-size: 26px; -fx-font-weight: bold; " +
            "-fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");
        Label pageSub = new Label(
            "Enter your financial details to calculate your personal risk score.");
        pageSub.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280; -fx-font-family: 'Segoe UI';");
        header.getChildren().addAll(pageTitle, pageSub);

        // ── Main content (form + result side by side) ─────────────────────────
        HBox mainRow = new HBox(24);

        // ── Input form card ───────────────────────────────────────────────────
        VBox formCard = buildFormCard(mainRow);
        formCard.setPrefWidth(430);
        formCard.setMaxWidth(460);

        // ── Result card (initially hidden) ───────────────────────────────────
        VBox resultCard = new VBox(18);
        resultCard.setPadding(new Insets(28));
        resultCard.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 14;");
        resultCard.setVisible(false);
        resultCard.setOpacity(0);
        HBox.setHgrow(resultCard, Priority.ALWAYS);

        // Pass resultCard to formCard so the button can update it
        mainRow.getChildren().addAll(formCard, resultCard);

        page.getChildren().addAll(header, mainRow);
        scroll.setContent(page);
        return scroll;
    }

    // ── Form card ─────────────────────────────────────────────────────────────
    private static VBox buildFormCard(HBox parentRow) {
        VBox card = new VBox(20);
        card.setPadding(new Insets(28));
        card.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 14;");

        Label cardTitle = new Label("Financial Input Parameters");
        cardTitle.setStyle(
            "-fx-font-size: 16px; -fx-font-weight: bold; " +
            "-fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");

        // ── Fields ────────────────────────────────────────────────────────────
        TextField incomeField   = styledField("e.g.  850000");
        TextField loanField     = styledField("e.g.  200000");
        TextField creditField   = styledField("300 – 900");

        // Volatility slider
        Slider volSlider = new Slider(0, 1, 0.35);
        volSlider.setStyle("-fx-accent: #3b82f6;");
        Label volValue = new Label("0.35");
        volValue.setStyle(
            "-fx-text-fill: #3b82f6; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-min-width: 36;");
        volSlider.valueProperty().addListener((obs, o, n) ->
            volValue.setText(String.format("%.2f", n.doubleValue())));

        // ── Error label ───────────────────────────────────────────────────────
        Label errorLbl = new Label();
        errorLbl.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 12px; -fx-font-family: 'Segoe UI';");
        errorLbl.setWrapText(true);
        errorLbl.setVisible(false);

        // ── Preset quick-fill buttons ─────────────────────────────────────────
        HBox presets = buildPresets(incomeField, loanField, creditField, volSlider);

        // ── Calculate button ──────────────────────────────────────────────────
        Button calcBtn = new Button("  Calculate Risk Score  ");
        calcBtn.setMaxWidth(Double.MAX_VALUE);
        calcBtn.setStyle(
            "-fx-background-color: #3b82f6; -fx-text-fill: white; " +
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; " +
            "-fx-background-radius: 10; -fx-cursor: hand; -fx-padding: 13 0 13 0;");

        // Hover effect
        calcBtn.setOnMouseEntered(e ->
            calcBtn.setStyle(calcBtn.getStyle().replace("#3b82f6", "#2563eb")));
        calcBtn.setOnMouseExited(e ->
            calcBtn.setStyle(calcBtn.getStyle().replace("#2563eb", "#3b82f6")));

        // ── Action ───────────────────────────────────────────────────────────
        calcBtn.setOnAction(e -> {
            errorLbl.setVisible(false);

            String err = ctrl.validate(
                incomeField.getText(), loanField.getText(), creditField.getText());

            if (err != null) {
                errorLbl.setText("⚠  " + err);
                errorLbl.setVisible(true);
                shake(calcBtn);
                return;
            }

            double income     = Double.parseDouble(incomeField.getText().trim());
            double loan       = Double.parseDouble(loanField.getText().trim());
            int    credit     = Integer.parseInt(creditField.getText().trim());
            double volatility = volSlider.getValue();

            RiskResult result = ctrl.calculate(income, loan, credit, volatility);

            // Get result card (second child of parentRow)
            VBox resultCard = (VBox) parentRow.getChildren().get(1);
            populateResult(resultCard, result);
            resultCard.setVisible(true);
            fadeIn(resultCard);
        });

        card.getChildren().addAll(
            cardTitle,
            new Label("Quick Fill:") {{ setStyle(FIELD_LABEL); }},
            presets,
            fieldGroup("💵  Annual Income (₹)",   incomeField),
            fieldGroup("🏦  Loan Amount (₹)",      loanField),
            fieldGroup("📊  Credit Score",          creditField),
            sliderGroup("📉  Market Volatility",    volSlider, volValue),
            errorLbl,
            calcBtn
        );

        return card;
    }

    /** Preset quick-fill buttons for demo profiles. */
    private static HBox buildPresets(TextField income, TextField loan,
                                     TextField credit, Slider vol) {
        HBox row = new HBox(8);

        row.getChildren().addAll(
            presetBtn("✅ Low Risk", income, loan, credit, vol,
                      "850000", "200000", "780", 0.30),
            presetBtn("⚠️ Medium", income, loan, credit, vol,
                      "700000", "500000", "650", 0.55),
            presetBtn("🚨 High Risk", income, loan, credit, vol,
                      "400000", "900000", "400", 0.80)
        );
        return row;
    }

    private static Button presetBtn(String label, TextField income, TextField loan,
                                    TextField credit, Slider vol,
                                    String inc, String ln, String cr, double v) {
        Button btn = new Button(label);
        btn.setStyle(
            "-fx-background-color: #111827; -fx-text-fill: #9ca3af; " +
            "-fx-font-size: 10px; -fx-font-family: 'Segoe UI'; " +
            "-fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 6 10 6 10;");
        btn.setOnAction(e -> {
            income.setText(inc);
            loan.setText(ln);
            credit.setText(cr);
            vol.setValue(v);
        });
        return btn;
    }

    // ── Result card population ────────────────────────────────────────────────
    private static void populateResult(VBox card, RiskResult result) {
        card.getChildren().clear();

        String color = DashboardScreen.riskColor(result.getCategory());

        Label cardTitle = new Label("Risk Analysis Result");
        cardTitle.setStyle(
            "-fx-font-size: 16px; -fx-font-weight: bold; " +
            "-fx-text-fill: #f9fafb; -fx-font-family: 'Segoe UI';");

        // ── Score hero ────────────────────────────────────────────────────────
        VBox hero = new VBox(10);
        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(28, 16, 28, 16));
        hero.setStyle(
            "-fx-background-color: " + color + "18; " +
            "-fx-background-radius: 14; " +
            "-fx-border-color: " + color + "55; " +
            "-fx-border-radius: 14; -fx-border-width: 2;");

        Label scoreNum = new Label(String.format("%.1f", result.getRiskScore()));
        scoreNum.setStyle(
            "-fx-font-size: 60px; -fx-font-weight: bold; " +
            "-fx-text-fill: " + color + "; -fx-font-family: 'Segoe UI';");

        Label scoreOf = new Label("out of 100  —  RISK SCORE");
        scoreOf.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280; -fx-font-family: 'Segoe UI';");

        Label badge = new Label(result.getCategory().toUpperCase());
        badge.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; " +
            "-fx-text-fill: " + color + "; " +
            "-fx-background-color: " + color + "33; " +
            "-fx-background-radius: 20; -fx-padding: 5 20 5 20;");

        hero.getChildren().addAll(scoreNum, scoreOf, badge);
        scaleIn(hero);

        // ── Score breakdown ───────────────────────────────────────────────────
        VBox breakdown = new VBox(10);
        breakdown.setPadding(new Insets(16));
        breakdown.setStyle("-fx-background-color: #111827; -fx-background-radius: 10;");

        Label bTitle = new Label("Formula Components");
        bTitle.setStyle(
            "-fx-text-fill: #9ca3af; -fx-font-size: 11px; " +
            "-fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        breakdown.getChildren().add(bTitle);

        breakdown.getChildren().addAll(
            bItem("Debt-to-Income",    "(loanAmount ÷ income) × 30",            "#3b82f6"),
            bItem("Credit Score",      "(100 − normalizedCredit) × 0.4",        "#8b5cf6"),
            bItem("Market Volatility", "marketVolatility × 20",                 "#f59e0b")
        );

        // ── Recommendation ────────────────────────────────────────────────────
        VBox recBox = new VBox(8);
        recBox.setPadding(new Insets(16));
        recBox.setStyle("-fx-background-color: #111827; -fx-background-radius: 10;");

        Label rTitle = new Label("💡  Recommendation");
        rTitle.setStyle(
            "-fx-text-fill: #9ca3af; -fx-font-size: 11px; " +
            "-fx-font-weight: bold; -fx-font-family: 'Segoe UI';");

        Label rText = new Label(result.getRecommendation());
        rText.setStyle("-fx-text-fill: #d1d5db; -fx-font-size: 12px; -fx-font-family: 'Segoe UI';");
        rText.setWrapText(true);

        recBox.getChildren().addAll(rTitle, rText);

        card.getChildren().addAll(cardTitle, hero, breakdown, recBox);
    }

    /** Single breakdown formula item row. */
    private static HBox bItem(String name, String formula, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 14px;");

        VBox info = new VBox(2);
        Label lName = new Label(name);
        lName.setStyle(
            "-fx-text-fill: #e5e7eb; -fx-font-size: 11px; " +
            "-fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        Label lFml = new Label(formula);
        lFml.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 10px; -fx-font-family: 'Segoe UI';");
        info.getChildren().addAll(lName, lFml);

        row.getChildren().addAll(dot, info);
        return row;
    }

    // ── Form helpers ──────────────────────────────────────────────────────────

    private static TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(
            "-fx-background-color: #111827; -fx-text-fill: #f9fafb; " +
            "-fx-prompt-text-fill: #374151; -fx-background-radius: 8; " +
            "-fx-padding: 11; -fx-font-size: 13px; -fx-font-family: 'Segoe UI'; " +
            "-fx-border-color: #374151; -fx-border-radius: 8;");
        return tf;
    }

    private static VBox fieldGroup(String label, TextField field) {
        VBox g = new VBox(6);
        Label lbl = new Label(label);
        lbl.setStyle(FIELD_LABEL);
        g.getChildren().addAll(lbl, field);
        return g;
    }

    private static VBox sliderGroup(String label, Slider slider, Label valueLabel) {
        VBox g = new VBox(6);

        Label lbl = new Label(label);
        lbl.setStyle(FIELD_LABEL);

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        slider.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(slider, Priority.ALWAYS);
        row.getChildren().addAll(slider, valueLabel);

        Label hint = new Label("0.0 = Calm market   |   1.0 = Extreme volatility");
        hint.setStyle("-fx-text-fill: #374151; -fx-font-size: 9px; -fx-font-family: 'Segoe UI';");

        g.getChildren().addAll(lbl, row, hint);
        return g;
    }

    // ── Animation helpers ─────────────────────────────────────────────────────

    /** Fade a node in over 350 ms. */
    private static void fadeIn(Node node) {
        FadeTransition ft = new FadeTransition(Duration.millis(350), node);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    /** Scale-in animation for the score hero section. */
    private static void scaleIn(Node node) {
        ScaleTransition st = new ScaleTransition(Duration.millis(350), node);
        st.setFromX(0.85);
        st.setFromY(0.85);
        st.setToX(1.0);
        st.setToY(1.0);
        st.play();
    }

    /** Brief shake animation for the button on validation error. */
    private static void shake(Node node) {
        double origX = node.getTranslateX();
        javafx.animation.Timeline tl = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(Duration.millis(0),   new javafx.animation.KeyValue(node.translateXProperty(), origX)),
            new javafx.animation.KeyFrame(Duration.millis(60),  new javafx.animation.KeyValue(node.translateXProperty(), origX - 8)),
            new javafx.animation.KeyFrame(Duration.millis(120), new javafx.animation.KeyValue(node.translateXProperty(), origX + 8)),
            new javafx.animation.KeyFrame(Duration.millis(180), new javafx.animation.KeyValue(node.translateXProperty(), origX - 5)),
            new javafx.animation.KeyFrame(Duration.millis(240), new javafx.animation.KeyValue(node.translateXProperty(), origX))
        );
        tl.play();
    }
}
