package sn.application_messagerie_instantanee.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sn.application_messagerie_instantanee.client.ClientSocket;
import sn.application_messagerie_instantanee.network.Request;
import sn.application_messagerie_instantanee.network.Response;

import java.io.IOException;

public class LoginController {

    @FXML private Button btn_connecter;
    @FXML private Label lbl_message;
    @FXML private TextField txt_password;
    @FXML private TextField txt_username;

    @FXML
    void allerInscription(ActionEvent event) {
        try {
            // Chemin complet depuis src/main/resources
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/sn/application_messagerie_instantanee/inscription.fxml")
            );
            Stage stage = (Stage) btn_connecter.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Messagerie — Inscription");
            stage.show();
        } catch (IOException e) {
            lbl_message.setText("Erreur navigation : " + e.getMessage());
        }
    }

    @FXML
    void seConnecter(ActionEvent event) {
        String username = txt_username.getText().trim();
        String password = txt_password.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lbl_message.setText("Veuillez remplir tous les champs.");
            return;
        }

        try {
            ClientSocket.getInstance().connecter();

            Request request = new Request("LOGIN");
            request.setUsername(username);
            request.setPassword(password);

            ClientSocket.getInstance().envoyerRequete(request);
            Response response = ClientSocket.getInstance().recevoirReponse();

            if (response.isSuccess()) {
                ouvrirChat(response);
            } else {
                lbl_message.setText(response.getMessage());
            }

        } catch (IOException | ClassNotFoundException e) {
            lbl_message.setText("Impossible de se connecter au serveur.");
        }
    }

    private void ouvrirChat(Response response) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/sn/application_messagerie_instantanee/chat.fxml")
        );
        Stage stage = (Stage) btn_connecter.getScene().getWindow();
        stage.setScene(new Scene(loader.load()));

        ChatController chatController = loader.getController();
        chatController.initialiser(response.getUser());

        stage.setTitle("Messagerie — " + response.getUser().getUsername());
        stage.show();
    }
}