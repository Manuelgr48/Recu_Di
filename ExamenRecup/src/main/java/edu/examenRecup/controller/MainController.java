
package edu.examenRecup.controller;

import edu.examenRecup.App;
import edu.examenRecup.dao.UserDAO;
import edu.examenRecup.model.Role;
import edu.examenRecup.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.List;

import static edu.examenRecup.App.loggedUser;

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
        User u = App.getLoggedUser();
        if (u == null) {
            try {
                App.showLogin();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }

        loggedUser = u;
        roleComboBox.getItems().setAll(Role.values());
        idField.setEditable(false);
        idField.setDisable(true);

        boolean admin = loggedUser.getRole() == Role.admin;
        adminPanel.setVisible(admin);
        adminPanel.setManaged(admin);

        welcomeLabel.setText("Bienvenido, " + loggedUser.getNombre());
        titleLabel.setText(admin ? "Panel de Administración" : "Vista de Usuarios");

        refreshCards();
    }

    @FXML
    private void handleLogout() {
        try {
            App.showLogin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void refreshCards() {
        cardsContainer.getChildren().clear();

        List<User> users = new UserDAO().getAllUsers();
        for (User user : users) {;
            cardsContainer.getChildren().add(createUserCard(user));
        }
    }

    private VBox createUserCard(User user) {
        VBox card = new VBox(8);
        card.getStyleClass().add("user-card-normal");

        Label nameLabel = new Label(user.getNombre());
        Label nicknameLabel = new Label(user.getNickname());
        Label emailLabel = new Label(user.getEmail());
        Label ageLabel = new Label(String.valueOf(user.getEdad()));
        Label roleLabel = new Label(user.getRole().name());

        nameLabel.getStyleClass().add("card-name-label");
        nicknameLabel.getStyleClass().add("card-nickname-normal");
        emailLabel.getStyleClass().add("card-info-data");
        ageLabel.getStyleClass().add("card-info-data");
        roleLabel.getStyleClass().add(user.getRole() == Role.admin ? "role-admin" : "role-user");

        card.getChildren().addAll(nameLabel, nicknameLabel, emailLabel, ageLabel, roleLabel);

        if (loggedUser != null && loggedUser.getRole() == Role.admin) {
            card.getStyleClass().add("user-card-admin-hover");
            card.setOnMouseClicked(event -> fillForm(user));
        }
        return card;
    }

    private void fillForm(User user) {
        idField.setText(String.valueOf(user.getId()));
        nombreField.setText(user.getNombre());
        nicknameField.setText(user.getNickname());
        emailField.setText(user.getEmail());
        edadField.setText(String.valueOf(user.getEdad()));
        passwordField.setText(user.getPassword());
        roleComboBox.setValue(user.getRole());
    }

    @FXML
    private void clearForm() {
        idField.clear();
        nombreField.clear();
        nicknameField.clear();
        emailField.clear();
        edadField.clear();
        passwordField.clear();
        roleComboBox.getSelectionModel().clearSelection();
        adminMessageLabel.setText("");
        adminMessageLabel.getStyleClass().removeAll("message-success", "message-error");
    }

    private User readUserFromForm(boolean update) {
        if (isBlank(nombreField.getText())
                || isBlank(nicknameField.getText())
                || isBlank(emailField.getText())
                || isBlank(edadField.getText())
                || isBlank(passwordField.getText())
                || roleComboBox.getValue() == null) {
            showError("Por favor, complete todos los campos.");
            return null;
        }
        if (update && isBlank(idField.getText())) {
            showError("Seleccione un usuario para actualizar.");
            return null;
        }
        User user = new User();
        if (update) {
            user.setId(Integer.parseInt(idField.getText()));
        }
        user.setNombre(nombreField.getText().trim());
        user.setNickname(nicknameField.getText().trim());
        user.setEmail(emailField.getText().trim());
        user.setEdad(Integer.parseInt(edadField.getText().trim()));
        user.setPassword(passwordField.getText().trim());
        user.setRole(roleComboBox.getValue());
        return user;
    }

    private boolean validateUniqueNicknameAndEmail(User user) {
        for (User existingUser : new UserDAO().getAllUsers()) {
            boolean sameUser = user.getId() != 0 && existingUser.getId() == user.getId();

            if (!sameUser && existingUser.getNickname().equalsIgnoreCase(user.getNickname())) {
                showError("El nickname ya está en uso por otro usuario.");
                return false;
            }
            if (!sameUser && existingUser.getEmail().equalsIgnoreCase(user.getEmail())) {
                showError("El email ya está en uso por otro usuario.");
                return false;
            }
        }
        return true;
    }

    @FXML
    private void handleAdd() {
        User user = readUserFromForm(false);
        if (user == null) {
            return;
        }

        if (!validateUniqueNicknameAndEmail(user)) {
            return;
        }
        if (new UserDAO().createUser(user)) {
            showSuccess("Usuario creado exitosamente.");
            refreshCards();
            clearForm();
        } else {
            showError("Error al crear el usuario. Intente de nuevo.");
        }
    }

    @FXML
    private void handleUpdate() {
        User user = readUserFromForm(true);
        if (user == null) {
            return;
        }
        if (!validateUniqueNicknameAndEmail(user)) {
            return;
        }
        if (new UserDAO().updateUser(user)) {
            showSuccess("Usuario actualizado exitosamente.");
            refreshCards();
            clearForm();
        } else {
            showError("Error al actualizar el usuario. Intente de nuevo.");
        }
    }

    @FXML
    private void handleDelete() {
        if (isBlank(idField.getText())) {
            showError("Seleccione un usuario para eliminar.");
            return;
        }
        int userId = Integer.parseInt(idField.getText());
        if (new UserDAO().deleteUser(userId)) {
            showSuccess("Usuario eliminado exitosamente.");
            refreshCards();
            clearForm();
        } else {
            showError("Error al eliminar el usuario. Intente de nuevo.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void showSuccess(String message) {
        adminMessageLabel.setText(message);
        adminMessageLabel.getStyleClass().removeAll("message-error", "message-success");
        adminMessageLabel.getStyleClass().add("message-success");
    }

    private void showError(String message) {
        adminMessageLabel.setText(message);
        adminMessageLabel.getStyleClass().removeAll("message-error", "message-success");
        adminMessageLabel.getStyleClass().add("message-error");
    }
}