package com.jeffersongomes.gestaoponto;

import com.jeffersongomes.gestaoponto.config.AppContainer;
import com.jeffersongomes.gestaoponto.features.ponto.MarcacaoPontoService;
import com.jeffersongomes.gestaoponto.shared.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.shared.ui.feedback.UIFeedback;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PrincipalController {

    private final UIFeedback feedback;
    private final MarcacaoPontoService marcacaoPontoService;

    @FXML
    private StackPane contentPane;

    @FXML
    private VBox homeContent;

    @FXML
    private void abrirTelaPrincipal() {
        contentPane.getChildren().setAll(homeContent);
    }

    @FXML
    private void abrirTelaFuncionario() {
        carregarTela("/com/jeffersongomes/gestaoponto/view/funcionario/funcionario.fxml");
    }

    @FXML
    private void abrirTelaJornadaTrabalho() {
        carregarTela("/com/jeffersongomes/gestaoponto/view/jornada/jornada-trabalho.fxml");
    }

    @FXML
    private void abrirTelaDataEspecial() {
        carregarTela("/com/jeffersongomes/gestaoponto/view/calendario/data-especial.fxml");
    }

    @FXML
    private void abrirTelaAjustePonto() {
        carregarTela("/com/jeffersongomes/gestaoponto/view/ponto/ajuste-ponto.fxml");
    }

    @FXML
    private void abrirTelaAusencia() {
        carregarTela("/com/jeffersongomes/gestaoponto/view/ponto/ausencia.fxml");
    }

    @FXML
    private void abrirTelaFechamentoPonto() {
        carregarTela("/com/jeffersongomes/gestaoponto/view/fechamento/fechamento-ponto.fxml");
    }

    @FXML
    private void abrirTelaFolhaPonto() {
        carregarTela("/com/jeffersongomes/gestaoponto/view/folha/folha-ponto.fxml");
    }

    private static final Logger logger = Logger.getLogger(PrincipalController.class.getName());
    private final AppContainer container;

    public PrincipalController(AppContainer container, UIFeedback feedback, MarcacaoPontoService marcacaoPontoService) {
        this.container = container;
        this.feedback = feedback;
        this.marcacaoPontoService = marcacaoPontoService;
    }

    private void carregarTela(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(container::createController);
            Parent tela = loader.load();
            StackPane.setAlignment(tela, Pos.CENTER);
            contentPane.getChildren().setAll(tela);
        } catch (IOException e) {
            logger.log(Level.WARNING, "Erro ao carregar tela: " + fxmlPath, e);
        }
    }

    @FXML
    public void importarMarcacoes() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivos .dat", "*.dat"));
        File arquivoSelecionado = fileChooser.showOpenDialog(new Stage());

        if (arquivoSelecionado == null) {
            feedback.showWarning("Nenhum arquivo selecionado!");
            return;
        }

        String caminhoArquivo = arquivoSelecionado.getAbsolutePath();

        FeedbackExecutor.executar(feedback, () -> {
            marcacaoPontoService.importarMarcacoesPonto(caminhoArquivo);
            feedback.showSuccess("Marcações de ponto importadas com sucesso!");
        });
    }

}