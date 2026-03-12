package sn.application_messagerie_instantanee.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import sn.application_messagerie_instantanee.repository.implement.UserRepository;
import sn.application_messagerie_instantanee.enumeration.StatusEnum;

public class Server {

    private static final int PORT = 5000;
    private static final Logger logger = Logger.getLogger(Server.class.getName());

    public static ConcurrentHashMap<String, ClientHandler> clientsConnectes = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        // Mettre tous les utilisateurs OFFLINE au démarrage en une seule transaction
        UserRepository userRepo = new UserRepository();
        userRepo.mettreToUsOffline();
        logger.info("Tous les utilisateurs mis hors ligne.");

        logger.info("Démarrage du serveur sur le port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            logger.info("Serveur démarré. En attente de connexions...");

            while (true) {
                Socket socket = serverSocket.accept();
                logger.info("Nouvelle connexion : " + socket.getInetAddress());

                ClientHandler clientHandler = new ClientHandler(socket);
                Thread thread = new Thread(clientHandler);
                thread.setDaemon(false); // thread principal, pas daemon
                thread.start();
            }

        } catch (IOException e) {
            logger.severe("Erreur serveur : " + e.getMessage());
        }
    }

    public static void envoyerAuClient(String username, Object response) {
        ClientHandler handler = clientsConnectes.get(username);
        if (handler != null) {
            handler.envoyerReponse(response);
        }
    }

    public static void deconnecterClient(String username) {
        ClientHandler handler = clientsConnectes.get(username);
        if (handler != null) {
            handler.deconnexionPropre();
            clientsConnectes.remove(username);
            logger.info("Ancien client " + username + " déconnecté pour permettre nouvelle connexion.");
        }
    }
}