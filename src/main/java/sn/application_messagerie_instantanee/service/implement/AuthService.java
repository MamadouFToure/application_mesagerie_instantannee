package sn.application_messagerie_instantanee.service.implement;

import org.mindrot.jbcrypt.BCrypt;
import sn.application_messagerie_instantanee.entity.User;
import sn.application_messagerie_instantanee.enumeration.RoleEnum;
import sn.application_messagerie_instantanee.enumeration.StatusEnum;
import sn.application_messagerie_instantanee.repository.implement.UserRepository;
import sn.application_messagerie_instantanee.service.IAuthService;

import java.time.LocalDateTime;

public class AuthService implements IAuthService {

    private UserRepository userRepository;

    public AuthService() {
        this.userRepository = new UserRepository();
    }

    @Override
    public User inscription(String username, String password, RoleEnum role) {
        // RG1 : username doit être unique
        if (usernameExiste(username)) {
            throw new RuntimeException("Ce nom d'utilisateur existe déjà.");
        }

        // RG9 : mot de passe haché
        String passwordHache = BCrypt.hashpw(password, BCrypt.gensalt());

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordHache);
        user.setRole(role);
        user.setStatus(StatusEnum.OFFLINE);
        user.setDateCreation(LocalDateTime.now());

        userRepository.insert(user);
        return user;
    }

    @Override
    public User connexion(String username, String password) {
        User user = userRepository.findByUsername(username);

        // RG2 : vérifier que l'utilisateur existe
        if (user == null) {
            throw new RuntimeException("Utilisateur introuvable.");
        }

        // RG9 : vérifier le mot de passe haché
        if (!BCrypt.checkpw(password, user.getPassword())) {
            throw new RuntimeException("Mot de passe incorrect.");
        }

        // ✅ RG3 : la double connexion est gérée dans ClientHandler
        // avant l'appel à cette méthode, donc pas de vérification ici

        // RG4 : à la connexion le statut devient ONLINE
        userRepository.updateStatus(user.getId(), StatusEnum.ONLINE);
        user.setStatus(StatusEnum.ONLINE);

        return user;
    }

    @Override
    public void deconnexion(Long userId) {
        // RG4 : à la déconnexion le statut devient OFFLINE
        userRepository.updateStatus(userId, StatusEnum.OFFLINE);
    }

    @Override
    public boolean usernameExiste(String username) {
        return userRepository.findByUsername(username) != null;
    }
}