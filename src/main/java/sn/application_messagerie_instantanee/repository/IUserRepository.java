package sn.application_messagerie_instantanee.repository;

import sn.application_messagerie_instantanee.entity.User;
import sn.application_messagerie_instantanee.enumeration.StatusEnum;

import java.util.List;

public interface IUserRepository {
    void insert(User user);
    User findById(Long id);
    User findByUsername(String username);
    List<User> findAll();
    List<User> findAllOnline();
    void update(User user);
    void delete(Long id);
    void updateStatus(Long id, StatusEnum status);
    void mettreToUsOffline();
}