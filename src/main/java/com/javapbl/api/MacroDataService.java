package com.javapbl.api;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API Service: Fetches live macroeconomic indicators.
 *
 * Sources:
 *  - Nifty 50       → Yahoo Finance (^NSEI)
 *  - BSE Sensex     → Yahoo Finance (^BSESN)
 *  - India VIX      → Yahoo Finance (^INDIAVIX)
 *  - Gold (INR/g)   → Yahoo Finance (GC=F) converted via USD/INR rate
 *  - USD/INR        → Yahoo Finance (USDINR=X)
 *  - Bitcoin        → CoinGecko
 *
 * All prices returned in INR where applicable.
 */
public class MacroDataService {

    private final StockApiService  stockApi  = new StockApiService();
    private final CryptoApiService cryptoApi = new CryptoApiService();

    /**
     * Fetches live macro indicators.
     * @return Map of indicator name → double[]{value, change24hPct}
     */
    public Map<String, double[]> fetchAll() {
        Map<String, double[]> result = new LinkedHashMap<>();

        // ── USD/INR first (needed to convert gold) ────────────────────────────
        double usdInr = 84.0; // fallback
        double[] usdInrData = stockApi.getQuote("USDINR=X");
        if (usdInrData != null) {
            usdInr = usdInrData[0];
            result.put("USD/INR", usdInrData);
        } else {
            result.put("USD/INR", new double[]{usdInr, 0});
        }

        // ── Equity indices ────────────────────────────────────────────────────
        fetchAndPut(result, "Nifty 50",   "^NSEI");
        fetchAndPut(result, "BSE Sensex", "^BSESN");
        fetchAndPut(result, "India VIX",  "^INDIAVIX");

        // ── Gold (USD/troy oz → INR/gram) ─────────────────────────────────────
        double[] goldUsd = stockApi.getQuote("GC=F");
        if (goldUsd != null) {
            double goldInrPerGram = (goldUsd[0] * usdInr) / 31.1035; // troy oz in grams
            result.put("Gold (₹/g)", new double[]{goldInrPerGram, goldUsd[1]});
        } else {
            result.put("Gold (₹/g)", new double[]{0, 0});
        }

        // ── Crypto spot ───────────────────────────────────────────────────────
        Map<String, double[]> crypto = cryptoApi.getPrices("bitcoin", "ethereum");
        result.put("Bitcoin",  crypto.getOrDefault("bitcoin",  new double[]{0, 0}));
        result.put("Ethereum", crypto.getOrDefault("ethereum", new double[]{0, 0}));

        return result;
    }

    private void fetchAndPut(Map<String, double[]> map, String name, String symbol) {
        double[] d = stockApi.getQuote(symbol);
        map.put(name, d != null ? d : new double[]{0, 0});
    }
}
