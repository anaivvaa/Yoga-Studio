module com.example.yogastudio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens com.example.yogastudio to javafx.fxml;
    //exports com.example.yogastudio;
    exports com.example.yogastudio.app;
    opens com.example.yogastudio.app to javafx.fxml;
    exports com.example.yogastudio.controller;
    opens com.example.yogastudio.controller to javafx.fxml;
    exports com.example.yogastudio.model;
    opens com.example.yogastudio.model to javafx.fxml;
}