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

public class FrankfurterApiClient {
    public double rate;
    public String date;

    private static String getResponseAsString(String url) throws IOException {
        HttpURLConnection connect = (HttpURLConnection) new URL(url).openConnection();

        try {
            connect.setRequestMethod("GET");
            connect.setRequestProperty("Accept", "application/json");
            connect.setConnectTimeout(6000);
            connect.setReadTimeout(6000);

            int responseCode = connect.getResponseCode(); // 1xx-5xx

            if(responseCode < 200 || responseCode >= 300) {
                throw new IOException("Trouble with code response: "+responseCode);
            }

            StringBuilder responseBuilder = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connect.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        responseBuilder.append(line);
                    }
                }

                return responseBuilder.toString();

        }finally {
            connect.disconnect();
        }
    }
    //website: https://frankfurter.dev/
    public static void getExchangeRate(String baseCurrency) throws IOException, JSONException {
        String fromCurrencyEncoded = URLEncoder.encode(baseCurrency, "UTF-8");


        String apiAddress = "https://api.frankfurter.dev/v2/rates?base=" + fromCurrencyEncoded.toLowerCase();
        System.out.println(apiAddress);
        String jsonText = getResponseAsString(apiAddress);
        //{"date":"2026-12-07","base":"EUR","quote":"USD","rate":1.0833}
        System.out.println(jsonText);



    }
}
