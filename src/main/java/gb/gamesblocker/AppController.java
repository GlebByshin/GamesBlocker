package gb.gamesblocker;

import gb.gamesblocker.Blocker.BlockerUtil;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class AppController {
    @FXML
    private Circle CircleStatus;

    @FXML
    private Label labelStatus;

    private static volatile boolean blocked = false; // volatile для потокобезопасности
    private final BlockerUtil blockerUtil = new BlockerUtil();
    private Thread killerThread;

    @FXML
    void switchBlock(MouseEvent event) {
        if (!blocked) {
            CircleStatus.setFill(Color.FORESTGREEN);
            labelStatus.setText("is blocking now");
            blocked = true;

            // Запускаем поток, если он еще не создан
            if (killerThread == null || !killerThread.isAlive()) {
                killerThread = new Thread(() -> {
                    while (blocked) { // Проверяем blocked в цикле
                        blockerUtil.block(true); // Блокируем Steam
                        try {
                            Thread.sleep(2000); // Проверка каждые 2 секунды
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt(); // Восстанавливаем статус прерывания
                            break; // Выходим из цикла при прерывании
                        }
                    }
                });
                killerThread.setDaemon(true); // Поток завершится при закрытии приложения
                killerThread.start();
            }
        } else {
            CircleStatus.setFill(Color.LIGHTGRAY);
            labelStatus.setText("Disabled");
            blocked = false; // Отключаем блокировку
            if (killerThread != null) {
                killerThread.interrupt(); // Прерываем поток
            }
        }
    }

    @FXML
    void initialize() {
        // Начальная инициализация UI
        CircleStatus.setFill(Color.LIGHTGRAY);
        labelStatus.setText("Disabled");
    }
}