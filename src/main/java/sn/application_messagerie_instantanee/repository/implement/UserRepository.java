package sn.application_messagerie_instantanee.repository.implement;

import sn.application_messagerie_instantanee.entity.User;
import sn.application_messagerie_instantanee.enumeration.StatusEnum;
import sn.application_messagerie_instantanee.repository.IUserRepository;
import sn.application_messagerie_instantanee.utils.JPAUtil;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import java.util.List;

public class UserRepository implements IUserRepository {

    private EntityManager entityManager;

    public UserRepository() {
        entityManager = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public void insert(User user) {
        entityManager.getTransaction().begin();
        entityManager.persist(user);
        entityManager.getTransaction().commit();
    }

    @Override
    public User findById(Long id) {
        return entityManager.find(User.class, id);
    }

    @Override
    public User findByUsername(String username) {
        try {
            return entityManager.createQuery(
                            "SELECT u FROM User u WHERE u.username = :username", User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public List<User> findAll() {
        return entityManager.createQuery(
                        "SELECT u FROM User u", User.class)
                .getResultList();
    }

    @Override
    public List<User> findAllOnline() {
        return entityManager.createQuery(
                        "SELECT u FROM User u WHERE u.status = :status", User.class)
                .setParameter("status", StatusEnum.ONLINE)
                .getResultList();
    }

    @Override
    public void update(User user) {
        entityManager.getTransaction().begin();
        entityManager.merge(user);
        entityManager.getTransaction().commit();
    }

    @Override
    public void delete(Long id) {
        User user = findById(id);
        if (user != null) {
            entityManager.getTransaction().begin();
            entityManager.remove(user);
            entityManager.getTransaction().commit();
        }
    }

    @Override
    public void updateStatus(Long id, StatusEnum status) {
        User user = findById(id);
        if (user != null) {
            user.setStatus(status);
            update(user);
        }
    }

    // Méthode ajoutée : mettre tous les users OFFLINE en une seule transaction
    public void mettreToUsOffline() {
        entityManager.getTransaction().begin();
        entityManager.createQuery(
                        "UPDATE User u SET u.status = :status")
                .setParameter("status", StatusEnum.OFFLINE)
                .executeUpdate();
        entityManager.getTransaction().commit();
    }
}