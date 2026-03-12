package sn.application_messagerie_instantanee.enumeration;

public enum MessageStatusEnum {

    ENVOYE("Envoyé"),
    RECU("Reçu"),
    LU("Lu");

    public final String label;

    MessageStatusEnum(String label) {
        this.label = label;
    }
}
