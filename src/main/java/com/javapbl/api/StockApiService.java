package com.javapbl.api;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * API Service: Fetches live stock and index prices from the Yahoo Finance API.
 *
 * Endpoint: GET https://query1.finance.yahoo.com/v8/finance/chart/{symbol}
 * No API key required. Uses the unofficial public chart endpoint.
 *
 * Indian market symbols:
 *   NSE Stocks:  RELIANCE.NS, TCS.NS, INFY.NS, HDFCBANK.NS
 *   Nifty 50:    ^NSEI
 *   India VIX:   ^INDIAVIX
 *
 * Usage:
 *   double[] quote = new StockApiService().getQuote("RELIANCE.NS");
 *   // returns [currentPrice, change24hPct] or null on failure
 */
public class StockApiService {

    private static final String YAHOO_URL =
        "https://query1.finance.yahoo.com/v8/finance/chart/";
    private static final int TIMEOUT_MS = 8_000;

    /**
     * Fetches live price and 24-hour change for a Yahoo Finance symbol.
     *
     * @param symbol Yahoo Finance ticker (e.g. "RELIANCE.NS", "^NSEI")
     * @return double[]{currentPrice, change24hPct}, or null on API failure.
     */
    public double[] getQuote(String symbol) {
        // Encode '^' and '.' safely in the URL path
        String encodedSymbol = symbol.replace("^", "%5E");
        String urlStr = YAHOO_URL + encodedSymbol + "?interval=1d&range=1d";

        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            // Yahoo Finance blocks default Java user-agent; mimic a browser
            conn.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);

            if (conn.getResponseCode() != 200) {
                System.err.println("[Yahoo] HTTP " + conn.getResponseCode()
                    + " for symbol: " + symbol);
                conn.disconnect();
                return null;
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            conn.disconnect();

            // Parse the response
            JSONObject root    = new JSONObject(sb.toString());
            JSONObject chart   = root.optJSONObject("chart");
            if (chart == null) return null;

            JSONArray results = chart.optJSONArray("result");
            if (results == null || results.isEmpty()) return null;

            JSONObject meta = results.getJSONObject(0).optJSONObject("meta");
            if (meta == null) return null;

            double currentPrice = meta.optDouble("regularMarketPrice", 0);
            double prevClose    = meta.optDouble("chartPreviousClose", currentPrice);
            double changePct    = prevClose > 0
                ? ((currentPrice - prevClose) / prevClose) * 100.0
                : 0.0;

            System.out.printf("[Yahoo] %s = ₹%.2f  (24h: %.2f%%)%n",
                              symbol, currentPrice, changePct);
            return new double[]{currentPrice, changePct};

        } catch (Exception e) {
            System.err.println("[Yahoo] Error fetching " + symbol + ": " + e.getMessage());
            return null;
        }
    }
}
