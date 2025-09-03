package gb.gamesblocker;

import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import gb.gamesblocker.Blocker.BlockerUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class BlockerMenuController {
    BlockerUtil blockerUtil = new BlockerUtil();

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button addProcessButton;

    @FXML
    private Pane addingPane;

    @FXML
    private AnchorPane mainpane;

    @FXML
    private TextField processField1;

    @FXML
    private Button submitNewProcess;

    @FXML
    private VBox vBox;

    @FXML
    void initialize() {
        for (String s:blockerUtil.getBlockers()) {
            HBox hBox = new HBox();
            Label label = new Label(s);
            Button button = new Button("Remove");
            hBox.getChildren().addAll(label, button);
            button.setLayoutX(200);
            hBox.setSpacing(10);
            vBox.getChildren().add(hBox);
            button.setOnMouseClicked(event -> {
                blockerUtil.removeBlocker(s);
                // удаляем элемент из VBox (UI)
                vBox.getChildren().remove(hBox);
            });
        }

    }

    @FXML
    public void addProcess(javafx.scene.input.MouseEvent mouseEvent) {
        BlockerUtil blockerUtil = new BlockerUtil();
        blockerUtil.addBlocker(processField1.getText());
        vBox.getChildren().clear();
        initialize();
        addingPane.setVisible(false);
    }

    public void openAddingScreen(javafx.scene.input.MouseEvent mouseEvent) {
        addingPane.setVisible(true);
    }

    @FXML
    public void backToMain(javafx.scene.input.MouseEvent mouseEvent) {
        Stage stage = (Stage) vBox.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(AppController.class.getResource("App.fxml"));
        Scene scene = null;
        try {
            scene = new Scene(fxmlLoader.load(), 400, 600);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        stage.setScene(scene);
        stage.show();
    }

    public void hideAddingPane(javafx.scene.input.MouseEvent mouseEvent) {
        addingPane.setVisible(false);
    }
}
