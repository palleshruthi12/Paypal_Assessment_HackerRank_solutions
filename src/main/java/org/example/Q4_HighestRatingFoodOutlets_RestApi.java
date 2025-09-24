package org.example;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class Q4_HighestRatingFoodOutlets_RestApi {

    public static List<String> getTopRatedFoodOutlets(String city) throws Exception {
        int page = 1;
        int totalPages = 1;
        double maxRating = 0.0;
        List<String> result = new ArrayList<>();

        // Loop through all pages
        while (page <= totalPages) {
            String urlString = "https://jsonmock.hackerrank.com/api/food_outlets?city="
                    + city + "&page=" + page;
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();

            JSONObject json = new JSONObject(response.toString());
            totalPages = json.getInt("total_pages");  // know how many pages exist
            JSONArray data = json.getJSONArray("data");

            for (int i = 0; i < data.length(); i++) {
                JSONObject outlet = data.getJSONObject(i);
                JSONObject ratingObj = outlet.getJSONObject("user_rating");

                double rating = ratingObj.getDouble("average_rating");
                String name = outlet.getString("name");

                if (rating > maxRating) {
                    maxRating = rating;
                    result.clear();
                    result.add(name);
                } else if (rating == maxRating) {
                    result.add(name);
                }
            }

            page++;
        }

        return result;
    }

    public static void main(String[] args) throws Exception {
        List<String> outlets = getTopRatedFoodOutlets("Seattle");
        for (String outlet : outlets) {
            System.out.println(outlet);
        }
    }
}
