package edu.examenRecup.controller;

import edu.examenRecup.App;
import edu.examenRecup.model.Role;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.lang.classfile.Label;

public class MainController {
    @FXML
    private Label titleLabel;
    @FXML
    private Label welcomeLabel;
    @FXML
    private FlowPane cardsContainer;
    @FXML
    private VBox adminPanel;
    @FXML
    private TextField idField;
    @FXML
    private TextField nombreField;
    @FXML
    private TextField nicknameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField edadField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private ComboBox<Role> roleComboBox;
    @FXML
    private Label adminMessageLabel;


    @FXML
    private void initialize() {
        loggedUser = App.getLoggedUser();
        roleComboBox.getItems().setAll(Role.values());
        idField.setEditable(false);
        idField.setDisable(true);

        boolean admin = loggedUser.getRole() == Role.admin;


    }

}
