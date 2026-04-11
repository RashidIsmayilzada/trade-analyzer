package com.rashid;

import com.google.gson.JsonObject;
import org.jfree.chart.JFreeChart;

import java.util.Map;

public class App
{
    public static void main( String[] args ) throws Exception {
        StockDataFetcher fetcher = new StockDataFetcher();
        String[] stockSymbols = {"AAPL", "GOOGL", "MSFT"};

        for(String stockSymbol : stockSymbols) {
            JsonObject stockData = fetcher.fetchStockData(stockSymbol);
            if (stockData != null) {
                Map<String, Double> closingPrices = fetcher.extractClosingPrices(stockData);
                fetcher.computeStatistics(closingPrices);
                JFreeChart chart = fetcher.createChart(closingPrices);
                ChartDisplay.displayChart(chart);
            } else {
                System.out.println("Failed to fetch stock data.");
            }
        }

    }
}
