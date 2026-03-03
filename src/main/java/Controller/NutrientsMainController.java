package Controller;
import Class.UserSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import Class.Meal_Record; //keep the record
import Class.Meals;//keep food information
import Model.DataReader;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Pair;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class NutrientsMainController {

    @FXML
    private Button newmeal;

    @FXML
    private VBox mealsLogsContainer;

    @FXML
    private VBox ShowNewMealsVBox;

    @FXML
    private Rectangle Mask;

    @FXML
    private Rectangle mealsAddnEditBox;

    @FXML
    private Label AddnEditMealsLabel;

    @FXML
    private Button SaveChangesBtn;

    @FXML
    private Button addFoodBtn;

    @FXML
    private ImageView CloseAddnEdit;

    @FXML
    private Button DeleteRecordBtn;

    @FXML
    private Button SaveEditChanges;

    @FXML
    private Rectangle ConfirmDeleteBox;

    @FXML
    private ImageView BinIcon;

    @FXML
    private Label DeleteMessage;

    @FXML
    private Button ConfirmDeleteBtn;

    @FXML
    private Button BackBtn;

    @FXML
    private PieChart MacronutrientsPieChart;

    @FXML
    private ImageView NoRecordImage;

    @FXML
    private Label NoRecordLabel;

    @FXML
    private DatePicker NutrientsDatePicker;

    String profile_ID = UserSession.getInstance().getProfile_id();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    DataReader dt = new DataReader();
    private List<Meal_Record> mealRecords;
    private LocalDateTime editDate = null;
    private LocalDate startDate = LocalDate.now();

    /**
     * Initializes the DatePicker and sets up event listeners to filter meal charts
     * and display meal records based on the selected date.
     */
    public void initialize (){
        NutrientsDatePicker.setValue(LocalDate.now());
        NutrientsDatePicker.setOnAction(event -> filterChartsByDateRange(profile_ID));
        LocalDate startDate = NutrientsDatePicker.getValue();
        showRecord();//Display all meal records
        ChartForMeals(startDate);// Updates the chart based on the selected start date
    }

    // Method to filter all charts by date range
    private void filterChartsByDateRange(String profileID) {
        LocalDate startDate = NutrientsDatePicker.getValue();

        ChartForMeals(startDate);
    }

    //Method to plot the pie chart for macronutrients intake per day
    public void ChartForMeals(LocalDate ViewNutrientsDate) {
        // Retrieve the user's meal records
        List<Meal_Record> userMealRecords = dt.readAndGetMealRecordById(profile_ID);

        // Filter the meal records for the selected date
        List<Meal_Record> mealsForSelectedDate = userMealRecords.stream()
                .filter(meal -> meal.getDateTime().toLocalDate().equals(ViewNutrientsDate))
                .toList();

        // If no meals are found for the selected date
        if (mealsForSelectedDate.isEmpty()){
            NoRecordImage.setVisible(true);
            NoRecordLabel.setVisible(true);
            MacronutrientsPieChart.setVisible(false);
            return;
        }else{
            NoRecordImage.setVisible(false);
            NoRecordLabel.setVisible(false);
            MacronutrientsPieChart.setVisible(true);
        }

        // Variables to accumulate total nutrients and count days with data
        double totalProtein = 0.0;
        double totalCarbs = 0.0;
        double totalFats = 0.0;
        int recordCount = 0;

        // Accumulate nutrients for meals on the selected date
        for (Meal_Record meal : mealsForSelectedDate) {
            totalProtein += meal.getTotalProtein();
            totalCarbs += meal.getTotalCarbs();
            totalFats += meal.getTotalFats();
        }

        // Calculate the total intake
        double totalIntake = totalProtein + totalCarbs + totalFats;

        // Calculate percentages of each macronutrient
        double carbsPercentage = (totalCarbs / totalIntake) * 100;
        double proteinPercentage = (totalProtein / totalIntake) * 100;
        double fatsPercentage = (totalFats / totalIntake) * 100;

        // Create PieChart data with labels showing nutrient name and percentage
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Carbs: " + String.format("%.2f", carbsPercentage) + "%", totalCarbs),
                new PieChart.Data("Protein: " + String.format("%.2f", proteinPercentage) + "%", totalProtein),
                new PieChart.Data("Fats: " + String.format("%.2f", fatsPercentage) + "%", totalFats)
        );

        // Update PieChart
        MacronutrientsPieChart.setData(pieChartData);

        // Optionally customize the chart appearance
        MacronutrientsPieChart.setLegendVisible(true);  // Show legend
        MacronutrientsPieChart.setLabelsVisible(true); // Show percentage labels inside slices

        // Customize PieChart slice labels directly (to show name and percentage)
        for (PieChart.Data data : pieChartData) {
            // Set the label to show the data name and the percentage
            data.setName(data.getName()); // Show the nutrient name and percentage in the pie slice
        }
    }

    private void showRecord(){
        mealsLogsContainer.setSpacing(20);
        mealRecords = dt.readAndGetMealRecordById(profile_ID);

        // Sort logs by date in descending order
        mealRecords.sort(Comparator.comparing(Meal_Record::getDateTime).reversed());

        // Loop through each meal record to create and display a structured log
        for(Meal_Record mealRecord : mealRecords){
            // Create a GridPane for each exercise log
            GridPane recordGrid = new GridPane();
            //recordGrid.setGridLinesVisible(true);
            recordGrid.setStyle("-fx-background-color: white;");

            // Define column constraints
            ColumnConstraints col1 = new ColumnConstraints(10.0, 114.0, 197.0);
            ColumnConstraints col2 = new ColumnConstraints(10.0, 332.0, 422.0);
            ColumnConstraints col3 = new ColumnConstraints(10.0, 60.0, 131.0);
            recordGrid.getColumnConstraints().addAll(col1, col2, col3);

            recordGrid.setHgap(10); // Horizontal gap between columns
            recordGrid.setVgap(5);

            // Add a formatted date label for the meal record
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm:ss");
            LocalDateTime dateCreated = mealRecord.getDateTime();
            String formattedDate = dateCreated.format(formatter);

            Label dateCreatedLabel = new Label("Date : " + formattedDate);
            recordGrid.add(dateCreatedLabel, 0,0,3,1);

            // Add an edit button to the record and set its action
            ImageView editBtn = new ImageView();
            editBtn.setFitHeight(25);
            editBtn.setFitWidth(25);
            editBtn.setPickOnBounds(true);
            editBtn.setPreserveRatio(true);
            Image image = new Image(getClass().getResourceAsStream("/AP_Interface/edit-text.png"));
            editBtn.setImage(image);
            recordGrid.add(editBtn, 2,0 );
            GridPane.setHalignment(editBtn, HPos.RIGHT);

            editBtn.setOnMouseClicked(event -> {
                // Configure the UI for editing the selected meal record
                AddnEditMealsLabel.setText("Edit Meal");
                Mask.setVisible(true);
                mealsAddnEditBox.setVisible(true);
                AddnEditMealsLabel.setVisible(true);
                SaveEditChanges.setVisible(true);
                addFoodBtn.setVisible(true);
                ShowNewMealsVBox.setVisible(true);
                CloseAddnEdit.setVisible(true);
                DeleteRecordBtn.setVisible(true);
                editDate = mealRecord.getDateTime();
                showEdit();
            });

            // Display each food item in the meal record as part of the log
            List<Meals> foodItems = mealRecord.getFoodItems();
            Rectangle rectangle = new Rectangle(560.0, foodItems.size()*25.0, Color.web("#ecfc64"));
            rectangle.setArcWidth(10.0);
            rectangle.setArcHeight(10.0);
            recordGrid.add(rectangle, 0, 1, 3, foodItems.size()+1);
            for(int i=0; i < foodItems.size(); i++){
                Meals foodItem = foodItems.get(i);
                String foodname = foodItem.getFoodName();
                double portion = foodItem.getPortionSize();
                double calories = foodItem.getCalories();

                Label foodNameLabel = new Label("   " + foodname);
                recordGrid.add(foodNameLabel, 0, i + 2);

                Label portionLabel = new Label(portion + "g");
                recordGrid.add(portionLabel, 1, i + 2);

                Label caloriesLabel = new Label(calories + " kcal  ");
                recordGrid.add(caloriesLabel, 2, i + 2);

                GridPane.setHalignment(caloriesLabel, HPos.RIGHT);
            }

            // Add the GridPane to the VBox container
            mealsLogsContainer.getChildren().add(recordGrid);

        }
        // Update the meal chart based on the current start date
        ChartForMeals(startDate);
    }

    private void showEdit(){
        // Set spacing between HBoxes
        ShowNewMealsVBox.setSpacing(10);

        // Clear any existing input fields (if any)
        ShowNewMealsVBox.getChildren().clear();

        // Locate the meal record being edited based on the date and profile ID
        for(Meal_Record mealRecord : mealRecords){
            if(editDate == mealRecord.getDateTime() && Objects.equals(profile_ID, mealRecord.getProfile())){
                List<Meals> foodItems = mealRecord.getFoodItems();
                for(Meals meal: foodItems){
                    HBox foodInput = new HBox(10);
                    foodInput.setAlignment(Pos.CENTER);

                    // Input field for the food name, pre-filled with the current name
                    TextField foodNameField = new TextField();
                    foodNameField.setPromptText("Enter food name");
                    foodNameField.getStyleClass().add("ProfileTextField");
                    foodNameField.setPrefWidth(232);
                    foodNameField.setPrefHeight(34);
                    foodNameField.setText(meal.getFoodName()); // Pre-fill with the current food name

                    // Input field for the portion size, pre-filled with the current value
                    TextField portionField = new TextField();
                    portionField.setPromptText("Enter portion (g)");
                    portionField.getStyleClass().add("ProfileTextField");
                    portionField.setPrefWidth(105);
                    portionField.setPrefHeight(34);
                    portionField.setText(String.valueOf(meal.getPortionSize()));

                    foodInput.getChildren().addAll(foodNameField, portionField);

                    // Add the input fields to the VBox
                    ShowNewMealsVBox.getChildren().add(foodInput);
                }
            }
        }
    }

    //show the pop up to confirm user's action on deleting
    @FXML
    private void ShowConfirmDialog(){
        Mask.setVisible(true);
        mealsAddnEditBox.setVisible(false);
        AddnEditMealsLabel.setVisible(false);
        addFoodBtn.setVisible(false);
        ShowNewMealsVBox.setVisible(false);
        CloseAddnEdit.setVisible(false);
        DeleteRecordBtn.setVisible(false);
        SaveEditChanges.setVisible(false);
        ConfirmDeleteBox.setVisible(true);
        DeleteMessage.setVisible(true);
        ConfirmDeleteBtn.setVisible(true);
        BackBtn.setVisible(true);
        BinIcon.setVisible(true);
    }

    //Save the updated meal log
    @FXML
    private void SaveEdit() throws Exception {
        Pair<List<String>, List<Double>> foodItems = getFoodItemsFromFields();
        List<String> foodNames = foodItems.getKey();
        List<Double> portions = foodItems.getValue();

        List<Meal_Record> allLogs = dt.readAndGetMealRecordById("all");
        for (Meal_Record mealRecord : allLogs){
            if(editDate.equals(mealRecord.getDateTime()) && Objects.equals(profile_ID, mealRecord.getProfile())){
                mealRecord.setTotalCarbs(0);
                mealRecord.setTotalProtein(0);
                mealRecord.setTotalCalories(0);
                mealRecord.setTotalFats(0);

                // Clear the old food items
                mealRecord.getFoodItems().clear();

                // Add the new food items
                mealRecord.fetchAndCalculateMacronutrients(foodNames, portions);

            }
        }
        saveEditedRecordToFiles(allLogs);

        //reload the meals record
        mealsLogsContainer.getChildren().clear();
        showRecord();

        //close the popup
        mealsAddnEditBox.setVisible(false);
        AddnEditMealsLabel.setVisible(false);
        addFoodBtn.setVisible(false);
        ShowNewMealsVBox.setVisible(false);
        CloseAddnEdit.setVisible(false);
        DeleteRecordBtn.setVisible(false);
        SaveEditChanges.setVisible(false);
        Mask.setVisible(false);
    }


    //Method to save the updated meal log into file
    private void saveEditedRecordToFiles(List<Meal_Record> all){
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/main/Data/Meal_log.txt"))) {
            for (Meal_Record allRecord : all) {
                // Format the date created
                String formattedDate = allRecord.getDateTime().format(formatter);

                // Write the new record as a new line in the file
                writer.write(allRecord.getProfile() + "," +
                        formattedDate + "," +
                        String.format("%.2f",allRecord.getTotalProtein()) + "," +
                        String.format("%.2f",allRecord.getTotalCarbs()) + "," +
                        String.format("%.2f",allRecord.getTotalFats())+ ",");

                // Write the food items (food name, portion size, calories)
                List<Meals> foodItems = allRecord.getFoodItems(); // Get the food items
                for (int i = 0; i < foodItems.size(); i++) {
                    Meals foodItem = foodItems.get(i);
                    writer.write(foodItem.getFoodName() + ",");
                    writer.write(foodItem.getPortionSize() + ",");
                    writer.write(String.format("%.2f",foodItem.getCalories()));

                    // Check if this is the last food item, and remove the trailing comma
                    if (i == foodItems.size() - 1) {
                        writer.write("");
                    }else{
                        writer.write(",");
                    }
                }
                writer.newLine(); // Add a new line for each log
            }
        } catch (IOException e) {
            System.err.println("Error writing to the file: " + e.getMessage());
        }
    }

    //Method to delete the meal record from the database
    @FXML
    private void DeleteRecord() {
        List<Meal_Record> allLogs = dt.readAndGetMealRecordById("all");

        // Remove the record with the specified date and profile id
        allLogs.removeIf(mealRecord -> editDate.equals(mealRecord.getDateTime()) && Objects.equals(profile_ID, mealRecord.getProfile()));

        //save the latest meal log to file
        saveEditedRecordToFiles(allLogs);

        //reload the meals record
        mealsLogsContainer.getChildren().clear();
        showRecord();

        //close the popup
        Mask.setVisible(false);
        DeleteMessage.setVisible(false);
        ConfirmDeleteBtn.setVisible(false);
        BackBtn.setVisible(false);
        BinIcon.setVisible(false);
        ConfirmDeleteBox.setVisible(false);
    }

    //Method to show the new meal pop up
    @FXML
    private void addNewMeal(){
        //clear the previous data everytime when open this pop up
        ShowNewMealsVBox.getChildren().clear();

        AddnEditMealsLabel.setText("Add New Meal");
        Mask.setVisible(true);
        mealsAddnEditBox.setVisible(true);
        AddnEditMealsLabel.setVisible(true);
        SaveChangesBtn.setVisible(true);
        addFoodBtn.setVisible(true);
        ShowNewMealsVBox.setVisible(true);
        CloseAddnEdit.setVisible(true);

        // Set spacing between HBoxes
        ShowNewMealsVBox.setSpacing(10);

        //Food Textfield
        HBox foodInput = new HBox(10);
        foodInput.setAlignment(Pos.CENTER);
        TextField foodNameField = new TextField();
        foodNameField.setPromptText("Enter food");
        foodNameField.getStyleClass().add("ProfileTextField");
        foodNameField.setPrefWidth(232);
        foodNameField.setPrefHeight(34);

        //Portion text field
        TextField portionField = new TextField();
        portionField.setPromptText("Enter portion (g)");
        portionField.getStyleClass().add("ProfileTextField");
        portionField.setPrefWidth(105);
        portionField.setPrefHeight(34);

        foodInput.getChildren().addAll(foodNameField, portionField);

        // Add the HBox to the VBox
        ShowNewMealsVBox.getChildren().add(foodInput);
    }

    //Method to add a new row for new food items
    @FXML
    private void AddNewFood(){
        // Create a new HBox for food input
        HBox newFoodInput = new HBox(10);
        newFoodInput.setAlignment(Pos.CENTER);

        //Food Textfield
        TextField foodNameField = new TextField();
        foodNameField.setPromptText("Enter food");
        foodNameField.getStyleClass().add("ProfileTextField");
        foodNameField.setPrefWidth(232);
        foodNameField.setPrefHeight(34);

        //Portion Textfield
        TextField portionField = new TextField();
        portionField.setPromptText("Enter portion (g)");
        portionField.getStyleClass().add("ProfileTextField");
        portionField.setPrefWidth(105);
        portionField.setPrefHeight(34);

        newFoodInput.getChildren().addAll(foodNameField, portionField);

        ShowNewMealsVBox.getChildren().add(newFoodInput);
    }

    //Method to loop the food items in the text field
    private Pair<List<String>, List<Double>> getFoodItemsFromFields() {
        List<String> foodNames = new ArrayList<>();
        List<Double> portions = new ArrayList<>();

        // Iterate over each child of ShowNewMealsVBox
        for (Node node : ShowNewMealsVBox.getChildren()) {
            if (node instanceof HBox) {
                HBox hbox = (HBox) node;

                // Iterate through the children of the HBox (TextFields)
                TextField foodNameField = (TextField) hbox.getChildren().get(0); // Food name field
                TextField portionField = (TextField) hbox.getChildren().get(1); // Portion field

                // Get the text values from the text fields
                String foodName = foodNameField.getText();
                String portionText = portionField.getText();

                // Check if foodName is empty or portion is invalid
                if (foodName != null && !foodName.trim().isEmpty() && isValidPortion(portionText)) {
                    double portion = Double.parseDouble(portionText);

                    // Add the values to the lists
                    foodNames.add(foodName);
                    portions.add(portion);
                }
            }
        }

        return new Pair<>(foodNames, portions);
    }

    @FXML
    private void SaveNewMeals() throws Exception {
        // Get the food names and portions from the text fields
        Pair<List<String>, List<Double>> foodItems = getFoodItemsFromFields();
        List<String> foodNames = foodItems.getKey();
        List<Double> portions = foodItems.getValue();

        // Put the new record into the Meal_Record constructor to get the macronutrients info
        String formattedDate = LocalDateTime.now().format(formatter);  // Format current date and time into a string
        LocalDateTime createdDate = LocalDateTime.parse(formattedDate, formatter);

        Meal_Record newRecord = new Meal_Record(profile_ID, createdDate, foodNames, portions);
        mealRecords.add(newRecord);

        // Hide the UI components
        Mask.setVisible(false);
        mealsAddnEditBox.setVisible(false);
        AddnEditMealsLabel.setVisible(false);
        SaveChangesBtn.setVisible(false);
        addFoodBtn.setVisible(false);
        ShowNewMealsVBox.setVisible(false);
        CloseAddnEdit.setVisible(false);


        // Save the new record to files
        saveNewRecordtoFiles(newRecord);

        //reload the meals record
        mealsLogsContainer.getChildren().clear();
        showRecord();
    }

    // Helper method to check if the portion is valid
    private boolean isValidPortion(String portionText) {
        try {
            // Try to parse the portion text to a double
            Double.parseDouble(portionText);
            return true;
        } catch (NumberFormatException e) {
            // If it can't be parsed, it's not a valid number
            return false;
        }
    }

    private void saveNewRecordtoFiles(Meal_Record newRecord){
        String formattedDate = newRecord.getDateTime().format(formatter);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/main/Data/Meal_log.txt", true))) {
            // Write the new record as a new line in the file
            writer.write(profile_ID + "," +
                    formattedDate + "," +
                    String.format("%.2f",newRecord.getTotalProtein()) + "," +
                    String.format("%.2f",newRecord.getTotalCarbs()) + "," +
                    String.format("%.2f",newRecord.getTotalFats())+ ",");

            // Write the food items (food name, portion size, calories)
            List<Meals> foodItems = newRecord.getFoodItems(); // Get the food items
            for (int i = 0; i < foodItems.size(); i++) {
                Meals foodItem = foodItems.get(i);
                writer.write(foodItem.getFoodName() + ",");
                writer.write(foodItem.getPortionSize() + ",");
                writer.write(String.format("%.2f",foodItem.getCalories()));

                // Check if this is the last food item, and remove the trailing comma
                if (i == foodItems.size() - 1) {
                    writer.write(""); // Do nothing here or omit the comma
                }else{
                    writer.write(",");
                }
            }

            writer.newLine();  // Move to the next line for the next record
        } catch (IOException e) {
            e.printStackTrace();  // Handle potential IOExceptions
        }
    }

    //Method to close every pop up
    @FXML
    private void closeEditnAdd(){
        Mask.setVisible(false);
        mealsAddnEditBox.setVisible(false);
        AddnEditMealsLabel.setVisible(false);
        SaveChangesBtn.setVisible(false);
        addFoodBtn.setVisible(false);
        ShowNewMealsVBox.setVisible(false);
        CloseAddnEdit.setVisible(false);
        DeleteRecordBtn.setVisible(false);
        SaveEditChanges.setVisible(false);
        ConfirmDeleteBox.setVisible(false);
        DeleteMessage.setVisible(false);
        ConfirmDeleteBtn.setVisible(false);
        BackBtn.setVisible(false);
        BinIcon.setVisible(false);

        // Clear all children except for the default (if any)
        ObservableList<Node> children = ShowNewMealsVBox.getChildren();
        editDate = null;

        children.clear();
    }
}
