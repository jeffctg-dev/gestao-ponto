package com.jeffersongomes.gestaoponto.features.jornada;

import com.jeffersongomes.gestaoponto.features.funcionario.Funcionario;
import com.jeffersongomes.gestaoponto.features.funcionario.FuncionarioService;
import com.jeffersongomes.gestaoponto.shared.ui.Icons;
import com.jeffersongomes.gestaoponto.shared.ui.component.FuncionarioListView;
import com.jeffersongomes.gestaoponto.shared.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.shared.ui.feedback.UIFeedback;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JornadaTrabalhoController {

    @FXML
    private Button btnEditar, btnAdicionarJornada, btnSalvarJornadas, btnCancelarEdicao;
    @FXML
    private HBox hbToolbar;
    @FXML
    private ListView<Funcionario> lvFuncionarios;
    @FXML
    private TitledPane tpFormulario;
    @FXML
    private VBox vbJornadas;

    private final FuncionarioService funcionarioService;
    private final JornadaTrabalhoService service;
    private final ObservableList<JornadaItemController> jornadaItemControllersObservableList = FXCollections.observableArrayList();
    private final UIFeedback feedback;
    private FuncionarioListView funcionarioListView;

    public JornadaTrabalhoController(UIFeedback feedback, JornadaTrabalhoService service, FuncionarioService funcionarioService) {
        this.feedback = feedback;
        this.service = service;
        this.funcionarioService = funcionarioService;
    }

    @FXML
    private void initialize() {
        adicionarIcones();
        configurarListView();
        desabilitarFormulario();
    }

    private void adicionarIcones() {
        btnEditar.setGraphic(Icons.iconEdit());
        btnSalvarJornadas.setGraphic(Icons.iconSave());
        btnAdicionarJornada.setGraphic(Icons.iconAdd());
        btnSalvarJornadas.setGraphic(Icons.iconSave());
        btnCancelarEdicao.setGraphic(Icons.iconCancel());
    }

    private void configurarListView() {
        funcionarioListView = new FuncionarioListView(lvFuncionarios);
        funcionarioListView.carregarFuncionarios(funcionarioService.buscarTodos());
        funcionarioListView.setOnFuncionarioSelecionado(f -> {
            if (f != null) {
                carregarJornadas(f.getId());
            }
        });
    }

    private void carregarJornadas(Long funcionarioId) {
        limparJornadas();

        try {
            List<JornadaTrabalho> jornadas = service.buscarPorFuncionario(funcionarioId);

            for (JornadaTrabalho jornada : jornadas) {
                JornadaItemController controller = adicionarJornada(jornada);
                controller.preencherJornada(jornada);
            }
        } catch (RuntimeException e) {
            feedback.showWarning(e.getMessage());
        }
    }

    @FXML
    private void onBtnAdicionarJornada() {
        Funcionario funcionario = funcionarioListView.getSelecionado();
        JornadaTrabalho jornada = new JornadaTrabalho(null, funcionario.getId(), null, null, null, null, new ArrayList<>());
        adicionarJornada(jornada);
    }

    private JornadaItemController adicionarJornada(JornadaTrabalho jornada) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/jeffersongomes/gestaoponto/view/jornada/jornada-item.fxml")
            );
            loader.setControllerFactory(clazz -> {
                if (clazz == JornadaItemController.class) {
                    return new JornadaItemController(feedback, jornada);
                }
                throw new IllegalArgumentException(
                        "Controller não suportado: " + clazz
                );
            });

            VBox vbJornada = loader.load();

            JornadaItemController controller = loader.getController();

            controller.setNumero(jornadaItemControllersObservableList.size() + 1);

            controller.setOnRemover(() -> removerJornada(controller));

            jornadaItemControllersObservableList.add(controller);
            vbJornadas.getChildren().add(vbJornada);

            return controller;

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void removerJornada(JornadaItemController controller) {
        int index = jornadaItemControllersObservableList.indexOf(controller);
        if (index >= 0) {
            jornadaItemControllersObservableList.remove(index);
            vbJornadas.getChildren().remove(index);
            atualizarNumeracao();
        }
    }

    private void atualizarNumeracao() {
        for (int i = 0; i < jornadaItemControllersObservableList.size(); i++) {
            jornadaItemControllersObservableList.get(i).setNumero(i + 1);
        }
    }

    @FXML
    private void onBtnEditar() {
        Funcionario selecionado = funcionarioListView.getSelecionado();
        if (selecionado != null) {
            habilitarFormulario();
        } else {
            feedback.showWarning("Selecione um funcionário!");
        }
    }

    @FXML
    private void onBtnSalvarJornadas() {
        Funcionario funcionario = funcionarioListView.getSelecionado();

        if (funcionario == null) {
            feedback.showWarning("Selecione um funcionário!");
            return;
        }

        if (jornadaItemControllersObservableList.isEmpty()) {
            feedback.showWarning("Não há jornadas para salvar!");
            return;
        }

        FeedbackExecutor.executar(feedback, () -> {
            List<JornadaTrabalho> jornadas = new ArrayList<>();

            for (JornadaItemController controller : jornadaItemControllersObservableList) {
                jornadas.add(controller.getJornada());
            }

            service.salvarTodos(jornadas);

            desabilitarFormulario();
            feedback.showSuccess("Jornadas de trabalho salvas com sucesso!");
        });
    }

    @FXML
    private void onBtnCancelarEdicao() {
        boolean confirmado = feedback.showConfirmation("descartar", "alterações");

        if (!confirmado) {
            return;
        }
        funcionarioListView.limparSelecao();
        desabilitarFormulario();
    }

    private void limparJornadas() {
        jornadaItemControllersObservableList.clear();
        vbJornadas.getChildren().clear();
    }

    private void habilitarFormulario() {
        tpFormulario.setDisable(false);
        hbToolbar.setDisable(true);
        lvFuncionarios.setDisable(true);
    }

    private void desabilitarFormulario() {
        tpFormulario.setDisable(true);
        hbToolbar.setDisable(false);
        lvFuncionarios.setDisable(false);
    }

}