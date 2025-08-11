package controller;

import java.io.IOException;
import java.sql.SQLException;

import utils.Utils;
import dao.LoginAdmin;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class LoginController
{

    @FXML
    private Button login;

    @FXML
    private AnchorPane main_form;

    @FXML
    private PasswordField password;

    @FXML
    private TextField username;

    public void login()
    {
        LoginAdmin test = new LoginAdmin();

        String user = username.getText();
        String pass = password.getText();

        if (user.isEmpty() || pass.isEmpty()) 
        {
            Utils.showAlert(AlertType.ERROR,
                    "Empty Password or Username",
                    "/resources/error.png"
            );
            return;
        }
        try {
            boolean isLogged = test.login(user, pass);
            if (isLogged)
            {
                Utils.showAlert(AlertType.INFORMATION, "Successfully Logged In!", "/resources/success.png");
                Stage stage2 = (Stage) login.getScene().getWindow();
                stage2.close();
                Parent root = FXMLLoader.load(getClass().getResource("/view/Dashboard.fxml"));
                Stage stage = new Stage();
                Scene scene = new Scene(root);
                stage.setResizable(false);
                scene.getStylesheets().add(getClass().getResource("/view/DesignDashboard.css").toExternalForm());
                stage.setScene(scene);
                stage.show();
            }
            else
            {
                Utils.showAlert(AlertType.ERROR,
                        "Wrong Password or Username",
                        "/resources/error.png"
                );
            }
        }
        catch (ClassNotFoundException | SQLException | IOException e) 
        {
            e.printStackTrace();
            Utils.showAlert(AlertType.ERROR, "Internal Error", "/resources/error.png");
        }
    }
}
