module com.jeffersongomes.gestaoponto {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
    requires java.sql;
    requires de.jensd.fx.glyphs.fontawesome;
    requires org.junit.jupiter.api;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires com.fasterxml.jackson.databind;
    requires com.github.librepdf.openpdf;
    requires org.slf4j;
    requires java.desktop;

    exports com.jeffersongomes.gestaoponto;
    exports com.jeffersongomes.gestaoponto.features.ponto to com.fasterxml.jackson.databind;

    exports com.jeffersongomes.gestaoponto.features.jornada to org.junit.platform.commons;
    exports com.jeffersongomes.gestaoponto.features.fechamento to org.junit.platform.commons;
    exports com.jeffersongomes.gestaoponto.features.calendario to org.junit.platform.commons;
    exports com.jeffersongomes.gestaoponto.shared.database to org.junit.platform.commons;
    opens com.jeffersongomes.gestaoponto.shared.database to org.junit.platform.commons;
    exports com.jeffersongomes.gestaoponto.features.folha to com.fasterxml.jackson.databind, org.junit.platform.commons;
    opens com.jeffersongomes.gestaoponto.features.funcionario to javafx.fxml, org.junit.platform.commons;
    opens com.jeffersongomes.gestaoponto.features.ponto to javafx.fxml, org.junit.platform.commons;
    opens com.jeffersongomes.gestaoponto.features.jornada to javafx.fxml, org.junit.platform.commons;
    opens com.jeffersongomes.gestaoponto.features.fechamento to javafx.fxml, org.junit.platform.commons;
    opens com.jeffersongomes.gestaoponto.features.calendario to javafx.fxml, org.junit.platform.commons;
    opens com.jeffersongomes.gestaoponto.features.folha to javafx.fxml, org.junit.platform.commons;
    opens com.jeffersongomes.gestaoponto to javafx.fxml;
    exports com.jeffersongomes.gestaoponto.features.funcionario to com.fasterxml.jackson.databind, org.junit.platform.commons;
}
