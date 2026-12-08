package com.example.mobileexpensetracker.network;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class FrankfurterApiClient {
    public String date;

    private String getResponseAsString(String url) throws IOException {
        HttpURLConnection connect = (HttpURLConnection) new URL(url).openConnection();
        try {
            connect.setRequestMethod("GET");
            connect.setRequestProperty("Accept", "application/json");
            connect.setConnectTimeout(6000);
            connect.setReadTimeout(6000);

            int responseCode = connect.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                throw new IOException("Trouble with code response: " + responseCode);
            }

            StringBuilder responseBuilder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connect.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    responseBuilder.append(line);
                }
            }
            return responseBuilder.toString();
        } finally {
            connect.disconnect();
        }
    }

    public Map<String, Double> getExchangeRate(String baseCurrency) throws IOException, JSONException {
        String fromCurrencyEncoded = URLEncoder.encode(baseCurrency, "UTF-8");
        String apiAddress = "https://api.frankfurter.dev/v2/rates?base=" + fromCurrencyEncoded.toLowerCase() + "&quotes=pln,usd,eur,chf,gbp,cad";

        String jsonText = getResponseAsString(apiAddress);
        JSONArray jsonData = new JSONArray(jsonText);

        Map<String, Double> ratesMap = new HashMap<>();

        for (int i = 0; i < jsonData.length(); i++) {
            JSONObject item = jsonData.getJSONObject(i);
            this.date = item.getString("date");
            String quote = item.getString("quote");
            double rate = item.getDouble("rate");
            ratesMap.put(quote.toUpperCase(), rate);
        }

        return ratesMap;
    }
}
