module com.chatgrupo {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.chatgrupo to javafx.fxml;
    exports com.chatgrupo;
}