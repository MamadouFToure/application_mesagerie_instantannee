package sn.application_messagerie_instantanee.entity;

import lombok.*;
import sn.application_messagerie_instantanee.enumeration.MessageStatusEnum;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "messages")
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    // id : Identifiant unique (auto-incrémenté)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // sender : Utilisateur expéditeur (User)
    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    // receiver : Utilisateur destinataire (User)
    @ManyToOne
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    // contenu : Texte du message (max 1000 caractères)
    @Column(length = 1000, nullable = false)
    private String contenu;

    // dateEnvoi : Date et heure d'envoi
    @Column(name = "date_envoi", nullable = false)
    private LocalDateTime dateEnvoi;

    // statut : ENVOYE, RECU ou LU
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageStatusEnum statut;

}