package gb.gamesblocker;

import gb.gamesblocker.Blocker.BlockerUtil;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.swing.text.html.ImageView;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Timer;

public class AppController {
    @FXML
    private Circle CircleStatus;

    @FXML
    private Label labelStatus;
    @FXML
    private Label clockLabel;



    private static volatile boolean blocked = false; // volatile для потокобезопасности
    private final BlockerUtil blockerUtil = new BlockerUtil();
    private Thread killerThread;

     private Timeline timeline;
    private int secondsElapsed = 0; // Счетчик секунд
    @FXML
    void initialize() {
        // Начальная инициализация UI
        CircleStatus.setFill(Color.LIGHTGRAY);
        labelStatus.setText("Disabled");
         timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), _ -> {
                    secondsElapsed++;
                    LocalTime time = LocalTime.of(secondsElapsed / 3600, (secondsElapsed % 3600) / 60, secondsElapsed % 60);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                    clockLabel.setText(time.format(formatter));
                })
        );
        timeline.setCycleCount(Animation.INDEFINITE);
    }
    @FXML
    void switchBlock(MouseEvent event) {
        if (!blocked) {
            CircleStatus.setFill(Color.FORESTGREEN);
            labelStatus.setText("is blocking now");
            blocked = true;

            // Запускаем поток, если он еще не создан
            if (killerThread == null || !killerThread.isAlive()) {

                timeline.play(); // Запускаем тайме
                killerThread = new Thread(() -> {
                    while (blocked) {
                        blockerUtil.block(true);
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                });
                killerThread.setDaemon(true);
                killerThread.start();
            }
        } else {
            secondsElapsed = 0;
            timeline.stop();
            CircleStatus.setFill(Color.LIGHTGRAY);
            labelStatus.setText("Disabled");
            clockLabel.setText("00:00:00");
            blocked = false; // Отключаем блокировку
            if (killerThread != null) {
                killerThread.interrupt(); // Прерываем поток
            }
        }
    }




    @FXML
    void settingsClick(MouseEvent event) throws IOException {
        Stage stage = (Stage) labelStatus.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(BlockerMenuController.class.getResource("BlockersMenu.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 400, 600);
        stage.setScene(scene);
        stage.show();
    }


}