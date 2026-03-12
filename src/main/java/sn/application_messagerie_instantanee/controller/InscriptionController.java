package sn.application_messagerie_instantanee.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import sn.application_messagerie_instantanee.client.ClientSocket;
import sn.application_messagerie_instantanee.enumeration.RoleEnum;
import sn.application_messagerie_instantanee.network.Request;
import sn.application_messagerie_instantanee.network.Response;

import java.io.IOException;

public class InscriptionController {

    @FXML private Button btn_inscription;
    @FXML private ComboBox<RoleEnum> cb_role;
    @FXML private Label lbl_message;
    @FXML private TextField txt_password;
    @FXML private TextField txt_username;

    @FXML
    public void initialize() {
        cb_role.getItems().addAll(RoleEnum.values());
        cb_role.setValue(RoleEnum.MEMBRE);
    }

    @FXML
    void aller_connexion(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/sn/application_messagerie_instantanee/login.fxml")
            );
            Stage stage = (Stage) btn_inscription.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Messagerie — Connexion");
            stage.show();
        } catch (IOException e) {
            lbl_message.setText("Erreur navigation : " + e.getMessage());
        }
    }

    @FXML
    void inscription(ActionEvent event) {
        String username = txt_username.getText().trim();
        String password = txt_password.getText().trim();
        RoleEnum role = cb_role.getValue();

        if (username.isEmpty() || password.isEmpty()) {
            lbl_message.setText("Veuillez remplir tous les champs.");
            return;
        }

        try {
            ClientSocket.getInstance().connecter();

            Request request = new Request("REGISTER");
            request.setUsername(username);
            request.setPassword(password);
            request.setRole(role);

            ClientSocket.getInstance().envoyerRequete(request);
            Response response = ClientSocket.getInstance().recevoirReponse();

            lbl_message.setText(response.getMessage());

            if (response.isSuccess()) {
                // ✅ Fermer le socket après inscription
                // pour que LoginController puisse créer une nouvelle connexion propre
                ClientSocket.getInstance().fermer();
                ClientSocket.resetInstance();
                aller_connexion(event);
            }

        } catch (IOException | ClassNotFoundException e) {
            lbl_message.setText("Impossible de se connecter au serveur.");
        }
    }
}