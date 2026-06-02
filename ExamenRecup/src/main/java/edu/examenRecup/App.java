package edu.examenRecup;

import edu.examenRecup.model.User;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Stage stage;
    private static User loggedUser;

    @Override
    public void start(Stage primaryStage) throws IOException {
        stage = primaryStage;
        showLogin();
        stage.show();
    }

    public static void showLogin() throws IOException {
        loggedUser = null;
        Scene scene = new Scene(loadFXML("login"),420,330);
        stage.setScene(scene);
        stage.setTitle("Login");
        stage.centerOnScreen();
    }
    public static void showMain(User user) throws IOException {
        loggedUser = user;
        Scene scene = new Scene(loadFXML("main"),950,640);
        stage.setScene(scene);
        stage.setTitle("Gestión de Usuarios");
        stage.centerOnScreen();
    }
    public static User getLoggedUser() {
        return loggedUser;
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return loader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}
