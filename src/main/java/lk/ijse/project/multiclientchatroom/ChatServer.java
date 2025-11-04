package lk.ijse.project.multiclientchatroom;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;

import java.io.*;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

public class ChatServer implements Initializable {

    @FXML
    private Label statusLabel;

    @FXML
    private VBox ChatBoxId;

    @FXML
    private AnchorPane ancSettingContainer;

    @FXML
    private ScrollPane chatScrollPaneId;

    @FXML
    private TextField textMassage;

    @FXML
    private Button btnConnect;

    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;
    private Socket remoteSocket;
    private Thread listenThread;
    private boolean isConnected = false;

    @FXML
    void onSend(ActionEvent event) {
        if (!isConnected) {
            showError("Not Connected", "Please connect to the server first.");
            return;
        }

        try {
            String message = textMassage.getText().trim();
            if (message.isEmpty()) return;

            dataOutputStream.writeUTF(message);
            dataOutputStream.flush();

            Label lbl = new Label("You: " + message);
            lbl.setWrapText(true);
            lbl.setStyle("-fx-background-color: #0452aa; -fx-text-fill: white; "
                    + "-fx-padding: 10px; -fx-background-radius: 10px;");
            ChatBoxId.getChildren().add(lbl);
            chatScrollPaneId.setVvalue(1.0);

            textMassage.clear();
        } catch (IOException e) {
            showError("Send Error", "Failed to send message: " + e.getMessage());
        }
    }

    @FXML
    void onConnectToggle(ActionEvent event) {
        if (isConnected) {
            disconnect();
        } else {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Enter Username");
            dialog.setHeaderText("Connection Setup");
            dialog.setContentText("Please enter your username:");

            dialog.showAndWait().ifPresent(username -> {
                if (username.trim().isEmpty()) {
                    showError("Invalid Username", "Username cannot be empty.");
                } else {
                    connectToServer(username);
                }
            });
        }
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        statusLabel.setText("Disconnected");
    }

    private void connectToServer(String username) {
        new Thread(() -> {
            try {
                remoteSocket = new Socket("127.0.0.1", 5000);
                dataInputStream = new DataInputStream(remoteSocket.getInputStream());
                dataOutputStream = new DataOutputStream(remoteSocket.getOutputStream());

                // ✨ Send username to server immediately after connecting
                dataOutputStream.writeUTF("/setname " + username);
                dataOutputStream.flush();

                isConnected = true;

                Platform.runLater(() -> {
                    statusLabel.setText("✅ Connected as " + username);
                    btnConnect.setText("Disconnect");
                });

                listenThread = new Thread(() -> {
                    try {
                        while (isConnected && !remoteSocket.isClosed()) {
                            String received = dataInputStream.readUTF();
                            Platform.runLater(() -> {
                                Label lbl = new Label(received);
                                lbl.setWrapText(true);
                                lbl.setStyle("-fx-background-color: #098004; -fx-text-fill: white; "
                                        + "-fx-padding: 10px; -fx-background-radius: 10px;");
                                ChatBoxId.getChildren().add(lbl);
                                chatScrollPaneId.setVvalue(1.0);
                            });
                        }
                    } catch (IOException e) {
                        Platform.runLater(() -> statusLabel.setText("❌ Connection Lost"));
                    }
                });
                listenThread.setDaemon(true);
                listenThread.start();

            } catch (IOException e) {
                Platform.runLater(() -> {
                    showError("Connection Error", "Unable to connect to server.");
                    statusLabel.setText("❌ Failed");
                });
            }
        }).start();
    }


    public void disconnect() {
        try {
            isConnected = false;
            if (remoteSocket != null && !remoteSocket.isClosed()) {
                dataOutputStream.writeUTF("exit");
                remoteSocket.close();
            }
            Platform.runLater(() -> {
                statusLabel.setText("Disconnected");
                btnConnect.setText("Connect");
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.show();
        });
    }
}
