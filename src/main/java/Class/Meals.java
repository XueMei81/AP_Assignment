package Class;

import java.time.LocalDateTime;

// Class that keeps each food's information
public class Meals {
    //initialize the variables
    private String foodName;
    private double protein;
    private double carbs;
    private double fat;
    private double calories;
    private double portionSize;

    //constructor
    public Meals (String fn, double pr, double ca, double f, double c, double p){
        foodName = fn;
        protein = pr;
        carbs = ca;
        fat = f;
        calories = c;
        portionSize = p;
    }
    public String toString() {
        return foodName; // Return the food name as the string representation
    }

    //setter
    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }
    public void setProtein(double protein) {
        this.protein = protein;
    }
    public void setCarbs(double carbs) {
        this.carbs = carbs;
    }
    public void setFat(double fat) {
        this.fat = fat;
    }
    public void setCalories(double calories) {
        this.calories = calories;
    }
    public void setPortionSize(double portionSize) {
        this.portionSize = portionSize;
    }

    //getter
    public String getFoodName() {
        return foodName;
    }
    public double getProtein() {
        return protein;
    }
    public double getCarbs() {
        return carbs;
    }
    public double getFat() {
        return fat;
    }
    public double getCalories() {
        return calories;
    }

    public double getPortionSize() {
        return portionSize;
    }
}
