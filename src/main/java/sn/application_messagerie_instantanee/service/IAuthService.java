package sn.application_messagerie_instantanee.service;

import sn.application_messagerie_instantanee.entity.User;
import sn.application_messagerie_instantanee.enumeration.RoleEnum;

public interface IAuthService {
    User inscription(String username, String password, RoleEnum role);
    User connexion(String username, String password);
    void deconnexion(Long userId);
    boolean usernameExiste(String username);
}