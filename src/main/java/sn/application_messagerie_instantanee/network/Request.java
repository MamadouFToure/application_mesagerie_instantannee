package sn.application_messagerie_instantanee.network;

import sn.application_messagerie_instantanee.enumeration.RoleEnum;

import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    // Type de requête
    private String type; // LOGIN, REGISTER, LOGOUT, SEND_MESSAGE, GET_HISTORY, GET_USERS

    // Authentification
    private String username;
    private String password;
    private RoleEnum role;

    // Message
    private String receiverUsername;
    private String contenu;

    // Identifiants
    private Long userId;
    private Long receiverId;

    // Constructeurs
    public Request() {}

    public Request(String type) {
        this.type = type;
    }

    // Getters
    public String getType() { return type; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public RoleEnum getRole() { return role; }
    public String getReceiverUsername() { return receiverUsername; }
    public String getContenu() { return contenu; }
    public Long getUserId() { return userId; }
    public Long getReceiverId() { return receiverId; }

    // Setters
    public void setType(String type) { this.type = type; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(RoleEnum role) { this.role = role; }
    public void setReceiverUsername(String receiverUsername) { this.receiverUsername = receiverUsername; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }
}