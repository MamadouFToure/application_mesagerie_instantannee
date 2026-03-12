package sn.application_messagerie_instantanee.service.implement;

import sn.application_messagerie_instantanee.entity.Message;
import sn.application_messagerie_instantanee.entity.User;
import sn.application_messagerie_instantanee.enumeration.MessageStatusEnum;
import sn.application_messagerie_instantanee.enumeration.StatusEnum;
import sn.application_messagerie_instantanee.repository.implement.MessageRepository;
import sn.application_messagerie_instantanee.service.IMessageService;

import java.time.LocalDateTime;
import java.util.List;

public class MessageService implements IMessageService {

    private MessageRepository messageRepository;

    public MessageService() {
        this.messageRepository = new MessageRepository();
    }

    @Override
    public Message envoyerMessage(User sender, User receiver, String contenu) {
        // RG2 : expéditeur doit être connecté
        if (sender.getStatus() != StatusEnum.ONLINE) {
            throw new RuntimeException("Vous devez être connecté pour envoyer un message.");
        }

        // RG5 : destinataire doit exister
        if (receiver == null) {
            throw new RuntimeException("Le destinataire n'existe pas.");
        }

        // RG7 : contenu ne doit pas être vide ni dépasser 1000 caractères
        if (contenu == null || contenu.trim().isEmpty()) {
            throw new RuntimeException("Le message ne peut pas être vide.");
        }
        if (contenu.length() > 1000) {
            throw new RuntimeException("Le message ne peut pas dépasser 1000 caractères.");
        }

        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContenu(contenu);
        message.setDateEnvoi(LocalDateTime.now());
        message.setStatut(MessageStatusEnum.ENVOYE);

        messageRepository.insert(message);
        return message;
    }

    @Override
    public List<Message> getHistorique(Long senderId, Long receiverId) {
        // RG8 : ordre chronologique (géré dans la requête du repository)
        return messageRepository.findConversation(senderId, receiverId);
    }

    @Override
    public List<Message> getMessagesEnAttente(Long receiverId) {
        // RG6 : messages enregistrés pour utilisateur hors ligne
        return messageRepository.findPendingMessages(receiverId);
    }

    @Override
    public void marquerCommeRecu(Long messageId) {
        Message message = messageRepository.findById(messageId);
        if (message != null) {
            message.setStatut(MessageStatusEnum.RECU);
            messageRepository.update(message);
        }
    }

    @Override
    public void marquerCommeLu(Long messageId) {
        Message message = messageRepository.findById(messageId);
        if (message != null) {
            message.setStatut(MessageStatusEnum.LU);
            messageRepository.update(message);
        }
    }
}