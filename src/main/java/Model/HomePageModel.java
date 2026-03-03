package Model;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

//Page to launch the application
public class HomePageModel extends Application {
    public void start(Stage primaryStage) throws Exception {
        try{
            // Load the FXML file to build the UI
            Parent root = FXMLLoader.load(getClass().getResource("/AP_Interface/HomePage.fxml"));
            // Create a scene using the loaded UI layout
            Scene scene = new Scene(root);

            // Set up the primary stage
            primaryStage.setTitle("Fitness Tracker Application");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void main(String[] args) {
        launch(args);
    }
}
