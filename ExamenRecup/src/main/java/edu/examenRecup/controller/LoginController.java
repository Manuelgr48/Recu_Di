package edu.examenRecup.controller;

import edu.examenRecup.App;
import edu.examenRecup.dao.UserDAO;
import edu.examenRecup.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;


public class LoginController {

    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (isBlank(email) || isBlank(password)) {
            errorLabel.setText("Por favor, complete todos los campos.");
            return;
        }
        User user = userDAO.authenticate(email.trim(), password.trim());
        if (user == null) {
            showError("Credenciales incorrectas. Intente de nuevo.");
            return;
        }
        try{
            App.showMain(user);
        }catch (IOException e){
            showError("Error al cargar la pantalla principal.");
            e.printStackTrace();
        }
    }
    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
    private void showError(String message) {
        errorLabel.setText(message);
    }
}
