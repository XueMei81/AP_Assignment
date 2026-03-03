package Controller;

import Model.DataReader;
import Class.Exercise_Log;
import Class.UserSession;
import Class.Body_Stats;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import Class.Fitness_Goal;
import javafx.scene.shape.Rectangle;

public class FitnessGoalMainController {

    // FXML UI components for displaying user data and fitness goals
    @FXML
    private Label weightgoal;
    @FXML
    private Label bodyfatgoal;
    @FXML
    private Label caloriesgoal;
    @FXML
    private Label currentweight;
    @FXML
    private Label currentbodyfat;
    @FXML
    private Label currentcaloriesburned;
    @FXML
    private ProgressBar progressbarweight;
    @FXML
    private ProgressBar bodyfatprogressbar;
    @FXML
    private ProgressBar caloriesprogressbar;
    @FXML
    private ImageView editweightgoal;
    @FXML
    private ImageView editbodyfatgoal;
    @FXML
    private ImageView editcalories;
    @FXML
    private Rectangle Mask;
    @FXML
    private Rectangle EditBox;
    @FXML
    private Label EditLabel;
    @FXML
    private Label UnitLabel;
    @FXML
    private TextField EditTextField;
    @FXML
    private Button SavesChanges;
    @FXML
    private Label EditError;
    @FXML
    private Label recordedweightLabel;
    @FXML
    private Label recordedbodyfatLabel;
    @FXML
    private Label recordedcaloriesburnedLabel;
    @FXML
    private Label WeightDate;
    @FXML
    private Label CaloriesDate;
    @FXML
    private Label BodyFatDate;
    @FXML
    private ComboBox<String> PickGraph;
    @FXML
    private LineChart<String, Number> WeightProgress;
    @FXML
    private LineChart<String, Number> BodyFatProgress;
    @FXML
    private LineChart<String, Number> CaloriesBurnedProgress;
    @FXML
    private ImageView CloseAddnEdit;

    // DataReader instance for reading data
    private DataReader dataReader = new DataReader();

    // Profile ID from user session
    private String profileID = UserSession.getInstance().getProfile_id();

    // Edit type variable to track which fitness goal is being edited
    private String editType = "";

    // User's fitness progress values
    double recordedWeight = 0, recordedBodyFat = 0, recordedCaloriesBurned =0.0;
    double weightGoal = 0, bodyFatGoal = 0, caloriesGoal=0.0;
    double currentWeight = 0, currentBodyFat= 0.0, totalCaloriesBurned = 0;

    // Date formatter for formatting dates
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // List to hold user's fitness goals
    private List<Fitness_Goal> fitnessGoal;

    @FXML
    public void initialize() {
        // Display the user's fitness goals and progress
        showFitnessGoal();

        // Set up the ComboBox with chart names
        PickGraph.setItems(FXCollections.observableArrayList(
                "Weight Progress Chart",
                "Body Fat Progress Chart",
                "Calories Burned Progress Chart"
        ));

        // Set the default chart to "Weight Progress Chart"
        PickGraph.getSelectionModel().select("Weight Progress Chart");
        showChart("Weight Progress Chart");

        // Listener to update charts when the ComboBox value changes
        PickGraph.valueProperty().addListener((observable, oldValue, newValue) -> {
            showChart(newValue);
        });

        // Display the graph data
        showGraph();
    }

    // Method to plot the charts for weight, body fat, and calories burned
    private void showGraph(){
        // Only show progress if the user has set fitness goals
        if(!fitnessGoal.isEmpty()){
            LocalDate weightDateRecorded = null;
            LocalDate bodyFatDateRecorded = null;
            LocalDate caloriesDateRecorded = null;

            // Retrieve the most recent dates from fitness goals
            for(Fitness_Goal fitness_goal : fitnessGoal){
                weightDateRecorded = fitness_goal.getWeightDate();
                bodyFatDateRecorded = fitness_goal.getBodyFatDate();
                caloriesDateRecorded = fitness_goal.getCaloriesDate();
            }

            // Plot graphs for each goal if a recorded date exists
            if(weightDateRecorded != null){
                ChartsforWeight(profileID, weightDateRecorded);
            }
            if(bodyFatDateRecorded != null){
                ChartsforBodyFat(profileID, bodyFatDateRecorded);
            }
            if(caloriesDateRecorded != null){
                ChartsforCaloriesBurned(profileID, caloriesDateRecorded);
            }
        }
    }

