module sn.application_messagerie_instantanee {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.persistence;
    requires java.sql;
    requires org.hibernate.orm.core;
    requires static lombok;
    requires jbcrypt;

    opens sn.application_messagerie_instantanee.entity to org.hibernate.orm.core, javafx.base;
    exports sn.application_messagerie_instantanee.entity;
    exports sn.application_messagerie_instantanee.enumeration;
    exports sn.application_messagerie_instantanee.network;
    exports sn.application_messagerie_instantanee.client;
    opens sn.application_messagerie_instantanee to javafx.fxml;
    exports sn.application_messagerie_instantanee;
    exports sn.application_messagerie_instantanee.controller;
    opens sn.application_messagerie_instantanee.controller to javafx.fxml;
}