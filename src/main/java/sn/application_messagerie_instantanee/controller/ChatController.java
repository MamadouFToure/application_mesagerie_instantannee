package sn.application_messagerie_instantanee.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import sn.application_messagerie_instantanee.client.ClientSocket;
import sn.application_messagerie_instantanee.entity.Message;
import sn.application_messagerie_instantanee.entity.User;
import sn.application_messagerie_instantanee.enumeration.RoleEnum;
import sn.application_messagerie_instantanee.network.Request;
import sn.application_messagerie_instantanee.network.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ChatController {

    @FXML private Button btn_deconnecter;
    @FXML private Button btn_envoyer;
    @FXML private Label lbl_user_connecte;
    @FXML private ListView<String> lv_messages;
    @FXML private ListView<String> lv_users;
    @FXML private TextField txt_message;
    @FXML private Label lbl_nom_conversation;
    @FXML private Label lbl_statut_conversation;

    private User userConnecte;
    private User userSelectionne;
    private ObservableList<String> messages = FXCollections.observableArrayList();
    private ObservableList<String> users = FXCollections.observableArrayList();
    private List<User> listeUsers = new ArrayList<>();
    private boolean deconnexionVolontaire = false;

    public void initialiser(User user) {
        this.userConnecte = user;
        lbl_user_connecte.setText(user.getUsername() + " (" + user.getRole().label + ")");
        lv_messages.setItems(messages);
        lv_users.setItems(users);

        lv_users.setOnMouseClicked(event -> {
            String usernameAvecStatut = lv_users.getSelectionModel().getSelectedItem();
            if (usernameAvecStatut != null) {
                String username = usernameAvecStatut
                        .replace("🟢 ", "")
                        .replace("🔴 ", "");

                lbl_nom_conversation.setText(username);

                if (usernameAvecStatut.startsWith("🟢")) {
                    lbl_statut_conversation.setText("● en ligne");
                    lbl_statut_conversation.setStyle("-fx-font-size: 11px; -fx-text-fill: #25D366;");
                } else {
                    lbl_statut_conversation.setText("● hors ligne");
                    lbl_statut_conversation.setStyle("-fx-font-size: 11px; -fx-text-fill: #999999;");
                }

                chargerHistorique(usernameAvecStatut);
            }
        });
        demarrerEcoute();
        new Thread(() -> {
            try {
                Thread.sleep(200);
                Platform.runLater(() -> chargerUtilisateurs());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(2), e -> chargerUtilisateurs())
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    @FXML
    void envoyerMessage(ActionEvent event) {
        String contenu = txt_message.getText().trim();
        if (contenu.isEmpty() || userSelectionne == null) return;

        try {
            Request request = new Request("SEND_MESSAGE");
            request.setReceiverUsername(userSelectionne.getUsername());
            request.setContenu(contenu);
            ClientSocket.getInstance().envoyerRequete(request);
            txt_message.clear();
            String statutActuel = userSelectionne.getStatus().name().equals("ONLINE")
                    ? "🟢 " : "🔴 ";
            chargerHistorique(statutActuel + userSelectionne.getUsername());

        } catch (IOException e) {
            afficherAlerte("Erreur lors de l'envoi du message.");
        }
    }

    @FXML
    void seDeconnecter(ActionEvent event) {
        try {
            deconnexionVolontaire = true;
            Request request = new Request("LOGOUT");
            ClientSocket.getInstance().envoyerRequete(request);
            ClientSocket.getInstance().fermer();
            ClientSocket.resetInstance();
            retourLogin();
        } catch (IOException e) {
            afficherAlerte("Erreur lors de la déconnexion.");
        }
    }

    private void chargerUtilisateurs() {
        try {
            Request request = new Request("GET_USERS");
            ClientSocket.getInstance().envoyerRequete(request);
        } catch (IOException e) {
            afficherAlerte("Erreur chargement utilisateurs.");
        }
    }

    private void chargerHistorique(String usernameAvecStatut) {
        String username = usernameAvecStatut
                .replace("🟢 ", "")
                .replace("🔴 ", "");
        userSelectionne = null;

        for (User u : listeUsers) {
            if (u.getUsername().equals(username)) {
                userSelectionne = u;
                break;
            }
        }

        if (userSelectionne == null) return;

        try {
            Request request = new Request("GET_HISTORY");
            request.setReceiverId(userSelectionne.getId());
            ClientSocket.getInstance().envoyerRequete(request);
        } catch (IOException e) {
            afficherAlerte("Erreur chargement historique.");
        }
    }

    private void demarrerEcoute() {
        Thread ecoute = new Thread(() -> {
            try {
                while (true) {
                    Response response = (Response) ClientSocket.getInstance()
                            .getInput().readObject();

                    switch (response.getType()) {

                        case "GET_USERS":
                            if (response.isSuccess()) {
                                Platform.runLater(() -> {
                                    String selectedUsername = userSelectionne != null
                                            ? userSelectionne.getUsername() : null;

                                    listeUsers = response.getUsers();
                                    users.clear();

                                    for (User u : listeUsers) {
                                        if (!u.getUsername().equals(userConnecte.getUsername())) {
                                            if (userConnecte.getRole() == RoleEnum.ORGANISATEUR
                                                    || u.getStatus().name().equals("ONLINE")) {
                                                String statut = u.getStatus().name().equals("ONLINE")
                                                        ? "🟢 " : "🔴 ";
                                                users.add(statut + u.getUsername());
                                            }
                                        }
                                    }

                                    if (selectedUsername != null) {
                                        for (User u : listeUsers) {
                                            if (u.getUsername().equals(selectedUsername)) {
                                                userSelectionne = u;
                                                if (u.getStatus().name().equals("ONLINE")) {
                                                    lbl_statut_conversation.setText("● en ligne");
                                                    lbl_statut_conversation.setStyle(
                                                            "-fx-font-size: 11px; -fx-text-fill: #25D366;");
                                                } else {
                                                    lbl_statut_conversation.setText("● hors ligne");
                                                    lbl_statut_conversation.setStyle(
                                                            "-fx-font-size: 11px; -fx-text-fill: #999999;");
                                                }
                                                break;
                                            }
                                        }
                                    }
                                });
                            }
                            break;

                        case "GET_HISTORY":
                            if (response.isSuccess()) {
                                Platform.runLater(() -> {
                                    messages.clear();
                                    for (Message m : response.getMessages()) {
                                        String prefix = m.getSender().getUsername()
                                                .equals(userConnecte.getUsername()) ?
                                                "Moi" : m.getSender().getUsername();
                                        messages.add(prefix + " : " + m.getContenu());
                                    }
                                });
                            }
                            break;

                        case "SEND_MESSAGE":
                            break;

                        case "NEW_MESSAGE":
                            Message message = response.getMessageObj();
                            Platform.runLater(() -> {
                                String senderUsername = message.getSender().getUsername();
                                messages.add(senderUsername + " : " + message.getContenu());
                                chargerUtilisateurs();
                                // Mettre à jour userSelectionne si pas encore défini
                                if (userSelectionne == null) {
                                    for (User u : listeUsers) {
                                        if (u.getUsername().equals(senderUsername)) {
                                            userSelectionne = u;
                                            lbl_nom_conversation.setText(senderUsername);
                                            lbl_statut_conversation.setText("● en ligne");
                                            lbl_statut_conversation.setStyle(
                                                    "-fx-font-size: 11px; -fx-text-fill: #25D366;");
                                            break;
                                        }
                                    }
                                }
                            });
                            break;

                        default:
                            break;
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                Platform.runLater(() -> {
                    if (!deconnexionVolontaire) {
                        afficherAlerte("Connexion au serveur perdue.");
                    }
                    retourLogin();
                });
            }
        });
        ecoute.setDaemon(true);
        ecoute.start();
    }

    private void retourLogin() {
        try {
            ClientSocket.resetInstance();
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/sn/application_messagerie_instantanee/login.fxml")
            );
            Stage stage = (Stage) btn_deconnecter.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Messagerie — Connexion");
            stage.show();
        } catch (IOException e) {
            afficherAlerte("Erreur navigation : " + e.getMessage());
        }
    }

    private void afficherAlerte(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setContentText(message);
        alert.showAndWait();
    }
}