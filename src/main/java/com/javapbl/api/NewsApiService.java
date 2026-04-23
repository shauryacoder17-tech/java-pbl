package com.javapbl.api;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/**
 * API Service: Fetches live financial news headlines from RSS feeds.
 *
 * RSS Sources (no API key required):
 *  - Economic Times Markets RSS
 *  - Moneycontrol Markets RSS
 *  - Yahoo Finance RSS (fallback)
 *
 * Uses Java's built-in XML parser — no extra library needed.
 */
public class NewsApiService {

    private static final int TIMEOUT_MS  = 8_000;
    private static final int MAX_ITEMS   = 12;

    // RSS feed URLs — all free, no authentication
    private static final String[] FEEDS = {
        "https://economictimes.indiatimes.com/markets/stocks/rss.cms",
        "https://www.moneycontrol.com/rss/marketreports.xml",
        "https://feeds.finance.yahoo.com/rss/2.0/headline?s=^NSEI&region=IN&lang=en-IN"
    };

    /**
     * Represents a single news headline.
     */
    public static class NewsItem {
        public final String title;
        public final String source;
        public final String pubDate;
        public final String link;

        public NewsItem(String title, String source, String pubDate, String link) {
            this.title   = title;
            this.source  = source;
            this.pubDate = pubDate;
            this.link    = link;
        }
    }

    /**
     * Fetches news headlines from all configured RSS feeds.
     * Returns up to {@value #MAX_ITEMS} items total.
     *
     * @return List of {@link NewsItem}. Empty list on all-feed failure.
     */
    public List<NewsItem> fetchHeadlines() {
        List<NewsItem> allItems = new ArrayList<>();

        String[] sources = {"Economic Times", "Moneycontrol", "Yahoo Finance"};
        for (int i = 0; i < FEEDS.length && allItems.size() < MAX_ITEMS; i++) {
            try {
                List<NewsItem> items = parseFeed(FEEDS[i], sources[i]);
                int take = Math.min(items.size(), MAX_ITEMS - allItems.size());
                allItems.addAll(items.subList(0, take));
                System.out.printf("[News] %s: %d headlines%n", sources[i], items.size());
            } catch (Exception e) {
                System.err.println("[News] Feed error (" + sources[i] + "): " + e.getMessage());
            }
        }

        return allItems;
    }

    // ── RSS parser ────────────────────────────────────────────────────────────

    private List<NewsItem> parseFeed(String feedUrl, String sourceName) throws Exception {
        URL url = new URL(feedUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);

        if (conn.getResponseCode() != 200)
            throw new RuntimeException("HTTP " + conn.getResponseCode());

        InputStream is = conn.getInputStream();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(is);
        conn.disconnect();

        List<NewsItem> items = new ArrayList<>();
        NodeList itemNodes = doc.getElementsByTagName("item");

        for (int i = 0; i < itemNodes.getLength(); i++) {
            Element item = (Element) itemNodes.item(i);
            String title   = getText(item, "title");
            String pubDate = getText(item, "pubDate");
            String link    = getText(item, "link");

            if (title != null && !title.isEmpty()) {
                // Clean HTML entities
                title = title.replace("&amp;", "&")
                             .replace("&lt;", "<")
                             .replace("&gt;", ">")
                             .replace("&#39;", "'")
                             .replace("&quot;", "\"");
                // Trim date to just date portion
                if (pubDate != null && pubDate.length() > 16)
                    pubDate = pubDate.substring(0, 16);

                items.add(new NewsItem(title, sourceName,
                    pubDate != null ? pubDate : "", link != null ? link : ""));
            }
        }
        return items;
    }

    private String getText(Element el, String tag) {
        NodeList nodes = el.getElementsByTagName(tag);
        if (nodes.getLength() > 0) {
            Node n = nodes.item(0);
            return n.getTextContent().trim();
        }
        return null;
    }
}