    // Method to hide all charts and show only the selected one
    private void showChart(String chartName) {
        // Hide all charts initially
        WeightProgress.setVisible(false);
        BodyFatProgress.setVisible(false);
        CaloriesBurnedProgress.setVisible(false);

        // Display the selected chart based on the chart name
        switch (chartName) {
            case "Weight Progress Chart":
                WeightProgress.setVisible(true);
                break;
            case "Body Fat Progress Chart":
                BodyFatProgress.setVisible(true);
                break;
            case "Calories Burned Progress Chart":
                CaloriesBurnedProgress.setVisible(true);
                break;
        }
    }

    // Method to create a weight progress chart
    private void ChartsforWeight(String profileID, LocalDate startDate) {
        // Retrieve the user's body stats
        List<Body_Stats> userBodyStats = dataReader.readAndGetBodyStatsById(profileID);

        // Set end date to today's date
        LocalDate endDate = LocalDate.now();

        // Configure the x-axis for date categories
        CategoryAxis xAxis = (CategoryAxis) WeightProgress.getXAxis();
        xAxis.getCategories().clear();

        // Sort the body stats by the date they were recorded
        userBodyStats.sort(Comparator.comparing(Body_Stats::getDateRecorded));

        // Format dates for display on the x-axis
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Populate the x-axis with dates between the start and end date
        List<String> newCategories = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            newCategories.add(current.format(dateFormatter));
            current = current.plusDays(1); // Increment by one day
        }
        xAxis.setCategories(FXCollections.observableArrayList(newCategories));

        // Create a series for weight data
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

