package sn.application_messagerie_instantanee.enumeration;

public enum RoleEnum {
    ORGANISATEUR("Organisateur"),
    MEMBRE("Membre"),
    BENEVOLE("Bénévole");

    public final String label;

    RoleEnum(String label) {
        this.label = label;
    }
}
