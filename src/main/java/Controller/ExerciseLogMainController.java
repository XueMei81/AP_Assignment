package Controller;

import Class.UserSession;
import Model.DataReader;
import Class.Exercise_Log;
import Class.Exercise;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class ExerciseLogMainController {

    @FXML
    private Button newExerciseBtn;

    @FXML
    private Rectangle Mask;

    @FXML
    private Rectangle AddnEditBox;

    @FXML
    private Label AddExerciseLabel;

    @FXML
    private TextField NewNumberSets;

    @FXML
    private Button AddSaveBtn;

    @FXML
    private ImageView CloseAddnEdit;

    @FXML
    private Button DeleteRecordBtn;

    @FXML
    private Label EditExerciseLabel;

    @FXML
    private ComboBox<String> SelectExerciseBox;

    @FXML
    private Button SaveEditBtn;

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

    private String profile_ID = UserSession.getInstance().getProfile_id();
    private List<Exercise_Log> exerciseLogs;

    //Use to track which record to delete
    private int DeleteLogID = 0;
    private int EditLogID = 0;

    //Use to read data from file
    DataReader dataReader = new DataReader();
    @FXML
    private VBox exerciseLogsContainer;  // VBox to hold all exercise log entries
    List<Exercise> exercises = dataReader.readAndGetExercise();
    DecimalFormat decimalFormat = new DecimalFormat("0.00");
    @FXML
    private void initialize() {
        showRecord();
    }

    private ImageView createImageView(String path, double width, double height) {
        ImageView imageView = new ImageView();
        imageView.setFitHeight(height);
        imageView.setFitWidth(width);
        imageView.setPickOnBounds(true);
        imageView.setPreserveRatio(true);
        Image image = new Image(getClass().getResourceAsStream(path));
        imageView.setImage(image);
        return imageView;
    }

    private void showRecord() {
        exerciseLogs = dataReader.readAndGetExerciseLogById(profile_ID);

        // Sort logs by date in descending order
        exerciseLogs.sort(Comparator.comparing(Exercise_Log::getDateCreated).reversed());

        for (Exercise_Log log : exerciseLogs) {
            // Create a GridPane for each exercise log
            GridPane recordGrid = new GridPane();
            recordGrid.setStyle("-fx-background-color: white;");

            //recordGrid.setGridLinesVisible(true);
            // Define column constraints
            ColumnConstraints col1 = new ColumnConstraints(10.0, 10.0, 94.0);
            ColumnConstraints col2 = new ColumnConstraints(90.0, 90.0, 200.0);
            ColumnConstraints col3 = new ColumnConstraints(10.0, 10.0, 106.0);
            ColumnConstraints col4 = new ColumnConstraints(106.0, 434.0, 475.0);
            ColumnConstraints col5 = new ColumnConstraints(36.0, 32.0, 160.0);
            ColumnConstraints col6 = new ColumnConstraints(23.7, 150.0, 450.3);
            ColumnConstraints col7 = new ColumnConstraints(21.0, 30.0, 268.3);
            ColumnConstraints col8 = new ColumnConstraints(21.0, 40.0, 218.7);
            ColumnConstraints col9 = new ColumnConstraints(7.3, 30.0, 173.0);
            ColumnConstraints col10 = new ColumnConstraints(2.0, 20.0, 174.3);
            recordGrid.getColumnConstraints().addAll(col1, col2, col3, col4, col5, col6, col7, col8, col9, col10);

            // Define row constraints
            RowConstraints row1 = new RowConstraints(20.0, 35.0, 44.0);
            RowConstraints row2 = new RowConstraints(9.7, 5.0, 54.0);
            RowConstraints row3 = new RowConstraints(0.0, 42.0, 80.0);
            RowConstraints row4 = new RowConstraints(13.0, 37.0, 104.0);
            RowConstraints row5 = new RowConstraints(5.7, 16.0, 119.0);
            //RowConstraints row6 = new RowConstraints(5.7, 30.0, 119.0);
            recordGrid.getRowConstraints().addAll(row1, row2, row3, row4, row5);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm:ss");

            // Create labels and components
            LocalDateTime dateCreated = log.getDateCreated();
            String formattedDate = dateCreated.format(formatter);

            Label dateCreatedLabel = new Label("Date created: " + formattedDate);
            Label exerciseTypeLabel = new Label(log.getExerciseType());
            int amountSets = log.getAmountSets();

            Label setsLabel;
            if (amountSets == 0) {
                setsLabel = new Label(" ");
            } else {
                setsLabel = new Label("x" + log.getAmountSets());
            }

            Label timerLabel = new Label("Timer ");
            Label caloriesBurnedLabel = new Label("Calories burned: " + decimalFormat.format(log.getCalories()) + " kcal");

            // Add elements to the GridPane
            recordGrid.add(dateCreatedLabel, 0, 0, 10, 1);

            Rectangle rectangle = new Rectangle(850.0, 113.0, Color.web("#ecfc64"));
            rectangle.setArcWidth(30.0);
            rectangle.setArcHeight(30.0);
            recordGrid.add(rectangle, 0, 1, 9, 4);

            Rectangle timerRec = new Rectangle(254.0, 90.0, Color.WHITE);
            timerRec.setArcWidth(30.0);
            timerRec.setArcHeight(30.0);
            recordGrid.add(timerRec, 4, 2, 4, 3);

            // ImageViews (e.g., playBtn, pauseBtn, deleteBtn, etc.)
            ImageView deleteBtn = createImageView("/AP_Interface/trash-can.png", 34.0, 31.0);
            ImageView playBtn = createImageView("/AP_Interface/play-button-arrowhead.png", 25.0, 25.0);
            ImageView pauseBtn = createImageView("/AP_Interface/pause.png", 25.0, 25.0);
            ImageView editBtn = createImageView("/AP_Interface/edit-text.png", 34.0, 31.0);
            ImageView timerBtn = createImageView("/AP_Interface/timer.png", 25.0, 25.0);

            //Check whether the user start to record the time
            LocalDateTime timeStart = log.getTimeStart();
            LocalDateTime timeEnd = log.getTimeEnd();

            //If the user choose exercise that calculate by duration
            //If the user started the exercise, user are not allow to edit
            if (amountSets == 0) {
                editBtn.setVisible(false);
            }

            if (timeStart == null) {
                playBtn.setDisable(false);  // Enable play button (exercise hasn't started yet)
                pauseBtn.setDisable(true);  // Disable pause button (no exercise to pause)
            } else if (timeEnd == null && timeStart != null) {
                playBtn.setDisable(true);   // Disable play button (exercise has started)
                pauseBtn.setDisable(false); // Enable pause button (exercise is ongoing)
            } else if (timeEnd != null && timeStart != null) {
                playBtn.setDisable(true);   // Disable play button (exercise has ended)
                pauseBtn.setDisable(true);  // Disable pause button (no active exercise)
            }
            // Label to display duration
            Label durationLabel = new Label();
            durationLabel.setFont(Font.font("Inter", FontWeight.BOLD, 25));

            // Check if the duration is already recorded
            if (log.getDuration() > 0) {
                // Convert the double duration to hh:mm:ss
                int totalSeconds = (int) (log.getDuration() * 60); // Convert minutes to seconds
                int hours = totalSeconds / 3600;
                int minutes = (totalSeconds % 3600) / 60;
                int seconds = totalSeconds % 60;

                durationLabel.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
            } else {
                durationLabel.setText("00:00:00"); // Default for new records
            }

            // Timeline for live updates if duration is not recorded
            Timeline timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
                if (log.getTimeStart() != null && log.getTimeEnd() == null) {
                    LocalDateTime now = LocalDateTime.now(); // Current time
                    java.time.Duration elapsed = java.time.Duration.between(log.getTimeStart(), now);

                    // Convert the elapsed duration to hours, minutes, and seconds
                    long hours = elapsed.toHours();
                    long minutes = (elapsed.toMinutes() % 60);
                    long seconds = (elapsed.getSeconds() % 60);

                    // Update the duration label with the formatted time
                    durationLabel.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
                }
            }));
            timer.setCycleCount(Animation.INDEFINITE); // Loop indefinitely

            deleteBtn.setOnMouseClicked(event -> {
                Mask.setVisible(true);
                ConfirmDeleteBox.setVisible(true);
                BinIcon.setVisible(true);
                DeleteMessage.setVisible(true);
                ConfirmDeleteBtn.setVisible(true);
                BackBtn.setVisible(true);
                DeleteLogID = log.getLogID();
            });


            editBtn.setOnMouseClicked(event -> {
                EditExercise(log.getLogID(), log);
                EditLogID = log.getLogID();
            });

            // Add event handlers for buttons
            playBtn.setOnMouseClicked(event -> {
                if (log.getTimeStart() == null) {
                    log.startTimer(); // Set the start time in the log
                    playBtn.setDisable(true);    // Disable play button
                    pauseBtn.setDisable(false);  // Enable pause button
                    timer.play();                // Start the timer
                    //edit the exercise log data
                    EditRecord(log.getLogID(), log);
                }
            });

            pauseBtn.setOnMouseClicked(event -> {
                if (log.getTimeStart() != null && log.getTimeEnd() == null) {
                    double caloriesCalculation = 0;
                    log.stopTimer(); // Set the end time in the log
                    timer.stop();     // Stop the timer
                    playBtn.setDisable(true);    // Ensure play button stays disabled
                    pauseBtn.setDisable(true);   // Disable pause button

                    String exerciseName = log.getExerciseType();
                    for (Exercise exercise : exercises) {
                        if (Objects.equals(exerciseName, exercise.getExerciseType())) {
                            caloriesCalculation = exercise.getCaloriesBurned();
                            break;
                        }
                    }

                    log.calculateTotalCalories(caloriesCalculation);
                    //edit the exercise log data
                    EditRecord(log.getLogID(), log);
                    caloriesBurnedLabel.setText("Calories burned: " + decimalFormat.format(log.getCalories()) + " kcal");

                }
            });

            recordGrid.add(timerBtn, 4, 2);
            recordGrid.add(playBtn, 6, 3);
            recordGrid.add(pauseBtn, 7, 3);
            recordGrid.add(deleteBtn, 8, 2);
            recordGrid.add(editBtn, 8, 3);

            Line verticalLine = new Line(0, 0, 0, 100);
            verticalLine.setStrokeWidth(2);
            verticalLine.setStyle("-fx-stroke: black;");
            recordGrid.add(verticalLine, 2, 1, 1, 4);

            recordGrid.add(exerciseTypeLabel, 1, 2);
            recordGrid.add(timerLabel, 5, 2);
            recordGrid.add(setsLabel, 1, 3);
            recordGrid.add(caloriesBurnedLabel, 3, 2);
            recordGrid.add(durationLabel, 4, 3, 2, 1);

            // Add the GridPane to the VBox container
            exerciseLogsContainer.getChildren().add(recordGrid);
        }
    }

    @FXML
    private void EditExercise(int LogID, Exercise_Log log) {
        Mask.setVisible(true);
        AddnEditBox.setVisible(true);
        EditExerciseLabel.setVisible(true);
        NewNumberSets.setVisible(true);
        SaveEditBtn.setVisible(true);
        CloseAddnEdit.setVisible(true);
        SelectExerciseBox.setVisible(true);
        SelectExerciseBox.setDisable(true);

        SelectExerciseBox.getItems().clear(); // Clear previous items if any
        SelectExerciseBox.getItems().add(log.getExerciseType());
        SelectExerciseBox.setValue(log.getExerciseType()); // Set the default value to the current exercise name
        NewNumberSets.setText(String.valueOf(log.getAmountSets()));

    }

    @FXML
    private void SaveEdit(ActionEvent event) {
        //Retrieve all exercise logs from the data source and store them in a list
        List<Exercise_Log> elog = dataReader.readAndGetExerciseLogById("all");
        List<Exercise> cal = dataReader.readAndGetExercise();
        //Get the updated number of sets and convert it to an integer
        int newNumberOfSets = Integer.parseInt(NewNumberSets.getText());

        for (Exercise_Log exerlog : elog) {
            // Check if the current log's ID matches the ID of the log being edited
            if (exerlog.getLogID() == EditLogID) {
                exerlog.setAmountSets(newNumberOfSets); //Update the new number of sets
                for (Exercise exercise : cal) {
                    if (exercise.getExerciseType().equals(exerlog.getExerciseType())) {
                        if (exerlog.getTimeStart() != null || exerlog.getTimeEnd() != null) {
                            double caloriesBurned = exercise.getCaloriesBurned();
                            exerlog.calculateTotalCalories(caloriesBurned);
                        }
                    }
                }
            }
        }

        Mask.setVisible(false);
        AddnEditBox.setVisible(false);
        EditExerciseLabel.setVisible(false);
        NewNumberSets.setVisible(false);
        SaveEditBtn.setVisible(false);
        CloseAddnEdit.setVisible(false);
        SelectExerciseBox.setVisible(false);
        SelectExerciseBox.setDisable(false);

        saveLogsToFile(elog);
        exerciseLogsContainer.getChildren().clear(); // Clear the current displayed records
        showRecord();
    }

    @FXML
    private void CreateNewExercise(ActionEvent event) {
        SelectExerciseBox.getItems().clear();
        SelectExerciseBox.setDisable(false);
        NewNumberSets.clear();
        List<Exercise> exercises = dataReader.readAndGetExercise();
        //Visible the pop up
        Mask.setVisible(true);
        AddnEditBox.setVisible(true);
        AddExerciseLabel.setVisible(true);
        NewNumberSets.setVisible(true);
        AddSaveBtn.setVisible(true);
        CloseAddnEdit.setVisible(true);
        SelectExerciseBox.setVisible(true);

        for (Exercise exercise : exercises) {
            String exerciseTypes = exercise.getExerciseType();
            // Add the exercise name to the ComboBox
            SelectExerciseBox.getItems().add(exerciseTypes);
        }
        // Set the action listener for ComboBox selection
        SelectExerciseBox.setOnAction(e -> {
            // Get the selected exercise name
            String selectedExercise = SelectExerciseBox.getValue();

            // Find the selected exercise from the list
            Exercise selected = null;
            for (Exercise exercise : exercises) {
                if (exercise.getExerciseType().equals(selectedExercise)) {
                    selected = exercise;
                    break;
                }
            }

            // Check if the selected exercise calculates by "rep" or "duration"
            if (selected != null) {
                //Exercise has a method that returns either "rep" or "duration"
                String calculationMethod = selected.getCalculationMethod();

                // Show or hide the NewNumberSets TextField based on the calculation method
                if ("Rep".equalsIgnoreCase(calculationMethod)) {
                    NewNumberSets.setVisible(true);  // Show the TextField for reps
                } else if ("Minutes".equalsIgnoreCase(calculationMethod)) {
                    NewNumberSets.setVisible(false);  // Hide the TextField for duration
                }
            }
        });
    }

    //Close the pop up
    @FXML
    private void closeEditnAdd(javafx.scene.input.MouseEvent mouseEvent) {
        //Hide the pop up
        Mask.setVisible(false);
        AddnEditBox.setVisible(false);
        AddExerciseLabel.setVisible(false);
        NewNumberSets.setVisible(false);
        AddSaveBtn.setVisible(false);
        CloseAddnEdit.setVisible(false);
        SelectExerciseBox.setVisible(false);
        DeleteRecordBtn.setVisible(false);
        EditExerciseLabel.setVisible(false);
        SaveEditBtn.setVisible(false);
        EditLogID = 0;
    }

    @FXML
    private void BacktoExercise(ActionEvent event) {
        //Close the confirm delete prompt
        Mask.setVisible(false);
        ConfirmDeleteBox.setVisible(false);
        BinIcon.setVisible(false);
        DeleteMessage.setVisible(false);
        ConfirmDeleteBtn.setVisible(false);
        BackBtn.setVisible(false);
        //reset the delete record
        DeleteLogID = 0;
    }

    @FXML
    private void DeleteRecord(ActionEvent event) {
        List<Exercise_Log> allLogs = dataReader.readAndGetExerciseLogById("all");

        // Remove the record with the specified logID
        allLogs.removeIf(log -> log.getLogID() == DeleteLogID);

        // Call save method to persist the updated list
        saveLogsToFile(allLogs);

        // Clear the current displayed records
        exerciseLogsContainer.getChildren().clear();

        //Close the confirm delete prompt
        Mask.setVisible(false);
        ConfirmDeleteBox.setVisible(false);
        BinIcon.setVisible(false);
        DeleteMessage.setVisible(false);
        ConfirmDeleteBtn.setVisible(false);
        BackBtn.setVisible(false);
        //reset the delete record
        DeleteLogID = 0;

        // Reload the exercise logs with the new record
        showRecord();

    }

    //Save new record
    @FXML
    private void SaveNewRecord(ActionEvent event) {
        //Get the user's selection from the ComboBox
        String selectedExercise = SelectExerciseBox.getValue();

        //Get the amount of sets from the NewNumberSets TextField (if empty, set to 0)
        String setsText = NewNumberSets.getText().trim();
        int amountSets = setsText.isEmpty() ? 0 : Integer.parseInt(setsText);

        //Get the current date and time (LocalDateTime)
        LocalDateTime now = LocalDateTime.now().withNano(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = now.format(formatter);

        List<Exercise_Log> calculateID = dataReader.readAndGetExerciseLogById("all");
        int logID = calculateID.size() + 1;
        Exercise_Log newRecord = new Exercise_Log(profile_ID, selectedExercise, now, amountSets, logID);

        // Step 5: Write the new record to the file (append to file)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/main/Data/Exercise_logs.txt", true))) {
            // Write the new record as a new line in the file
            writer.write(profile_ID + "," + formattedDate + "," + selectedExercise + "," + amountSets + "," + 0 + "," + null + "," + null + "," + 0);  // Assuming Exercise_Log has a meaningful toString() method
            writer.newLine();  // Move to the next line for the next record
        } catch (IOException e) {
            e.printStackTrace();  // Handle potential IOExceptions
        }

        // Step 6: Add the new record to the List<Exercise_Log> exerciseLogs
        exerciseLogs.add(newRecord);

        //close the pop-up and empty the input fields
        SelectExerciseBox.setValue(null);  // Reset ComboBox selection
        NewNumberSets.clear();  // Clear the TextField
        Mask.setVisible(false);
        AddnEditBox.setVisible(false);
        AddExerciseLabel.setVisible(false);
        NewNumberSets.setVisible(false);
        AddSaveBtn.setVisible(false);
        CloseAddnEdit.setVisible(false);
        SelectExerciseBox.setVisible(false);

        // Clear the current displayed records
        exerciseLogsContainer.getChildren().clear();

        // Reload the exercise logs with the new record
        showRecord();
    }

    private void EditRecord(int logID, Exercise_Log log) {
        List<Exercise_Log> allLogs = dataReader.readAndGetExerciseLogById("all");
        for (int i = 0; i < allLogs.size(); i++) {
            Exercise_Log currentLog = allLogs.get(i);

            if (currentLog.getLogID() == logID) {
                // Replace the existing record with the edited one
                allLogs.set(i, log);
                break; // Exit loop once the record is updated
            }
        }
        saveLogsToFile(allLogs); // Save the updated list to the file
    }

    private void saveLogsToFile(List<Exercise_Log> allLogs) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DecimalFormat decimalFormat = new DecimalFormat("0.00");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/main/Data/Exercise_logs.txt"))) {
            for (Exercise_Log log : allLogs) {
                // Format the timeStart and timeEnd using the formatter
                String formattedDateCreated = log.getDateCreated().format(formatter);
                String formattedTimeStart = log.getTimeStart() != null ? log.getTimeStart().format(formatter) : null;
                String formattedTimeEnd = log.getTimeEnd() != null ? log.getTimeEnd().format(formatter) : null;
                String formattedDuration = decimalFormat.format(log.getDuration());
                String formattedCalories = decimalFormat.format(log.getCalories());

                writer.write(log.getProfile() + "," +
                        formattedDateCreated + "," +
                        log.getExerciseType() + "," +
                        log.getAmountSets() + "," +
                        formattedDuration + "," +
                        formattedTimeStart + "," +
                        formattedTimeEnd + "," +
                        formattedCalories);

                writer.newLine(); // Add a new line for each log
            }
        } catch (IOException e) {
            System.err.println("Error writing to the file: " + e.getMessage());
        }
    }
}