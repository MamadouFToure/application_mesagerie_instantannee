package sn.application_messagerie_instantanee.server;

import sn.application_messagerie_instantanee.entity.Message;
import sn.application_messagerie_instantanee.entity.User;
import sn.application_messagerie_instantanee.enumeration.StatusEnum;
import sn.application_messagerie_instantanee.network.Request;
import sn.application_messagerie_instantanee.network.Response;
import sn.application_messagerie_instantanee.repository.implement.UserRepository;
import sn.application_messagerie_instantanee.service.implement.AuthService;
import sn.application_messagerie_instantanee.service.implement.MessageService;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.logging.Logger;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private ObjectOutputStream output;
    private User userConnecte;
    private final AuthService authService;
    private final MessageService messageService;
    private final UserRepository userRepository;
    private static final Logger logger = Logger.getLogger(ClientHandler.class.getName());

    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.authService = new AuthService();
        this.messageService = new MessageService();
        this.userRepository = new UserRepository();
    }

    @Override
    public void run() {
        try {
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            ObjectInputStream input = new ObjectInputStream(socket.getInputStream()); // ✅ variable locale

            Request request;
            while ((request = (Request) input.readObject()) != null) {
                traiterRequete(request);
            }

        } catch (IOException | ClassNotFoundException e) {
            logger.warning("Connexion perdue : " + e.getMessage());
        } finally {
            deconnexionPropre();
        }
    }

    private void traiterRequete(Request request) {
        switch (request.getType()) {
            case "LOGIN":
                traiterLogin(request);
                break;
            case "REGISTER":
                traiterRegister(request);
                break;
            case "LOGOUT":
                traiterLogout();
                break;
            case "SEND_MESSAGE":
                traiterEnvoiMessage(request);
                break;
            case "GET_HISTORY":
                traiterHistorique(request);
                break;
            case "GET_USERS":
                traiterGetUsers();
                break;
            default:
                envoyerReponse(Response.error("UNKNOWN", "Type de requête inconnu."));
        }
    }

    private void traiterLogin(Request request) {
        try {
            // gérer double connexion AVANT authService
            if (Server.clientsConnectes.containsKey(request.getUsername())) {
                ClientHandler ancienClient = Server.clientsConnectes.get(request.getUsername());
                ancienClient.deconnexionPropre();
                logger.info("Ancien client déconnecté : " + request.getUsername());
            }

            User user = authService.connexion(request.getUsername(), request.getPassword());
            userConnecte = user;

            Server.clientsConnectes.put(user.getUsername(), this);
            logger.info("Connexion : " + user.getUsername()); // RG12

            Response response = Response.success("LOGIN", "Connexion réussie.");
            response.setUser(user);
            envoyerReponse(response);

            // livrer les messages en attente
            livrerMessagesEnAttente(user);

        } catch (Exception e) {
            envoyerReponse(Response.error("LOGIN", e.getMessage()));
        }
    }

    private void traiterRegister(Request request) {
        try {
            User user = authService.inscription(
                    request.getUsername(),
                    request.getPassword(),
                    request.getRole()
            );
            Response response = Response.success("REGISTER", "Inscription réussie.");
            response.setUser(user);
            envoyerReponse(response);

        } catch (Exception e) {
            envoyerReponse(Response.error("REGISTER", e.getMessage()));
        }
    }

    private void traiterLogout() {
        if (userConnecte != null) {
            logger.info("Déconnexion : " + userConnecte.getUsername()); // RG12
            envoyerReponse(Response.success("LOGOUT", "Déconnexion réussie."));
            deconnexionPropre();
        }
    }

    private void traiterEnvoiMessage(Request request) {
        try {
            User receiver = userRepository.findByUsername(request.getReceiverUsername());

            // vérifier le statut réel depuis clientsConnectes
            boolean receiverConnecte = Server.clientsConnectes.containsKey(receiver.getUsername());
            if (receiverConnecte) {
                receiver.setStatus(StatusEnum.ONLINE);
            } else {
                receiver.setStatus(StatusEnum.OFFLINE);
            }

            Message message = messageService.envoyerMessage(userConnecte, receiver, request.getContenu());

            logger.info("Message envoyé de " + userConnecte.getUsername()
                    + " à " + receiver.getUsername());

            Response response = Response.success("SEND_MESSAGE", "Message envoyé.");
            response.setMessageObj(message);
            envoyerReponse(response);

            // livrer en temps réel si destinataire vraiment connecté en mémoire
            if (receiverConnecte) {
                Response notif = Response.success("NEW_MESSAGE", "Nouveau message.");
                notif.setMessageObj(message);
                Server.envoyerAuClient(receiver.getUsername(), notif);
            }

        } catch (Exception e) {
            envoyerReponse(Response.error("SEND_MESSAGE", e.getMessage()));
        }
    }

    private void traiterHistorique(Request request) {
        try {
            List<Message> historique = messageService.getHistorique(
                    userConnecte.getId(),
                    request.getReceiverId()
            );
            Response response = Response.success("GET_HISTORY", "Historique récupéré.");
            response.setMessages(historique);
            envoyerReponse(response);

        } catch (Exception e) {
            envoyerReponse(Response.error("GET_HISTORY", e.getMessage()));
        }
    }

    private void traiterGetUsers() {
        try {
            List<User> users = userRepository.findAll();
            for (User u : users) {
                if (Server.clientsConnectes.containsKey(u.getUsername())) {
                    u.setStatus(StatusEnum.ONLINE);
                } else {
                    u.setStatus(StatusEnum.OFFLINE);
                }
            }

            Response response = Response.success("GET_USERS", "Liste récupérée.");
            response.setUsers(users);
            envoyerReponse(response);

        } catch (Exception e) {
            envoyerReponse(Response.error("GET_USERS", e.getMessage()));
        }
    }

    private void livrerMessagesEnAttente(User user) {
        List<Message> messagesEnAttente = messageService.getMessagesEnAttente(user.getId());
        for (Message message : messagesEnAttente) {
            // Marquer RECU avant l'envoi
            messageService.marquerCommeRecu(message.getId());
            Response notif = Response.success("NEW_MESSAGE", "Message en attente.");
            notif.setMessageObj(message);
            envoyerReponse(notif);
        }
    }

    public void envoyerReponse(Object response) {
        try {
            output.writeObject(response);
            output.flush();
        } catch (IOException e) {
            logger.warning("Erreur envoi réponse : " + e.getMessage());
        }
    }

    public void deconnexionPropre() {
        try {
            if (userConnecte != null) {
                // statut OFFLINE à la déconnexion
                authService.deconnexion(userConnecte.getId());
                Server.clientsConnectes.remove(userConnecte.getUsername());
                userConnecte = null;
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            logger.warning("Erreur déconnexion : " + e.getMessage());
        }
    }
}