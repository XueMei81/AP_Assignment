package Controller;

import Model.DataReader;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import Class.Profile;

//Encryption method
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Objects;


public class SignUpController {
    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ImageView BackToLogin;

    @FXML
    private Hyperlink toLogin;

    @FXML
    private Button SignUpBtn;

    @FXML
    private TextField Username;

    @FXML
    private PasswordField ConfirmPasswordField;

    @FXML
    private Label EmailPrompt;

    @FXML
    private Label PasswordPrompt;

    @FXML
    private Rectangle Mask;

    @FXML
    private Rectangle SuccessfulBox;

    @FXML
    private Label SuccessfulLabel1;

    @FXML
    private Label SuccessfulLabel2;

    @FXML
    private Button SuccessfulButton;

    @FXML
    private Label EmptyFieldPrompt;

    private Stage stage;
    private Scene scene;
    DataReader dataReader = new DataReader();

    //Navigate user back to login page
    @FXML
    private void BackToLoginPage(javafx.scene.input.MouseEvent mouseEvent) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/AP_Interface/Login.fxml"));
        stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    //When the user successfully registered a new account
    //navigate user to login page to log in
    @FXML
    private void GoToLogin(ActionEvent event) throws IOException {
        //Close the successful message popup
        Mask.setVisible(false);
        SuccessfulBox.setVisible(false);
        SuccessfulLabel1.setVisible(false);
        SuccessfulLabel2.setVisible(false);
        SuccessfulButton.setVisible(false);

        //Direct user to login
        Parent root = FXMLLoader.load(getClass().getResource("/AP_Interface/Login.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    //Method to validate user's input for sign up a new account
    @FXML
    private void onClickSignUpBtn(ActionEvent event){
        //get the data from the file
        List<Profile> profiles= dataReader.readAndGetProfile("all");
        boolean isEmail = false;

        // Retrieve text from fields
        String username = Username.getText();
        String password = passwordField.getText();
        String confirmPassword = ConfirmPasswordField.getText();
        String email = emailField.getText();

        // Check if any field is empty
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            EmptyFieldPrompt.setVisible(true); // Display a prompt for empty fields
            return;
        } else {
            EmptyFieldPrompt.setVisible(false); // Hide prompt if all fields are filled
        }

        //check whether the email is registered in the system before
        for (Profile profile :profiles){
            if (Objects.equals(profile.getEmail(), email)){
                EmailPrompt.setVisible(true);
                isEmail = true;
                break;
            }else{
                EmailPrompt.setVisible(false);
            }
        }

        //if the email is valid
        if(!isEmail){
            //The user input fulfil all criteria to open a new account
            if(Objects.equals(password, confirmPassword)){
                //Hide the prompt
                PasswordPrompt.setVisible(false);
                // Generate the next user ID
                String latestUserId = getLatestUserId(profiles);
                String newUserId = generateNextUserId(latestUserId);

                // Create a new profile and save it to the system
                Profile newProfile = new Profile(newUserId,username,password,email);
                saveNewUserProfile(newProfile);
            }else{
                PasswordPrompt.setVisible(true);
            }
        }
    }

    //Method to get the latest generated user id
    private static String getLatestUserId(List<Profile> profiles) {
        if (profiles.isEmpty()) {
            return "U00000"; // Return a default ID if the list is empty
        }

        // Find the profile with the highest user ID
        String latestUserId = profiles.stream()
                .map(Profile::getProfile_ID) // Extract the user IDs
                .max((id1, id2) -> {
                    int num1 = Integer.parseInt(id1.substring(1)); // Extract numeric part of id1
                    int num2 = Integer.parseInt(id2.substring(1)); // Extract numeric part of id2
                    return Integer.compare(num1, num2); // Compare numeric parts
                })
                .orElse("U00000"); // Default value if no IDs are found

        return latestUserId;
    }

    //Generate the new user id
    private static String generateNextUserId(String currentUserId) {
        // Extract the numeric part of the user ID
        String numericPart = currentUserId.substring(1); // Remove the 'U' prefix

        // Parse the numeric part to an integer and increment it
        int nextNumber = Integer.parseInt(numericPart) + 1;

        // Format the next number back into the same format (with leading zeros)
        return String.format("U%05d", nextNumber); // 5 digits, prefixed with 'U'
    }


    //Method to save the new user profile into file
    private void saveNewUserProfile(Profile newUser){
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/main/Data/Profile.txt", true))) {
                writer.write(newUser.getProfile_ID()+ ","+
                        newUser.getUserName()+ ","+
                        newUser.getPassword()+ ","+
                        newUser.getEmail()+ ","+
                        newUser.getGender()+ ","+
                        newUser.getAge());
                writer.newLine(); // Ensure each record is on a new line

                //Clear all text fields data
                Username.clear();
                emailField.clear();
                passwordField.clear();
                ConfirmPasswordField.clear();

                // Show success message
                Mask.setVisible(true);
                SuccessfulBox.setVisible(true);
                SuccessfulLabel1.setVisible(true);
                SuccessfulLabel2.setVisible(true);
                SuccessfulButton.setVisible(true);

        }catch (Exception e) {
            e.printStackTrace();
        }
    }
}

