package sn.application_messagerie_instantanee.repository.implement;

import sn.application_messagerie_instantanee.entity.Message;
import sn.application_messagerie_instantanee.enumeration.MessageStatusEnum;
import sn.application_messagerie_instantanee.repository.IMessageRepository;
import sn.application_messagerie_instantanee.utils.JPAUtil;

import javax.persistence.EntityManager;
import java.util.List;

public class MessageRepository implements IMessageRepository {

    private EntityManager entityManager;

    public MessageRepository() {
        entityManager = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public void insert(Message message) {
        entityManager.getTransaction().begin();
        entityManager.persist(message);
        entityManager.getTransaction().commit();
    }

    @Override
    public Message findById(Long id) {
        return entityManager.find(Message.class, id);
    }

    // RG8 : historique par ordre chronologique
    @Override
    public List<Message> findConversation(Long senderId, Long receiverId) {
        return entityManager.createQuery(
                        "SELECT m FROM Message m WHERE " +
                                "(m.sender.id = :senderId AND m.receiver.id = :receiverId) OR " +
                                "(m.sender.id = :receiverId AND m.receiver.id = :senderId) " +
                                "ORDER BY m.dateEnvoi ASC", Message.class)
                .setParameter("senderId", senderId)
                .setParameter("receiverId", receiverId)
                .getResultList();
    }

    // RG6 : messages en attente pour utilisateur hors ligne
    @Override
    public List<Message> findPendingMessages(Long receiverId) {
        return entityManager.createQuery(
                        "SELECT m FROM Message m WHERE m.receiver.id = :receiverId " +
                                "AND m.statut = :statut ORDER BY m.dateEnvoi ASC", Message.class)
                .setParameter("receiverId", receiverId)
                .setParameter("statut", MessageStatusEnum.ENVOYE)
                .getResultList();
    }

    @Override
    public void update(Message message) {
        entityManager.getTransaction().begin();
        entityManager.merge(message);
        entityManager.getTransaction().commit();
    }
}