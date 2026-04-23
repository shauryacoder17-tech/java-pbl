package com.javapbl.api;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * API Service: Fetches live cryptocurrency prices from the CoinGecko API.
 *
 * Endpoint: GET https://api.coingecko.com/api/v3/simple/price
 * No API key required. Rate limit: ~30 calls/min on free tier.
 *
 * Usage:
 *   Map<String, double[]> prices = new CryptoApiService().getPrices("bitcoin","ethereum");
 *   double btcPriceInr   = prices.get("bitcoin")[0];
 *   double btcChange24h  = prices.get("bitcoin")[1];
 */
public class CryptoApiService {

    private static final String BASE_URL =
        "https://api.coingecko.com/api/v3/simple/price";
    private static final int TIMEOUT_MS = 8_000;

    /**
     * Fetches INR prices and 24-hour change for given CoinGecko coin IDs.
     *
     * @param coinIds CoinGecko IDs (e.g. "bitcoin", "ethereum", "solana")
     * @return Map of coinId → [priceInr, change24hPct]. Empty map on error.
     */
    public Map<String, double[]> getPrices(String... coinIds) {
        if (coinIds == null || coinIds.length == 0) return Collections.emptyMap();

        String ids    = String.join(",", coinIds);
        String urlStr = BASE_URL
            + "?ids=" + ids
            + "&vs_currencies=inr"
            + "&include_24hr_change=true";

        try {
            String json = fetch(urlStr);
            JSONObject root = new JSONObject(json);

            Map<String, double[]> result = new HashMap<>();
            for (String id : coinIds) {
                if (root.has(id)) {
                    JSONObject coin = root.getJSONObject(id);
                    double price  = coin.optDouble("inr",             0.0);
                    double change = coin.optDouble("inr_24h_change",  0.0);
                    result.put(id, new double[]{price, change});
                    System.out.printf("[CoinGecko] %s = ₹%.2f  (24h: %.2f%%)%n",
                                      id, price, change);
                }
            }
            return result;

        } catch (Exception e) {
            System.err.println("[CoinGecko] API error: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    // ── HTTP helper ───────────────────────────────────────────────────────────

    private String fetch(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);

        int status = conn.getResponseCode();
        if (status != 200) throw new RuntimeException("HTTP " + status + " from CoinGecko");

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        conn.disconnect();
        return sb.toString();
    }
}
