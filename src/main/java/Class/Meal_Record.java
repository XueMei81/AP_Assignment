package Class;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//Class that keeps the user's meal records
public class Meal_Record {
    private String profileID;
    private LocalDateTime dateTime;
    private List<Meals> foodItems;
    private double totalCalories, totalProtein, totalCarbs, totalFats;

    // Constructor to get the info from api
    public Meal_Record(String profileID, LocalDateTime dateTime, List<String> foodNames, List<Double> portionSize) throws Exception {
        this.profileID = profileID;
        this.dateTime = dateTime;
        this.foodItems = new ArrayList<>();
        this.totalCalories = 0;
        this.totalProtein = 0;
        this.totalCarbs = 0;
        this.totalFats = 0;

        // Fetch food data from API and add to foodItems list
        fetchAndCalculateMacronutrients(foodNames, portionSize);
    }

    // Constructor to read from file
    public Meal_Record(String profileID, LocalDateTime dateTime, double totalProtein, double totalCarbs, double totalFats, List<Meals> foodItems) {
        this.profileID = profileID;
        this.dateTime = dateTime;
        this.totalProtein = totalProtein;
        this.totalCarbs = totalCarbs;
        this.totalFats = totalFats;
        this.foodItems = foodItems;

        // Calculate total calories from the food items
        this.totalCalories = 0;
        for (Meals meal : foodItems) {
            this.totalCalories += meal.getCalories();
        }
    }

    // Getters
    public String getProfile(){
        return profileID;
    }
    public LocalDateTime getDateTime() {
        return dateTime;
    }
    public List<Meals> getFoodItems() {
        return foodItems;
    }
    public double getTotalCalories() {
        return totalCalories;
    }
    public double getTotalProtein() {
        return totalProtein;
    }
    public double getTotalCarbs() {
        return totalCarbs;
    }
    public double getTotalFats() {
        return totalFats;
    }
    //setter
    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public void setTotalProtein(double totalProtein) {
        this.totalProtein = totalProtein;
    }

    public void setTotalFats(double totalFats) {
        this.totalFats = totalFats;
    }

    public void setTotalCarbs(double totalCarbs) {
        this.totalCarbs = totalCarbs;
    }

    public void setTotalCalories(double totalCalories) {
        this.totalCalories = totalCalories;
    }

    // Modified method to accept both food names and portion sizes
    public void fetchAndCalculateMacronutrients(List<String> foodNames, List<Double> portionSizes) throws Exception {
        FoodAPI foodAPI = new FoodAPI();

        for (int i = 0; i < foodNames.size(); i++) {
            String foodName = foodNames.get(i);
            double portionSize = portionSizes.get(i);
            Meals food = foodAPI.getFoodData(foodName, portionSize);
            foodItems.add(food);

            // Update totals dynamically
            totalCalories += food.getCalories();
            totalProtein += food.getProtein();
            totalCarbs += food.getCarbs();
            totalFats += food.getFat();
        }
    }

}
