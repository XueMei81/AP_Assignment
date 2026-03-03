module com.example.ap_assignment {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires org.kordamp.ikonli.fontawesome;
    requires java.desktop;

    opens Class to javafx.fxml;
    exports Class;
    opens Controller to javafx.fxml;
    exports Controller;
    opens Model to javafx.fxml;
    exports Model;
}