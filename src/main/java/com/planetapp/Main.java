package com.planetapp;

import com.planetapp.db.DatabaseManager;
import com.planetapp.ui.MainWindow;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Entry point của ứng dụng Planet Satellite Simulation
 */
public class Main {

    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }

    public static class MainApp extends Application {
        @Override
        public void start(Stage primaryStage) throws Exception {
            // Khởi tạo database
            DatabaseManager.getInstance().initialize();

            // Thiết lập và hiển thị cửa sổ chính
            MainWindow mainWindow = new MainWindow();
            mainWindow.show(primaryStage);
        }

        @Override
        public void stop() throws Exception {
            // Đóng kết nối database khi thoát
            DatabaseManager.getInstance().close();
            super.stop();
        }
    }
}

