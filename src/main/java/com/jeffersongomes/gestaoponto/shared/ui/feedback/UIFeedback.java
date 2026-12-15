package com.jeffersongomes.gestaoponto.shared.ui.feedback;

public interface UIFeedback {
    void showInfo(String message);
    void showWarning(String message);
    void showError(String message);
    void showSuccess(String message);
    boolean showConfirmation(String action, String message);
    boolean showConfirmation(String acao, String entidade, String mensagem);
}