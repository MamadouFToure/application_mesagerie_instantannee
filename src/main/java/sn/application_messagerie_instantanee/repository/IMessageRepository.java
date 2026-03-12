package sn.application_messagerie_instantanee.repository;

import sn.application_messagerie_instantanee.entity.Message;

import java.util.List;

public interface IMessageRepository {
    void insert(Message message);
    Message findById(Long id);
    List<Message> findConversation(Long senderId, Long receiverId);
    List<Message> findPendingMessages(Long receiverId);
    void update(Message message);
    void delete(Long id);
}