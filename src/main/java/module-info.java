module lk.ijse.project.multiclientchatroom {
    requires javafx.controls;
    requires javafx.fxml;


    opens lk.ijse.project.multiclientchatroom to javafx.fxml;
    exports lk.ijse.project.multiclientchatroom;
}