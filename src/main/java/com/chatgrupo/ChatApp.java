package com.chatgrupo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ChatApp extends Application {

    private static final int PUERTO = 8080;
    private final ServerMultihilo server = new ServerMultihilo(PUERTO);

    @Override
    public void start(Stage primaryStage) throws Exception {
        server.start();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/chatgrupo/chat.fxml"));
        Parent root = loader.load();

        ChatController controller = loader.getController();
        controller.init("localhost", PUERTO);
        primaryStage.setTitle("Chat");
        primaryStage.setScene(new Scene(root, 420, 340));
        primaryStage.setOnCloseRequest(e -> controller.close());
        primaryStage.show();
    }
}
