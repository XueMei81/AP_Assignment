package Controller;

import Model.DataReader;
import Class.UserSession;
import Class.Meal_Record;
import Class.Exercise_Log;
import Class.Body_Stats;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class StatsController {

    @FXML
    public LineChart<String, Number> caloriesConsumedLineChart;

    @FXML
    private LineChart<String, Number> weightLineChart;

    @FXML
    private LineChart<String, Number> bodyFatLineChart;

    @FXML
    private LineChart<String, Number> caloriesLineChart;

    @FXML
    private PieChart mealPieChart;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private ComboBox<String> chartSelector;

    DataReader dataReader = new DataReader();

    @FXML
    public void initialize() {
        // Ensure the user session is loaded before this step
        String profile_id = UserSession.getInstance().getProfile_id();

        // Set default date range to show all data
        startDatePicker.setValue(LocalDate.now().minusMonths(1));  // Default start date (1 month ago)
        endDatePicker.setValue(LocalDate.now());  // Default end date (today)

        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        startDatePicker.setOnAction(event -> filterChartsByDateRange(profile_id));
        endDatePicker.setOnAction(event -> filterChartsByDateRange(profile_id));

        // Set up the ComboBox with chart names
        chartSelector.setItems(FXCollections.observableArrayList(
                "Weight Chart",
                "Body Fat Chart",
                "Calories Burned Chart",
                "Macronutrients Chart",
                "Calories Consumed Chart"
        ));

        // Set default chart to Weight Chart
        chartSelector.getSelectionModel().select("Weight Chart");
        showChart("Weight Chart");

        // Add listener to ComboBox to switch charts
        chartSelector.valueProperty().addListener((observable, oldValue, newValue) -> {
            showChart(newValue);
        });

        ChartsforBodyFat(profile_id,startDate, endDate);
        ChartsforWeight(profile_id,startDate, endDate);
        ChartsforCaloriesBurned(profile_id,startDate, endDate);
        ChartForMeals(profile_id,startDate, endDate);
        ChartsForCaloriesConsumed(profile_id,startDate, endDate);

    }
    // Method to filter all charts by date range
    private void filterChartsByDateRange(String profileID) {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        ChartsforBodyFat(profileID,startDate, endDate);
        ChartsforWeight(profileID,startDate, endDate);
        ChartsforCaloriesBurned(profileID,startDate, endDate);
        ChartForMeals(profileID,startDate, endDate);
        ChartsForCaloriesConsumed(profileID,startDate, endDate);
    }

    // Method to hide all charts and show the selected one
    private void showChart(String chartName) {
        // Hide all charts
        weightLineChart.setVisible(false);
        bodyFatLineChart.setVisible(false);
        caloriesLineChart.setVisible(false);
        mealPieChart.setVisible(false);
        caloriesConsumedLineChart.setVisible(false);

        // Show the selected chart
        switch (chartName) {
            case "Weight Chart":
                weightLineChart.setVisible(true);
                break;
            case "Body Fat Chart":
                bodyFatLineChart.setVisible(true);
                break;
            case "Calories Burned Chart":
                caloriesLineChart.setVisible(true);
                break;
            case "Macronutrients Chart":
                mealPieChart.setVisible(true);
                break;
            case "Calories Consumed Chart":
                caloriesConsumedLineChart.setVisible(true);
                break;
        }
    }


    //Method to plot the weight chart
    public void ChartsforWeight(String profileID, LocalDate startDate, LocalDate endDate) {
        // Retrieve the user's body stats
        List<Body_Stats> userBodyStats = dataReader.readAndGetBodyStatsById(profileID);

        // Clear old x-axis categories
        CategoryAxis xAxis = (CategoryAxis) weightLineChart.getXAxis();
        xAxis.getCategories().clear();

        // Sort the list by dateRecorded
        userBodyStats.sort(Comparator.comparing(Body_Stats::getDateRecorded));

        // Format date for x-axis
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Populate x-axis with all dates in the range
        List<String> newCategories = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            newCategories.add(current.format(dateFormatter));
            current = current.plusDays(1); // Increment by 1 day
        }
        xAxis.setCategories(FXCollections.observableArrayList(newCategories));
        // Create data series for weight and body fat
        XYChart.Series<String, Number> weightSeries = new XYChart.Series<>();
        weightSeries.setName("Weight Over Time");

        // Populate the series with data
        for (Body_Stats stats : userBodyStats) {
            if (stats.getDateRecorded().toLocalDate().isAfter(startDate.minusDays(1)) &&
                    stats.getDateRecorded().toLocalDate().isBefore(endDate.plusDays(1))) {

                String formattedDate = stats.getDateRecorded().format(dateFormatter);
                weightSeries.getData().add(new XYChart.Data<>(formattedDate, stats.getWeight()));
            }
        }

        // Add series to the charts
        weightLineChart.getData().clear();
        weightLineChart.getData().add(weightSeries);
    }

    //Method to plot body fat graph
    private void ChartsforBodyFat(String profileID, LocalDate startDate, LocalDate endDate) {
        // Retrieve the user's body stats
        List<Body_Stats> userBodyStats = dataReader.readAndGetBodyStatsById(profileID);

        // Clear old x-axis categories
        CategoryAxis xAxis = (CategoryAxis) bodyFatLineChart.getXAxis();
        xAxis.getCategories().clear();
        // Sort the list by dateRecorded
        userBodyStats.sort(Comparator.comparing(Body_Stats::getDateRecorded));

        // Format date for x-axis
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Populate x-axis with all dates in the range
        List<String> newCategories = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            newCategories.add(current.format(dateFormatter));
            current = current.plusDays(1); // Increment by 1 day
        }
        xAxis.setCategories(FXCollections.observableArrayList(newCategories));
        // Create data series for weight and body fat
        XYChart.Series<String, Number> bodyFatSeries = new XYChart.Series<>();
        bodyFatSeries.setName("Body Fat Over Time");
        // Populate the series with data
        for (Body_Stats stats : userBodyStats) {
            if (stats.getDateRecorded().toLocalDate().isAfter(startDate.minusDays(1)) &&
                    stats.getDateRecorded().toLocalDate().isBefore(endDate.plusDays(1))) {

                String formattedDate = stats.getDateRecorded().format(dateFormatter);
                bodyFatSeries.getData().add(new XYChart.Data<>(formattedDate, stats.getBodyfat()));

            }
        }
        // Add series to the charts
        bodyFatLineChart.getData().clear();
        bodyFatLineChart.getData().add(bodyFatSeries);
    }

    //Method to plot the calories burned chart
    private void ChartsforCaloriesBurned(String profileID, LocalDate startDate, LocalDate endDate) {
        // Retrieve the user's exercise logs
        List<Exercise_Log> userExerciseLog = dataReader.readAndGetExerciseLogById(profileID);

        // Clear old x-axis categories
        CategoryAxis xAxis = (CategoryAxis) caloriesLineChart.getXAxis();
        xAxis.getCategories().clear();

        // Format date for x-axis
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Populate x-axis with all dates in the range
        List<String> newCategories = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            newCategories.add(current.format(dateFormatter));
            current = current.plusDays(1); // Increment by 1 day
        }
        xAxis.setCategories(FXCollections.observableArrayList(newCategories));

        // Create a map to accumulate calories burned by date
        Map<String, Double> caloriesByDate = new HashMap<>();

        // Loop through the exercise logs and accumulate calories burned per day
        for (Exercise_Log log : userExerciseLog) {
            if (log.getDateCreated().toLocalDate().isAfter(startDate.minusDays(1)) &&
                    log.getDateCreated().toLocalDate().isBefore(endDate.plusDays(1))) {
                String formattedDate = log.getDateCreated().format(dateFormatter);
                caloriesByDate.put(formattedDate, caloriesByDate.getOrDefault(formattedDate, 0.0) + log.getCalories());
            }
        }

        // Create data series for calories burned
        XYChart.Series<String, Number> caloriesSeries = new XYChart.Series<>();
        caloriesSeries.setName("Calories Burned Over Time");

        // Populate the series with data in the range
        for (String date : newCategories) {
            if (caloriesByDate.containsKey(date)) { // Only add if there's a record
                double calories = caloriesByDate.get(date);
                caloriesSeries.getData().add(new XYChart.Data<>(date, calories));
            }
        }

        // Add series to the chart
        caloriesLineChart.getData().clear();
        caloriesLineChart.getData().add(caloriesSeries);
    }

    //Plot the pie chart based on meals record
    private void ChartForMeals(String profileID, LocalDate startDate, LocalDate endDate) {
        // Retrieve the user's meal records
        List<Meal_Record> userMealRecords = dataReader.readAndGetMealRecordById(profileID);

        // Variables to accumulate total nutrients
        double totalProtein = 0.0;
        double totalCarbs = 0.0;
        double totalFats = 0.0;

        for (Meal_Record meal : userMealRecords) {
            if (meal.getDateTime().toLocalDate().isAfter(startDate.minusDays(1)) &&
                    meal.getDateTime().toLocalDate().isBefore(endDate.plusDays(1))) {
                totalProtein += meal.getTotalProtein();
                totalCarbs += meal.getTotalCarbs();
                totalFats += meal.getTotalFats();
            }
        }
        // Calculate the total macronutrients
        double totalMacronutrients = totalCarbs + totalProtein + totalFats;

        // Calculate percentages
        double carbsPercentage = (totalCarbs / totalMacronutrients) * 100;
        double proteinPercentage = (totalProtein / totalMacronutrients) * 100;
        double fatsPercentage = (totalFats / totalMacronutrients) * 100;

        // Create PieChart data with labels showing nutrient name and percentage
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Carbs: " + String.format("%.2f", carbsPercentage) + "%", totalCarbs),
                new PieChart.Data("Protein: " + String.format("%.2f", proteinPercentage) + "%", totalProtein),
                new PieChart.Data("Fats: " + String.format("%.2f", fatsPercentage) + "%", totalFats)
        );

        // Update PieChart
        mealPieChart.setData(pieChartData);
        mealPieChart.setTitle("Nutrient Distribution");

        // Optionally customize the chart appearance
        mealPieChart.setLegendVisible(true);  // Show legend
        mealPieChart.setLabelsVisible(true); // Show percentage labels inside slices

        // Customize PieChart slice labels directly (to show name and percentage)
        for (PieChart.Data data : pieChartData) {
            // Set the label to show the data name and the percentage
            data.setName(data.getName());
        }

    }

    //Method to plot the calories consumed graph
    private void ChartsForCaloriesConsumed(String profileID, LocalDate startDate, LocalDate endDate) {
        // Retrieve the user's meal records
        List<Meal_Record> userMealRecords = dataReader.readAndGetMealRecordById(profileID);

        // Clear old x-axis categories
        CategoryAxis xAxis = (CategoryAxis) caloriesConsumedLineChart.getXAxis();
        xAxis.getCategories().clear();

        // Sort the meal records by date
        userMealRecords.sort(Comparator.comparing(meal -> meal.getDateTime().toLocalDate()));

        // Format date for x-axis
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Populate x-axis with all dates in the range
        List<String> newCategories = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            newCategories.add(current.format(dateFormatter));
            current = current.plusDays(1); // Increment by 1 day
        }
        xAxis.setCategories(FXCollections.observableArrayList(newCategories));

        // Create a data series for calories consumed
        XYChart.Series<String, Number> caloriesConsumedSeries = new XYChart.Series<>();
        caloriesConsumedSeries.setName("Calories Consumed Over Time");

        // Populate the series with data only for dates that have records
        for (Meal_Record meal : userMealRecords) {
            if (meal.getDateTime().toLocalDate().isAfter(startDate.minusDays(1)) &&
                    meal.getDateTime().toLocalDate().isBefore(endDate.plusDays(1))) {
                String formattedDate = meal.getDateTime().format(dateFormatter);
                caloriesConsumedSeries.getData().add(new XYChart.Data<>(formattedDate, meal.getTotalCalories()));
            }
        }

        // Add the series to the chart
        caloriesConsumedLineChart.getData().clear();
        caloriesConsumedLineChart.getData().add(caloriesConsumedSeries);
    }
}

