package sn.application_messagerie_instantanee.service;

import sn.application_messagerie_instantanee.entity.Message;
import sn.application_messagerie_instantanee.entity.User;

import java.util.List;

public interface IMessageService {
    Message envoyerMessage(User sender, User receiver, String contenu);
    List<Message> getHistorique(Long senderId, Long receiverId);
    List<Message> getMessagesEnAttente(Long receiverId);
    void marquerCommeRecu(Long messageId);
    void marquerCommeLu(Long messageId);
}