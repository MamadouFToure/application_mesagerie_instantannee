package sn.application_messagerie_instantanee.enumeration;

public enum StatusEnum {

    ONLINE("En ligne"),
    OFFLINE("Hors ligne");

    public final String label;

    StatusEnum(String label) {
        this.label = label;
    }
}
