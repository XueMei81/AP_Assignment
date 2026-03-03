package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import Class.UserSession;
import java.io.IOException;

public class HomePageController {
    protected Stage stage;
    protected Scene scene;
    private UserSession us1 = UserSession.getInstance();

    @FXML
    private Button StartBtn;

    //When user click on the start journey button
    @FXML
    private void StartBtnClick (ActionEvent event) throws IOException {
        if (us1.getProfile_id() != null){
            navigateTo(event,"/AP_Interface/ProfileMain.fxml");
        }else{
            navigateTo(event, "/AP_Interface/Login.fxml");
        }
    }

    //help user navigate to other pages
    private void navigateTo (ActionEvent event, String fxmlfile) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlfile));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}
