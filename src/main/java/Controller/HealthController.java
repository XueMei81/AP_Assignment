package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import Class.UserSession;


import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import Model.DataReader;
import Class.Body_Stats;
import Class.Profile;

public class HealthController {
    //Get user profile id from session class
    private String profileID = UserSession.getInstance().getProfile_id();
    private Stage stage;
    private Scene scene;
    private Parent root;
    private DataReader dataReader = new DataReader();
    private List<Body_Stats> userBodyStats ;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @FXML
    private Label PersonalInfoPageLabel;

    @FXML
    private Label HealthnFitnessPageLabel;

    @FXML
    private Label ContactUsLabel;

    @FXML
    private Label HeightInvalidLabel;

    @FXML
    private Label WeightInvalidLabel;

    @FXML
    private Label UpdatedDateLabel;

    @FXML
    private TextField WeightField;

    @FXML
    private TextField HeightField;

    @FXML
    private Button SaveChangesBtn;

    @FXML
    private Rectangle Mask;

    @FXML
    private Rectangle FailBox;

    @FXML
    private Label FailLabel;

    @FXML
    private Button FailButton;


    //Show the previous recorded body stats
    public void initialize(){
        Mask.setVisible(false);
        FailBox.setVisible(false);
        FailLabel.setVisible(false);
        FailButton.setVisible(false);
        showRecord();
    }

    //Display the previous record at the interface
    private void showRecord(){
        userBodyStats = dataReader.readAndGetBodyStatsById(profileID);

        if (userBodyStats != null && !userBodyStats.isEmpty()) {
            // Sort the body stats list by date in descending order
            userBodyStats.sort(Comparator.comparing(Body_Stats::getDateRecorded).reversed());

            // Get the latest record (first record in the sorted list)
            Body_Stats latestRecord = userBodyStats.get(0);

            HeightField.setText(String.valueOf((latestRecord.getHeight())));
            WeightField.setText(String.valueOf((latestRecord.getWeight())));
            UpdatedDateLabel.setText("Updated on: "+latestRecord.getDateRecorded().format(formatter));

        }else{
            // Assign default values
            HeightField.setText("0");
            WeightField.setText("0");
        }
    }

    //Save the latest record
    @FXML
    private void SaveLatestChanges(ActionEvent event){
        //Get the value from the text field
        double weight = Double.parseDouble(WeightField.getText());
        double height = Double.parseDouble(HeightField.getText());
        double heightInM = 0;
        boolean IsValid = true;

        //check the user input
        if (weight <= 0){
            WeightInvalidLabel.setVisible(true);
            IsValid = false;
            return;
        }else{
            WeightInvalidLabel.setVisible(false);
            IsValid = true;
        }
        if(height <= 0){
            HeightInvalidLabel.setVisible(true);
            IsValid = false;
            return;
        }else{
            HeightInvalidLabel.setVisible(false);
            IsValid = true;
        }

        //get the age and gender from user profile to calculate body fat
        int age =0;
        String gender = " ";

        //Read from files to get the age and gender of the user
        List<Profile> userProfile = dataReader.readAndGetProfile(profileID);
        for (Profile profile : userProfile){
            age = profile.getAge();
            gender = profile.getGender();
        }

        if(age == 0 || Objects.equals(gender, "null")){
            Mask.setVisible(true);
            FailBox.setVisible(true);
            FailLabel.setVisible(true);
            FailButton.setVisible(true);
            IsValid = false;
        }

        if(IsValid){
            double bodyFat =0;

            // Convert height from cm to meters
            heightInM = height / 100.0;  // This converts cm to meters

            // Calculate BMI
            double bmi = weight / (heightInM * heightInM);

            //Calculation based on gender
            if ("male".equalsIgnoreCase(gender)) {
                bodyFat = Math.round(((1.20 * bmi) + (0.23 * age) - 16.2) * 100.0) / 100.0;
            } else {
                bodyFat = Math.round(((1.20 * bmi) + (0.23 * age) - 5.4) * 100.0) / 100.0;
            }
            LocalDateTime now = LocalDateTime.now();
            String DateNow = now.format(formatter);

            //save new record into class
            Body_Stats newRecord = new Body_Stats(profileID, height,weight,bodyFat,now);
            userBodyStats.add(newRecord);
            SaveToFiles(newRecord);
            showRecord();
        }
    }

    //Save new record into files
    private void SaveToFiles (Body_Stats newRecord){
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/main/Data/Body_Stats", true))) {
            String date = newRecord.getDateRecorded().format(formatter);
            writer.write(newRecord.getProfile() + "," +
                    newRecord.getHeight() + "," +
                    newRecord.getWeight() + "," +
                    newRecord.getBodyfat() + "," +
                    date);
            writer.newLine(); // Add a new line for each log

        } catch (IOException e) {
            System.err.println("Error writing to the file: " + e.getMessage());
        }
    }

    //Navigate to Profile main page (User's profile info)
    @FXML
    private void GoToProfile(ActionEvent event) throws IOException {
        root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/AP_Interface/ProfileMain.fxml")));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void GoToProfileMainPage(MouseEvent mouseEvent)throws IOException {
        navigateTo("/AP_Interface/ProfileMain.fxml", mouseEvent);
    }

    //Navigate to Contact us page (feedback)
    @FXML
    private void GoToContactMePage(MouseEvent mouseEvent) throws IOException {
        navigateTo("/AP_Interface/ContactMe.fxml", mouseEvent);
    }

    // Helper method to navigate to a specific page
    private void navigateTo(String fxmlPath, MouseEvent mouseEvent) throws IOException {
        root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlPath)));
        stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}
