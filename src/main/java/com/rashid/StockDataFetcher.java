package com.rashid;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.io.InputStreamReader;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;

public class StockDataFetcher {
    private static final String API_KEY = "K7ZNA5CLJ7RERDC7";
    private static final String BASE_URL = "https://www.alphavantage.co/query?";

    public JsonObject fetchStockData(String symbol) throws Exception
    {
        String url = BASE_URL + "function=TIME_SERIES_DAILY&symbol=" + symbol + "&apikey=" + API_KEY;

        HttpGet request = new HttpGet(url);

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // use a ResponseHandler to avoid deprecated execute and to handle the response safely
            return httpClient.execute(request, response -> {
                int status = response.getCode();
                if (status >= 200 && status < 300) {
                    if (response.getEntity() == null) {
                        throw new IOException("Empty response entity");
                    }
                    try (InputStreamReader reader = new InputStreamReader(response.getEntity().getContent())) {
                        return JsonParser.parseReader(reader).getAsJsonObject();
                    }
                } else {
                    throw new IOException("Unexpected response status: " + status);
                }
            });
        }
    }

    public Map<String, Double> extractClosingPrices(JsonObject stockData) {
        Map<String, Double> closingPrices = new HashMap<>();

        JsonObject timeSeries = stockData.getAsJsonObject("Time Series (Daily)");
        if (timeSeries != null) {
            for (String date : timeSeries.keySet()) {
                JsonObject dailyData = timeSeries.getAsJsonObject(date);
                double closePrice = dailyData.get("4. close").getAsDouble();
                closingPrices.put(date, closePrice);
            }
        }
        return closingPrices;
    }

    public void computeStatistics(Map<String, Double> closingPrices) {
        double total = 0.0;
        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;

        for (double price : closingPrices.values()) {
            total += price;
            if (price > max) max = price;
            if (price < min) min = price;
        }

        double average = total / closingPrices.size();
        System.out.println(MessageFormat.format("Average Closing Price: {0}, Max Closing Price: {1}, Min Closing Price: {2}", average, max, min));
    }

    public JFreeChart createChart(Map<String, Double> closingPrices) {
        XYSeries series = new XYSeries("Closing Prices");
        int index = 0;

        for (Map.Entry<String, Double> entry : closingPrices.entrySet()) {
            series.add(index++, entry.getValue());
        }

        XYSeriesCollection dataset = new XYSeriesCollection(series);
        return ChartFactory.createXYLineChart(
                "Stock Closing Prices",
                "Days",
                "Price",
                dataset
        );
    }
}
