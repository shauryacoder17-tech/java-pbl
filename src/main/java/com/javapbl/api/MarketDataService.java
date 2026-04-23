package com.javapbl.api;

import com.javapbl.model.Investment;
import com.javapbl.model.LiveInvestment;

import java.util.*;

/**
 * API Service: Orchestrates live market data fetching for a portfolio.
 *
 * Batches all crypto requests into a single CoinGecko call for efficiency,
 * then fetches individual stock/index quotes from Yahoo Finance.
 * Also fetches India VIX for a live market volatility reading.
 *
 * Thread safety: this class is stateless and safe for concurrent use.
 */
public class MarketDataService {

    private final CryptoApiService cryptoApi = new CryptoApiService();
    private final StockApiService  stockApi  = new StockApiService();

    private static final double VIX_SCALE    = 40.0;  // Normalize VIX (0-40) → (0-1)
    private static final double VIX_FALLBACK = 0.35;  // Used if India VIX is unavailable

    /**
     * Enriches each Investment with live market pricing.
     *
     * Optimized batching:
     *  - All crypto IDs are fetched in ONE CoinGecko call.
     *  - Stocks/indexes are fetched individually from Yahoo Finance.
     *  - Bonds and "none" type assets keep purchase-price as current value.
     *
     * @param investments List of investments from the database
     * @return List of {@link LiveInvestment} with populated live data
     */
    public List<LiveInvestment> enrichWithLiveData(List<Investment> investments) {
        // Collect all unique crypto IDs for batch request
        List<String> cryptoIds = new ArrayList<>();
        for (Investment inv : investments) {
            if ("crypto".equals(inv.getApiType()) && inv.getSymbol() != null) {
                if (!cryptoIds.contains(inv.getSymbol()))
                    cryptoIds.add(inv.getSymbol());
            }
        }

        // Single CoinGecko batch call for all crypto
        Map<String, double[]> cryptoPrices = cryptoIds.isEmpty()
            ? Collections.emptyMap()
            : cryptoApi.getPrices(cryptoIds.toArray(new String[0]));

        // Build LiveInvestment objects
        List<LiveInvestment> result = new ArrayList<>();
        for (Investment inv : investments) {
            LiveInvestment live = new LiveInvestment(inv);
            String type   = inv.getApiType();
            String symbol = inv.getSymbol();

            if ("crypto".equals(type) && symbol != null
                    && cryptoPrices.containsKey(symbol)) {
                // Apply batched crypto price
                double[] data = cryptoPrices.get(symbol);
                live.applyLivePrice(data[0], data[1]);

            } else if (("stock".equals(type) || "index".equals(type))
                        && symbol != null) {
                // Individual Yahoo Finance call
                double[] data = stockApi.getQuote(symbol);
                if (data != null) live.applyLivePrice(data[0], data[1]);
            }
            // "none" (e.g. bonds) stays at purchase value — no API needed

            result.add(live);
        }
        return result;
    }

    /**
     * Fetches India VIX from Yahoo Finance and converts to a 0–1 volatility scale.
     * Falls back to 0.35 if the API is unavailable.
     *
     * India VIX reference:
     *   < 15  → low  volatility  → ~0.0–0.37
     *   15–25 → moderate         → ~0.37–0.62
     *   > 25  → high volatility  → ~0.62–1.0
     *
     * @return market volatility in [0.0, 1.0]
     */
    public double fetchMarketVolatility() {
        try {
            double[] vix = stockApi.getQuote("^INDIAVIX");
            if (vix != null && vix[0] > 0) {
                double normalized = Math.min(1.0, vix[0] / VIX_SCALE);
                System.out.printf("[VIX] India VIX = %.2f  →  volatility = %.3f%n",
                                  vix[0], normalized);
                return normalized;
            }
        } catch (Exception e) {
            System.err.println("[VIX] Fetch failed: " + e.getMessage());
        }
        System.out.println("[VIX] Using fallback volatility: " + VIX_FALLBACK);
        return VIX_FALLBACK;
    }
}
