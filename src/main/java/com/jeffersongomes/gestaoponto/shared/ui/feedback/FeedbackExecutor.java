package com.jeffersongomes.gestaoponto.shared.ui.feedback;

import java.util.function.Supplier;
import com.jeffersongomes.gestaoponto.shared.exception.ValidationException;

/**
 * Classe utilitária para executar ações com feedback unificado.
 */
public final class FeedbackExecutor {

    private FeedbackExecutor() {
    }

    public static <T> T executar(UIFeedback feedback, Supplier<T> acao) {
        try {
            return acao.get();
        } catch (ValidationException e) {
            feedback.showWarning(e.getMessage());
        } catch (RuntimeException e) {
            feedback.showError(e.getMessage());
            e.printStackTrace(); // TODO revisar
        }
        return null;
    }

    public static void executar(UIFeedback feedback, Runnable acao) {
        try {
            acao.run();
        } catch (ValidationException e) {
            feedback.showWarning(e.getMessage());
        } catch (RuntimeException e) {
            feedback.showError(e.getMessage());
            e.printStackTrace(); // TODO revisar

        }
    }

}