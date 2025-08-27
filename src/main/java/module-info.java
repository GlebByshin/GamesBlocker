module gb.gamesblocker {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
//    requires gb.gamesblocker;


    opens gb.gamesblocker to javafx.fxml;
    exports gb.gamesblocker;
}