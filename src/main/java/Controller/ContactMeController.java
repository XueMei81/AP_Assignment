package Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import Class.UserSession;

public class ContactMeController {
    private String profileID = UserSession.getInstance().getProfile_id();
    private Stage stage;
    private Scene scene;
    private Parent root;

    @FXML
    private TextArea FeedbackTextField;

    @FXML
    private Button DoneBtn;

    @FXML
    private Rectangle Mask;

    @FXML
    private Rectangle SuccessfulBox;

    @FXML
    private Label SuccessfulLabel1;

    @FXML
    private Button SuccessfulButton;

    //Navigate to Profile main page (User's profile info)
    @FXML
    private void GoToProfileMainPage(javafx.scene.input.MouseEvent mouseEvent)throws IOException {
        navigateTo("/AP_Interface/ProfileMain.fxml", mouseEvent);
    }

    //Navigate to Health & Fitness page (Weight, height)
    @FXML
    private void GoToHealthnFitnessPage(javafx.scene.input.MouseEvent mouseEvent) throws IOException {
        navigateTo("/AP_Interface/Health.fxml", mouseEvent);
    }

    // Helper method to navigate to a specific page
    private void navigateTo(String fxmlPath, javafx.scene.input.MouseEvent mouseEvent) throws IOException {
        root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlPath)));
        stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void SaveFeedback(){
        //Get the input from text field
        String feedback = FeedbackTextField.getText();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime date = LocalDateTime.now();
        String dateCreated = date.format(formatter);

        //Save into files
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/main/Data/Feedback.txt", true))) {
            writer.write(profileID + "," +
                    feedback + "," +
                    dateCreated);
            writer.newLine(); // Add a new line for each log

        } catch (IOException e) {
            System.err.println("Error writing to the file: " + e.getMessage());
        }

        //Show the pop up
        Mask.setVisible(true);
        SuccessfulBox.setVisible(true);
        SuccessfulLabel1.setVisible(true);
        SuccessfulButton.setVisible(true);
    }

    @FXML
    private void ClosePopUp(){
        //Close the pop up
        Mask.setVisible(false);
        SuccessfulBox.setVisible(false);
        SuccessfulLabel1.setVisible(false);
        SuccessfulButton.setVisible(false);

        //empty the textarea for next feedback
        FeedbackTextField.clear();
    }
}
