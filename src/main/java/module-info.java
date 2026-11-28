module com.jeffersongomes.gestaoponto {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
    requires java.sql;
    requires de.jensd.fx.glyphs.fontawesome;

    opens com.jeffersongomes.gestaoponto.controller to javafx.fxml;
    opens com.jeffersongomes.gestaoponto.ui.component to javafx.fxml;

    opens com.jeffersongomes.gestaoponto to javafx.fxml;
    exports com.jeffersongomes.gestaoponto;
}
