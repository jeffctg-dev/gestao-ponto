package com.jeffersongomes.gestaoponto.shared.ui.feedback;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class JavaFXFeedback implements UIFeedback {

    @Override
    public void showInfo(String mensagem) {
        show(Alert.AlertType.INFORMATION, "Aviso", mensagem);
    }

    @Override
    public void showSuccess(String mensagem) {
        show(Alert.AlertType.INFORMATION, "Sucesso", mensagem);
    }

    @Override
    public void showWarning(String mensagem) {
        show(Alert.AlertType.WARNING, "Aviso", mensagem);
    }

    @Override
    public void showError(String mensagem) {
        show(Alert.AlertType.ERROR, "Erro", mensagem);
    }

    @Override
    public boolean showConfirmation(String acao, String entidade) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmação");
        alert.setHeaderText(null);
        alert.setContentText(String.format("Deseja realmente %s %s ?", acao, entidade));
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    @Override
    public boolean showConfirmation(String acao, String entidade, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmação");
        alert.setHeaderText(String.format("Deseja realmente %s %s ?", acao, entidade));
        alert.setContentText(mensagem);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private void show(Alert.AlertType type, String titulo, String mensagem) {
        Alert alert = new Alert(type);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

}
