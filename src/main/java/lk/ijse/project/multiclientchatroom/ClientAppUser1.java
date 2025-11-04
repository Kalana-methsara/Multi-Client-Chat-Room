package lk.ijse.project.multiclientchatroom;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ClientAppUser1 extends Application {

    private ChatServer controller;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ChatRoom.fxml"));
            Parent root = loader.load();

            controller = loader.getController();

            Scene scene = new Scene(root);
            primaryStage.setTitle("Chat App – User 1");
            primaryStage.setScene(scene);
            primaryStage.show();

            primaryStage.setOnCloseRequest(e -> controller.disconnect());

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading FXML file.");
        }
    }
}
