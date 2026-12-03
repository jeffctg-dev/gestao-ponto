module com.jeffersongomes.gestaoponto {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
    requires java.sql;
    requires de.jensd.fx.glyphs.fontawesome;
    requires java.desktop;
    requires org.junit.jupiter.api;

    opens com.jeffersongomes.gestaoponto.controller to javafx.fxml;
    opens com.jeffersongomes.gestaoponto.model to javafx.fxml;
    opens com.jeffersongomes.gestaoponto.service to javafx.fxml;
    opens com.jeffersongomes.gestaoponto.util to javafx.fxml;
    opens com.jeffersongomes.gestaoponto.ui.component to javafx.fxml;
    opens com.jeffersongomes.gestaoponto.config to javafx.fxml;
    opens com.jeffersongomes.gestaoponto.dao to org.junit.platform.commons;


    exports com.jeffersongomes.gestaoponto;
    exports com.jeffersongomes.gestaoponto.model;
    exports com.jeffersongomes.gestaoponto.service;
    exports com.jeffersongomes.gestaoponto.util;
    exports com.jeffersongomes.gestaoponto.ui.component;
    exports com.jeffersongomes.gestaoponto.config;
    exports com.jeffersongomes.gestaoponto.dao to org.junit.platform.commons;
}
