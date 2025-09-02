module gb.gamesblocker {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
    requires java.desktop;
    requires java.management;
    requires javafx.graphics;
//    requires gb.gamesblocker;


    opens gb.gamesblocker to javafx.fxml;
    exports gb.gamesblocker;
}