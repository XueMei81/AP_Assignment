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
import Class.UserSession;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class LoginController {
    protected Stage stage;
    protected Scene scene;
    // Flag to check if the login was successful
    boolean isMatchFound = false;
    private String UserEmail, UserPassword;
    private Profile currentUser; // Class to store the logged-in user's profile
    DataReader dataReader = new DataReader();
    private String generatedOtp = " ";


    @FXML
    private Button LoginBtn;

    @FXML
    private TextField email;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Hyperlink toSignUp;

    @FXML
    private Label NotMatch;

    @FXML
    private Rectangle Mask;

    @FXML
    private Rectangle OTPBox;

    @FXML
    private Label OTPLabel;

    @FXML
    private TextField OtpField;

    @FXML
    private Button VerifyOtp;

    @FXML
    private Label FailOTPLabel;

    @FXML
    private ImageView CloseOTP;

    //close the otp pop up
    @FXML
    private void closeOTPField(){
        Mask.setVisible(false);
        OTPBox.setVisible(false);
        OTPLabel.setVisible(false);
        OtpField.setVisible(false);
        VerifyOtp.setVisible(false);
        FailOTPLabel.setVisible(false);
        CloseOTP.setVisible(false);
    }

    //Navigate user to sign up page
    @FXML
    private void setToSignUp (ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/AP_Interface/SignUp.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    //Navigate user to home page
    @FXML
    private void BackToHomePage(javafx.scene.input.MouseEvent mouseEvent) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/AP_Interface/HomePage.fxml"));
        stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    //Event when user click on login button
    @FXML
    private void onClickLoginBtn(ActionEvent event) throws IOException {
        this.UserEmail = email.getText();
        this.UserPassword = passwordField.getText();
        authenticateUser(this.UserEmail, this.UserPassword);
    }

    //Authenticate the user
    private void authenticateUser(String email, String password) throws IOException {
        isMatchFound = false;
        //Load profiles from file into a List
        List<Profile> profiles = dataReader.readAndGetProfile("all");

        //Authenticate user based on email and password
        for (Profile profile : profiles) {
            if (profile.getEmail().equals(email) && profile.getPassword().equals(password)) {

                //Save the current login user profile
                currentUser = profile;

                // Set flag to true since a match is found
                isMatchFound = true;
                break; // Exit the loop as we already found the match
            }
        }

        // Check if no match was found and show the "NotMatch" label
        if (!isMatchFound) {
            NotMatch.setVisible(true);// Make the label visible (if it's hidden by default)
        } else {
            Mask.setVisible(true);
            OTPBox.setVisible(true);
            OTPLabel.setVisible(true);
            OtpField.setVisible(true);
            VerifyOtp.setVisible(true);
            CloseOTP.setVisible(true);

            //generate otp and send to user
            sendOTPToUser(currentUser.getUserName());
        }
    }

    //Method that generate otp for user
    private void sendOTPToUser(String Username) {
        String otp = generateOTP();
        //print the otp at the console
        System.out.println("OTP for "+Username+" : " + otp);
        // Store OTP in memory or database for validation
        generatedOtp = otp;
    }

    //generate otp based on random numbers
    private String generateOTP() {
        int otp = (int) (Math.random() * 900000) + 100000; // Generate 6-digit OTP
        return String.valueOf(otp);
    }

    //Verify the user's input otp with the generated otp
    @FXML
    private void VerifyOTPTrue(ActionEvent event) throws IOException {
        String UserInputOtp=OtpField.getText();
        if(Objects.equals(UserInputOtp, generatedOtp)){
            //Save the user session
            UserSession us1 = UserSession.getInstance();
            us1.setProfile_id(currentUser.getProfile_ID());

            //Close the pop up
            Mask.setVisible(false);
            OTPBox.setVisible(false);
            OTPLabel.setVisible(false);
            OtpField.setVisible(false);
            VerifyOtp.setVisible(false);
            CloseOTP.setVisible(false);
            FailOTPLabel.setVisible(false);

            // Load the profile page
            Parent root = FXMLLoader.load(getClass().getResource("/AP_Interface/ProfileMain.fxml"));
            // Create a new Scene with the loaded profile page
            Scene profileScene = new Scene(root);
            // Get the current stage from the event and set the new scene
            Stage currentStage = (Stage) LoginBtn.getScene().getWindow();  // Use the existing button's scene to get the current stage
            currentStage.setScene(profileScene);
            currentStage.show();
        }else{
            FailOTPLabel.setVisible(true);
        }

    }
}
