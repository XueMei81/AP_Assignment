package Class;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

//Class to get the food's macronutrients information from Nutritionix api
public class FoodAPI {
    private static final String API_URL = "https://trackapi.nutritionix.com/v2/natural/nutrients";
    private static final String APP_ID = "c81c5453";
    private static final String APP_KEY = "2b50bd87ba8b826b5505e8b772d50878";

    // Method that fetches nutritional data for a given food name and portion size.
    public Meals getFoodData(String foodName, double portionSize) throws Exception {
        // Construct the request payload
        String payload = "{\"query\": \"" + foodName + "\", \"num_servings\": 1}";


        // Create a connection to the Nutritionix API
        URL url = new URL(API_URL);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("x-app-id", APP_ID);
        connection.setRequestProperty("x-app-key", APP_KEY);
        connection.setDoOutput(true);

        // Send the payload
        try (OutputStream os = connection.getOutputStream()) {
            ((java.io.OutputStream) os).write(payload.getBytes("utf-8"));
        }

        // Read the response
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"))) {
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
        }

        // Parse the response using Jackson's ObjectMapper
        ObjectMapper mapper = new ObjectMapper();
        JsonNode rootNode = mapper.readTree(response.toString());

        // Extract the first food item
        JsonNode food = rootNode.path("foods").get(0);

        // Extract the nutritional values and serving size
        double apiServingSize = food.path("serving_weight_grams").asDouble();

        // Calculate scaling factor
        double scalingFactor = portionSize / apiServingSize;

        String foodNameFromApi = food.path("food_name").asText();
        // Create a DecimalFormat instance to format the values to 2 decimal places
        DecimalFormat df = new DecimalFormat("#.00");

        double protein = Double.parseDouble(df.format(food.path("nf_protein").asDouble() * scalingFactor));
        double carbs = Double.parseDouble(df.format(food.path("nf_total_carbohydrate").asDouble() * scalingFactor));
        double fat = Double.parseDouble(df.format(food.path("nf_total_fat").asDouble() * scalingFactor));
        double calories = Double.parseDouble(df.format(food.path("nf_calories").asDouble() * scalingFactor));

        return new Meals(foodNameFromApi, protein, carbs, fat, calories, portionSize);
    }
}
