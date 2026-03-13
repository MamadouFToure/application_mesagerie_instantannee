package sn.application_messagerie_instantanee.network;

import lombok.Getter;
import lombok.Setter;
import sn.application_messagerie_instantanee.enumeration.RoleEnum;

import java.io.Serial;
import java.io.Serializable;

@Setter
@Getter
public class Request implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String type; // LOGIN, REGISTER, LOGOUT, SEND_MESSAGE, GET_HISTORY, GET_USERS
    // Authentification
    private String username;
    private String password;
    private RoleEnum role;
    // Message
    private String receiverUsername;
    private String contenu;
    private Long receiverId;

    public Request(String type) {
        this.type = type;
    }

}