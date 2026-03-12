package sn.application_messagerie_instantanee.network;

import sn.application_messagerie_instantanee.entity.Message;
import sn.application_messagerie_instantanee.entity.User;

import java.io.Serializable;
import java.util.List;

public class Response implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;       // message d'erreur ou de succès
    private String type;          // LOGIN, REGISTER, LOGOUT, MESSAGE, HISTORY, USERS

    private User user;            // utilisateur connecté
    private List<User> users;     // liste des utilisateurs
    private Message messageObj;   // message envoyé
    private List<Message> messages; // historique

    // Constructeurs
    public Response() {}

    public Response(boolean success, String message, String type) {
        this.success = success;
        this.message = message;
        this.type = type;
    }

    // Méthodes statiques utilitaires
    public static Response success(String type, String message) {
        return new Response(true, message, type);
    }

    public static Response error(String type, String message) {
        return new Response(false, message, type);
    }

    // Getters
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getType() { return type; }
    public User getUser() { return user; }
    public List<User> getUsers() { return users; }
    public Message getMessageObj() { return messageObj; }
    public List<Message> getMessages() { return messages; }

    // Setters
    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message) { this.message = message; }
    public void setType(String type) { this.type = type; }
    public void setUser(User user) { this.user = user; }
    public void setUsers(List<User> users) { this.users = users; }
    public void setMessageObj(Message messageObj) { this.messageObj = messageObj; }
    public void setMessages(List<Message> messages) { this.messages = messages; }
}