package com.example.workprif243rojusb;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class HelloApplication extends Application {
    public static EntityManagerFactory entityManagerFactory;

    @Override
    public void start(Stage stage) throws IOException {
        Properties env = new Properties();
        File envFile = new File("../.env");
        if (!envFile.exists()) envFile = new File(".env");
        if (envFile.exists()) {
            try (FileReader reader = new FileReader(envFile)) {
                env.load(reader);
            }
        }
        Map<String, String> dbSettings = new HashMap<>();
        dbSettings.put("jakarta.persistence.jdbc.url", env.getProperty("DB_URL", "jdbc:mysql://localhost:3306/PetCareJpa?createDatabaseIfNotExist=true"));
        dbSettings.put("jakarta.persistence.jdbc.user", env.getProperty("DB_USERNAME", "root"));
        dbSettings.put("jakarta.persistence.jdbc.password", env.getProperty("DB_PASSWORD", ""));
        entityManagerFactory = Persistence.createEntityManagerFactory("PetCare", dbSettings);

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("login-form.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
            System.out.println("Atsijungta nuo duomenų bazės.");
        }
    }
}