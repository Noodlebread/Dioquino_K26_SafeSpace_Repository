module com.example.safespace {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires javafx.media;
    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires com.fasterxml.jackson.databind;

    opens safespace.UINavigation to javafx.fxml;
    opens safespace.PostManagement to javafx.fxml;
    opens safespace.AccountManager to javafx.fxml;
    exports safespace.UINavigation;
    exports safespace.PostManagement;
    exports safespace.Data;
    exports safespace.AccountManager;
    opens safespace.Data to javafx.fxml;
    exports safespace.StorageManager;
    opens safespace.StorageManager to javafx.fxml;
}