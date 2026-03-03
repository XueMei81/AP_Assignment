package Controller;

import Class.UserSession;
import Class.Profile;
import Model.DataReader;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.awt.event.ActionEvent;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class ProfileMainController {
    @FXML
    private Label PersonalInfoPageLabel;

    @FXML
    private Label HealthnFitnessPageLabel;

    @FXML
    private Label ContactUsLabel;

    @FXML
    private Label PasswordErrorLabel;

    @FXML
    private Label AgeErrorLabel;

    @FXML
    private Label EmailErrorLabel;

    @FXML
    private TextField UsernameField;

    @FXML
    private TextField AgeField;

    @FXML
    private TextField EmailField;

    @FXML
    private javafx.scene.control.PasswordField PasswordField;

    @FXML
    private PasswordField ConfirmPasswordField;

    @FXML
    private ComboBox<String> GenderBox;

    @FXML
    private Button SaveChangesBtn;

    @FXML
    private Button LogOutBtn;

    @FXML
    private Rectangle Mask;

    @FXML
    private Rectangle SuccessfulBox;

    @FXML
    private Label SuccessfulLabel1;

    @FXML
    private  Button SuccessfulButton;

    //Data reader class to read data from files
    private DataReader dataReader = new DataReader();
    private List<Profile> userProfile;
    private String profileID = UserSession.getInstance().getProfile_id();
    private Stage stage;
    private Scene scene;
    private Parent root;

    //show the user profile when user navigate to profile page
    public void initialize(){
        showProfile();
    }

    //Method to show user's profile details
    private void showProfile(){
        //read user profile from txt file
        userProfile = dataReader.readAndGetProfile(profileID);
        for (Profile profile : userProfile){
            UsernameField.setText(profile.getUserName());
            AgeField.setText(String.valueOf(profile.getAge()));
            EmailField.setText(profile.getEmail());
            PasswordField.setText(profile.getPassword());

            // Add options to the ComboBox
            GenderBox.getItems().addAll("Male", "Female");

            //If the user is a new sign up user
            if(Objects.equals(profile.getGender(), "null")){
                GenderBox.setValue(null);
                // Set default prompt text
                GenderBox.setPromptText("Please choose a gender");
            }else{
                //user had previously set their gender
                //show their gender
                GenderBox.setValue(profile.getGender());
            }
        }
    }

    //User log out
    @FXML
    private void LogOut(javafx.event.ActionEvent event) throws IOException {
        //reset the user session
        UserSession.logout();
        Parent root = FXMLLoader.load(getClass().getResource("/AP_Interface/HomePage.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    //Method to save the user's modification to file
    @FXML
    private void SaveLatestChanges(javafx.event.ActionEvent event){
        //get all data from the profile.txt
        List <Profile> allData= dataReader.readAndGetProfile("all");
        String UserName = UsernameField.getText();
        String email = EmailField.getText();
        String password = PasswordField.getText();
        String confirmPassword = ConfirmPasswordField.getText();
        int age = Integer.parseInt(AgeField.getText());
        String gender = GenderBox.getValue();

        boolean validation = true;

        //check the user inputs
        for (Profile profile : userProfile){
            //check email
            if(!Objects.equals(email, profile.getEmail())){
                for(Profile profiles : allData){
                    //if the email is already in used for other account
                    if(Objects.equals(email, profiles.getEmail())){
                        //show error label
                        EmailErrorLabel.setVisible(true);
                        validation = false;
                        break;
                    }
                }
            }

            //If user changes password
            if(!Objects.equals(password, profile.getPassword())){
                //checks the confirm password field and password field
                if(!Objects.equals(password, confirmPassword)){
                    //if both of the password not match
                    //show error label
                    PasswordErrorLabel.setVisible(true);
                    validation = false;
                    break;
                }
            }
        }

        //checks user's age is valid or not
        if (age <=0){
            AgeErrorLabel.setVisible(true);
            validation = false;
        }

        //After every data is checked and valid
        if(validation){
            //find the user's profile
            for(Profile Changeprofile : allData){
                //save the latest profile to the class
                if(Objects.equals(Changeprofile.getProfile_ID(), profileID)){
                    Changeprofile.setUserName(UserName);
                    Changeprofile.setEmail(email);
                    Changeprofile.setPassword(password);
                    Changeprofile.setAge(age);
                    Changeprofile.setGender(gender);
                }
            }
            //save the latest data to file
            saveToProfileLog(allData);

            //hide all the error label
            EmailErrorLabel.setVisible(false);
            PasswordErrorLabel.setVisible(false);
            AgeErrorLabel.setVisible(false);

            //show pop up if the edit process is successful
            Mask.setVisible(true);
            SuccessfulBox.setVisible(true);
            SuccessfulLabel1.setVisible(true);
            SuccessfulButton.setVisible(true);
        }
    }

    //Method to save the latest user data to file
    private void saveToProfileLog (List<Profile> allLogs){
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/main/Data/Profile.txt"))) {
            for (Profile log : allLogs) {
                writer.write(log.getProfile_ID() + "," +
                        log.getUserName() + "," +
                        log.getPassword() + "," +
                        log.getEmail() + "," +
                        log.getGender() + "," +
                        log.getAge());

                writer.newLine(); // Add a new line for each log
            }
        } catch (IOException e) {
            System.err.println("Error writing to the file: " + e.getMessage());
        }
    }

    //Close the successful pop up and reload the user profile page
    @FXML
    private void GoToProfile(javafx.event.ActionEvent event) throws IOException {
        //Close the popup
        Mask.setVisible(false);
        SuccessfulBox.setVisible(false);
        SuccessfulLabel1.setVisible(false);
        SuccessfulButton.setVisible(false);

        //Direct user to login
        Parent root = FXMLLoader.load(getClass().getResource("/AP_Interface/ProfileMain.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    //Navigate user to health and fitness page (weight and height)
    @FXML
    private void GoToHealthnFitnessPage(javafx.scene.input.MouseEvent mouseEvent)throws IOException {
        navigateTo("/AP_Interface/Health.fxml", mouseEvent);
    }

    //Navigate user to contact us page (feedback)
    @FXML
    private void GoToContact(javafx.scene.input.MouseEvent mouseEvent) throws IOException {
        navigateTo("/AP_Interface/ContactMe.fxml", mouseEvent);
    }

    // Helper method to navigate to a specific page
    private void navigateTo(String fxmlPath, javafx.scene.input.MouseEvent mouseEvent) throws IOException {
        root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlPath)));
        stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}
