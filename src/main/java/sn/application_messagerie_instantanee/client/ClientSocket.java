package sn.application_messagerie_instantanee.client;

import lombok.Getter;
import sn.application_messagerie_instantanee.network.Request;
import sn.application_messagerie_instantanee.network.Response;

import java.io.*;
import java.net.Socket;

public class ClientSocket {

    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    private Socket socket;
    private ObjectOutputStream output;
    @Getter
    private ObjectInputStream input;

    private static ClientSocket instance;

    public static synchronized ClientSocket getInstance() {
        if (instance == null) {
            instance = new ClientSocket();
        }
        return instance;
    }

    public static void resetInstance() {
        instance = null;
    }

    public void connecter() throws IOException {
        if (estConnecte()) return; // évite double connexion
        socket = new Socket(HOST, PORT);
        output = new ObjectOutputStream(socket.getOutputStream());
        output.flush(); // Très important !
        input = new ObjectInputStream(socket.getInputStream());
    }

    public void envoyerRequete(Request request) throws IOException {
        output.writeObject(request);
        output.flush();
    }

    public Response recevoirReponse() throws IOException, ClassNotFoundException {
        return (Response) input.readObject();
    }

    public boolean estConnecte() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public void fermer() throws IOException {
        if (socket != null) socket.close();
    }

}