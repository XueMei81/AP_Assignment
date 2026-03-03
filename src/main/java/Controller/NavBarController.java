package Controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Objects;
import Class.UserSession;

public class NavBarController {
    private Stage stage;
    private Scene scene;
    private Parent root;
    private UserSession us1 = UserSession.getInstance();

    // Helper method to navigate to a specific page
    private void navigateTo(String fxmlPath, javafx.scene.input.MouseEvent mouseEvent) throws IOException {
        //if user have not logged in, will lead user to login page when user access to navbar
        if (us1.getProfile_id() != null){
            root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlPath)));

        }else{
            root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/AP_Interface/Login.fxml")));
        }
        stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    //Navigation method to each pages
    @FXML
    private void goToHomePage(javafx.scene.input.MouseEvent mouseEvent) throws IOException{
        navigateTo("/AP_Interface/HomePage.fxml", mouseEvent);
    }
    @FXML
    private void goToFitnessGoal(javafx.scene.input.MouseEvent mouseEvent) throws IOException{
        navigateTo("/AP_Interface/FitnessGoalMain.fxml", mouseEvent);
    }
    @FXML
    private void goToExerciseLog(javafx.scene.input.MouseEvent mouseEvent) throws IOException {
        navigateTo("/AP_Interface/ExerciseLogMain.fxml", mouseEvent);
    }
    @FXML
    private void goToStats(javafx.scene.input.MouseEvent mouseEvent) throws IOException{
        navigateTo("/AP_Interface/Stats.fxml", mouseEvent);
    }
    @FXML
    private void goToNutrient(javafx.scene.input.MouseEvent mouseEvent) throws IOException{
        navigateTo("/AP_Interface/NutrientsMain.fxml", mouseEvent);
    }
    @FXML
    private void goToProfile(javafx.scene.input.MouseEvent mouseEvent) throws IOException{
        navigateTo("/AP_Interface/ProfileMain.fxml", mouseEvent);
    }
}
