module sn.application_messagerie_instantanee {
    requires javafx.controls;
    requires javafx.fxml;


    opens sn.application_messagerie_instantanee to javafx.fxml;
    exports sn.application_messagerie_instantanee;
}