        // Update the chart with the new data
        WeightProgress.getData().clear();
        WeightProgress.getData().add(weightSeries);
    }

    private void ChartsforBodyFat(String profileID, LocalDate startDate) {
        // Retrieve the user's body stats using the profile ID
        List<Body_Stats> userBodyStats = dataReader.readAndGetBodyStatsById(profileID);

        // Set the end date to today
        LocalDate endDate = LocalDate.now();

        // Clear old x-axis categories on the chart
        CategoryAxis xAxis = (CategoryAxis) BodyFatProgress.getXAxis();
        xAxis.getCategories().clear();

        // Sort the user's body stats by the date they were recorded
        userBodyStats.sort(Comparator.comparing(Body_Stats::getDateRecorded));

        // Define a formatter for date display on the x-axis
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Create a list of all dates between the start and end date for the x-axis
        List<String> newCategories = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            newCategories.add(current.format(dateFormatter));
            current = current.plusDays(1); // Increment by 1 day
        }
        xAxis.setCategories(FXCollections.observableArrayList(newCategories));

        // Create a data series for the body fat graph
        XYChart.Series<String, Number> bodyFatSeries = new XYChart.Series<>();
        bodyFatSeries.setName("Body Fat Over Time");

        // Add data points to the series, ensuring they fall within the date range
        for (Body_Stats stats : userBodyStats) {
            if (stats.getDateRecorded().toLocalDate().isAfter(startDate.minusDays(1)) &&
                    stats.getDateRecorded().toLocalDate().isBefore(endDate.plusDays(1))) {

                String formattedDate = stats.getDateRecorded().format(dateFormatter);
                bodyFatSeries.getData().add(new XYChart.Data<>(formattedDate, stats.getBodyfat()));
            }
        }

        // Clear old data and add the new series to the chart
        BodyFatProgress.getData().clear();
        BodyFatProgress.getData().add(bodyFatSeries);
    }

    private void ChartsforCaloriesBurned(String profileID, LocalDate startDate) {
        // Retrieve the user's exercise logs using the profile ID
        List<Exercise_Log> userExerciseLog = dataReader.readAndGetExerciseLogById(profileID);

        // Set the end date to today
        LocalDate endDate = LocalDate.now();

        // Clear old x-axis categories on the chart
        CategoryAxis xAxis = (CategoryAxis) CaloriesBurnedProgress.getXAxis();
        xAxis.getCategories().clear();

        // Define a formatter for date display on the x-axis
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Create a list of all dates between the start and end date for the x-axis
        List<String> newCategories = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            newCategories.add(current.format(dateFormatter));
            current = current.plusDays(1); // Increment by one day
        }
        xAxis.setCategories(FXCollections.observableArrayList(newCategories));

        // Create a map to store the total calories burned for each date
        Map<String, Double> caloriesByDate = new HashMap<>();

        // Accumulate calories burned for each date within the range
        for (Exercise_Log log : userExerciseLog) {
            if (log.getDateCreated().toLocalDate().isAfter(startDate.minusDays(1)) &&
                    log.getDateCreated().toLocalDate().isBefore(endDate.plusDays(1))) {
                String formattedDate = log.getDateCreated().format(dateFormatter);
                caloriesByDate.put(formattedDate, caloriesByDate.getOrDefault(formattedDate, 0.0) + log.getCalories());
            }
        }

        // Create a data series for the calories burned graph
        XYChart.Series<String, Number> caloriesSeries = new XYChart.Series<>();
        caloriesSeries.setName("Calories Burned Over Time");

        // Add data points to the series for each date
        for (String date : newCategories) {
            if (caloriesByDate.containsKey(date)) { // Only add if there's a record
                double calories = caloriesByDate.get(date);
                caloriesSeries.getData().add(new XYChart.Data<>(date, calories));
            }
        }

        // Clear old data and add the new series to the chart
        CaloriesBurnedProgress.getData().clear();
        CaloriesBurnedProgress.getData().add(caloriesSeries);
    }

    @FXML
    private void showFitnessGoal(){
        // Retrieve the user's fitness goal using their profile ID
        fitnessGoal = dataReader.readAndGetFitnessGoalsByID(profileID);

        // Plot the most recent graphs
        showGraph();

        // Check if no fitness goal is set
        if (fitnessGoal.isEmpty()){
            // Set default values for goals and recorded stats
            weightgoal.setText("0.00 kg");
            bodyfatgoal.setText("0.00 %");
            caloriesgoal.setText("0.00 kcal");
            recordedweightLabel.setText("Recorded : 0.0 kg");
            recordedbodyfatLabel.setText("Recorded : 0.0 %");
            recordedcaloriesburnedLabel.setText("Recorded : 0.0 kcal");
            WeightDate.setText("");
            CaloriesDate.setText("");
            BodyFatDate.setText("");
        }else{
            // Update UI with the user's fitness goal data
            for (Fitness_Goal goal: fitnessGoal){
                if(Objects.equals(goal.getProfile(), profileID)){
                    // Set target goals
                    weightGoal = goal.getWeightTarget();
                    bodyFatGoal = goal.getBodyFatTarget();
                    caloriesGoal = goal.getCaloriesTarget();

                    // Set recorded values
                    recordedWeight = goal.getWeightRecorded();
                    recordedBodyFat = goal.getBodyFatRecorded();
                    recordedCaloriesBurned = goal.getCaloriesBurnedRecorded();

                    // Display data on the UI
                    weightgoal.setText(weightGoal + " kg");
                    bodyfatgoal.setText(bodyFatGoal + " %");
                    caloriesgoal.setText(caloriesGoal + " kcal");
                    recordedweightLabel.setText("Recorded : " + String.format("%.2f kg", recordedWeight));
                    recordedbodyfatLabel.setText("Recorded : " +String.format("%.2f %%", recordedBodyFat));
                    recordedcaloriesburnedLabel.setText("Recorded : " +String.format("%.2f kcal", recordedCaloriesBurned));
                    if (goal.getWeightDate() != null) {
                        WeightDate.setText("Updated on: " + goal.getWeightDate().format(formatter));// Display the formatted date in your UI

                    } else {
                        // Handle the null case, e.g., by displaying "N/A"
                        WeightDate.setText("");
                    }

                    if (goal.getCaloriesDate() != null) {
                        CaloriesDate.setText("Updated on: " + goal.getCaloriesDate().format(formatter));// Display the formatted date in your UI

                    } else {
                        // Handle the null case, e.g., by displaying "N/A"
                        CaloriesDate.setText("");
                    }

                    if (goal.getBodyFatDate() != null) {
                        BodyFatDate.setText("Updated on: " + goal.getBodyFatDate().format(formatter));// Display the formatted date in your UI

                    } else {
                        // Handle the null case, e.g., by displaying "N/A"
                        BodyFatDate.setText("");
                    }

                    break;
                }
            }
        }

        //get the user's recent body stats data
        Body_Stats recentStats = getMostRecentBodyStats(profileID);
        if (recentStats != null) {
            currentWeight = recentStats.getWeight();
            currentBodyFat = recentStats.getBodyfat();
            currentweight.setText("Current : " +String.format("%.2f kg", recentStats.getWeight()));
            currentbodyfat.setText("Current : " + String.format("%.2f %%", recentStats.getBodyfat()));
        } else {
            currentweight.setText("Current : No data");
            currentbodyfat.setText("Current : No data");

        }

        //get the user's recent calories burned data
        totalCaloriesBurned = calculateTotalCaloriesBurned(profileID);
        currentcaloriesburned.setText("Current : " +String.format("%.0f kcal", totalCaloriesBurned));

        if (weightgoal.getText() == null || weightgoal.getText().isEmpty()) {
            weightgoal.setText("0");
        }
        if (bodyfatgoal.getText() == null || bodyfatgoal.getText().isEmpty()) {
            bodyfatgoal.setText("0");
        }
        if (caloriesgoal.getText() == null || caloriesgoal.getText().isEmpty()) {
            caloriesgoal.setText("0");
        }

        //update the progress bar
        updateProgressBar(progressbarweight, weightGoal, currentWeight, recordedWeight);
        updateProgressBar(bodyfatprogressbar, bodyFatGoal, currentBodyFat, recordedBodyFat);
        updateProgressBar(caloriesprogressbar, caloriesGoal, totalCaloriesBurned, recordedCaloriesBurned);
    }

    @FXML
    private void editWeightGoal() {
        EditLabel.setText("Edit Weight Goal");
        UnitLabel.setText("kg");
        EditTextField.setText(weightgoal.getText().split(" ")[0]);
        Mask.setVisible(true);
        EditBox.setVisible(true);
        EditTextField.setVisible(true);
        SavesChanges.setVisible(true);
        EditLabel.setVisible(true);
        UnitLabel.setVisible(true);
        EditTextField.setVisible(true);
        editType = "Weight";
        CloseAddnEdit.setVisible(true);

    }

    @FXML
    private void editBodyFatGoal() {
        EditLabel.setText("Edit Body Fat Goal");
        UnitLabel.setText("%");
        EditTextField.setText(bodyfatgoal.getText().split(" ")[0]);
        Mask.setVisible(true);
        EditBox.setVisible(true);
        EditTextField.setVisible(true);
        SavesChanges.setVisible(true);
        EditLabel.setVisible(true);
        UnitLabel.setVisible(true);
        EditTextField.setVisible(true);
        editType = "BodyFat";
        CloseAddnEdit.setVisible(true);
    }

    @FXML
    private void editCaloriesGoal() {
        //Show the pop up
        EditLabel.setText("Edit Calories Burned Goal");
        UnitLabel.setText("kcal");
        EditTextField.setText(caloriesgoal.getText().split(" ")[0]);
        Mask.setVisible(true);
        EditBox.setVisible(true);
        EditTextField.setVisible(true);
        SavesChanges.setVisible(true);
        EditLabel.setVisible(true);
        UnitLabel.setVisible(true);
        EditTextField.setVisible(true);
        CloseAddnEdit.setVisible(true);


        //save the edit type
        editType = "Calories";
    }

    @FXML
    private void SaveChanges(){
        double editValue = Double.parseDouble(EditTextField.getText());
        if(editValue <=0){
            EditError.setVisible(true);
        }else{
            saveGoalsToFile();
            EditError.setVisible(false);
            Mask.setVisible(false);
            EditBox.setVisible(false);
            EditTextField.setVisible(false);
            SavesChanges.setVisible(false);
            EditLabel.setVisible(false);
            UnitLabel.setVisible(false);
            CloseAddnEdit.setVisible(false);

            //reload the interface
            showFitnessGoal();
        }
    }

    private Body_Stats getMostRecentBodyStats(String profileID) {
        List<Body_Stats> bodyStats = dataReader.readAndGetBodyStatsById(profileID);
        return bodyStats.stream()
                .max(Comparator.comparing(Body_Stats::getDateRecorded))
                .orElse(null);
    }

    private double calculateTotalCaloriesBurned(String profileID) {
        List<Exercise_Log> exerciseLogs = dataReader.readAndGetExerciseLogById(profileID);
        return exerciseLogs.stream()
                .mapToDouble(Exercise_Log::getCalories)
                .sum();
    }

    // Method to close the edit and add pop-up box
    @FXML
    private void closeEditnAdd(javafx.scene.input.MouseEvent mouseEvent) {
        // Hide all components of the edit/add pop-up
        Mask.setVisible(false); // Hide background mask
        EditBox.setVisible(false); // Hide the edit box
        EditError.setVisible(false); // Hide error label
        EditLabel.setVisible(false); // Hide the label for editing
        SavesChanges.setVisible(false); // Hide the save changes button
        CloseAddnEdit.setVisible(false); // Hide the text field for input
        EditTextField.setVisible(false); // Hide the unit label
        UnitLabel.setVisible(false);
    }

    // Method to update the progress bar based on fitness goal progress
    private void updateProgressBar(ProgressBar progressBar, double goalValue, double currentValue, double recordedValue) {
        double lostOrGained, totalChange, progress = 0.0;

        // Check if goal value is valid
        if (goalValue > 0) {

            // Calculate the total required change to reach the goal
            totalChange = Math.abs(currentValue - goalValue);

            // Calculate the progress achieved (change since recorded value)
            lostOrGained = Math.abs(currentValue - recordedValue);

            // Calculate the proportion of progress
            progress = lostOrGained / totalChange;

            // Ensure progress stays between 0.0 and 1.0
            progress = Math.max(0.0, Math.min(progress, 1.0));

            // Mark progress as complete if the goal is achieved
            if(goalValue==currentValue){
                progress = 1.0;
            }

            // Update the progress bar with the calculated progress
            progressBar.setProgress(progress);
        } else {
            // Reset the progress bar if the goal is invalid
            progressBar.setProgress(0.0);
        }
    }

    // Method to save the fitness goals to a file
    private void saveGoalsToFile() {
        // Parse the value entered by the user in the edit text field
        double editValue = Double.parseDouble(EditTextField.getText());
        List<Fitness_Goal> allGoals = dataReader.readAndGetFitnessGoalsByID("all");

        // Retrieve all fitness goals for the user
        LocalDate weightUpdatedDate = null;
        LocalDate caloriesUpdatedDate = null;
        LocalDate bodyfatUpdatedDate = null;

        // If the fitness goal list is empty, create a new goal
        if(fitnessGoal.isEmpty()){
            if(Objects.equals(editType,"Weight")){
                weightGoal = editValue;
                recordedWeight = currentWeight;
                weightUpdatedDate = LocalDate.now();

            }else if(Objects.equals(editType,"Calories")){
                caloriesGoal = editValue;
                recordedCaloriesBurned = totalCaloriesBurned;
                caloriesUpdatedDate = LocalDate.now();

            }else{
                bodyFatGoal = editValue;
                recordedBodyFat = currentBodyFat;
                bodyfatUpdatedDate = LocalDate.now();
            }
            // Add the new goal to the list
            Fitness_Goal newGoal = new Fitness_Goal(profileID, weightGoal,caloriesGoal, bodyFatGoal, recordedWeight, recordedCaloriesBurned,recordedBodyFat,weightUpdatedDate, caloriesUpdatedDate,bodyfatUpdatedDate);
            allGoals.add(newGoal);
        }else{
            // Update the existing fitness goal
            for(Fitness_Goal goal : allGoals){
                if(Objects.equals(goal.getProfile(), profileID)){
                    if(Objects.equals(editType, "Weight")){
                        goal.setWeightTarget(editValue); // Update weight goal
                        goal.setWeightDate(); // Update date
                        goal.setWeightRecorded(currentWeight); // Update recorded weight
                    }else if(Objects.equals(editType, "Calories")){
                        goal.setCaloriesTarget(editValue); // Update calories goal
                        goal.setCaloriesDate(); // Update date
                        goal.setCaloriesBurnedRecorded(totalCaloriesBurned); // Update recorded calories burned
                    }else{
                        goal.setBodyFatTarget(editValue); // Update body fat goal
                        goal.setBodyFatDate(); // Update date
                        goal.setBodyFatRecorded(currentBodyFat); // Update recorded body fat
                    }
                }
            }
        }
        // Write the updated goals to the file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/main/Data/Fitness_goals.txt"))) {
            for (Fitness_Goal goal : allGoals) {
                // Format the date fields for writing to the file
                String formattedWeightDate = (goal.getWeightDate() != null)
                        ? goal.getWeightDate().format(formatter)
                        : "N/A"; // Handle null case
                String formattedCaloriesDate = (goal.getCaloriesDate() != null)
                        ? goal.getCaloriesDate().format(formatter)
                        : "N/A"; // Handle null case
                String formattedBodyFatDate = (goal.getBodyFatDate() != null)
                        ? goal.getBodyFatDate().format(formatter)
                        : "N/A";
                // Write goal details to the file
                writer.write(goal.getProfile() + "," +
                        goal.getWeightTarget() + "," +
                        goal.getCaloriesTarget() + "," +
                        goal.getBodyFatTarget() + "," +
                        goal.getWeightRecorded() + "," +
                        goal.getCaloriesBurnedRecorded() + "," +
                        goal.getBodyFatRecorded() + "," +
                        formattedWeightDate + "," +
                        formattedCaloriesDate + "," +
                        formattedBodyFatDate);

                writer.newLine(); // Add a new line for each log
            }
        } catch (IOException e) {
            // Handle file writing errors
            System.err.println("Error writing to the file: " + e.getMessage());
        }
    }
}
