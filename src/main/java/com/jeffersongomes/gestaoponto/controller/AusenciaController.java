package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.enums.AusenciaTipo;
import com.jeffersongomes.gestaoponto.model.Ausencia;
import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.service.AusenciaService;
import com.jeffersongomes.gestaoponto.service.FuncionarioService;
import com.jeffersongomes.gestaoponto.ui.CssManager;
import com.jeffersongomes.gestaoponto.ui.FXUtils;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;
import com.jeffersongomes.gestaoponto.ui.component.FuncionarioListView;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class AusenciaController {

    @FXML
    private Button btnAdicionar, btnApagar, btnEditar;
    @FXML
    private ListView<Funcionario> lvFuncionarios;
    @FXML
    private TableColumn<Ausencia, LocalDate> tcDataInicio, tcDataFim;
    @FXML
    private TableColumn<Ausencia, String> tcTipo;
    @FXML
    private TableView<Ausencia> tvAusencias;

    private final ObservableList<Ausencia> ausenciasObservableList = FXCollections.observableArrayList();
    private final AusenciaService service;
    private final FuncionarioService funcionarioService;
    private final UIFeedback feedback;
    private FuncionarioListView funcionarioListView;

    public AusenciaController(UIFeedback feedback,
                              AusenciaService service,
                              FuncionarioService funcionarioService) {
        this.feedback = feedback;
        this.service = service;
        this.funcionarioService = funcionarioService;
    }

    @FXML
    private void initialize() {
        adicionarIcones();
        configurarListView();
        configurarTabelaAusencias();
    }

    private void adicionarIcones() {
        btnAdicionar.setGraphic(Icons.iconAdd());
        btnEditar.setGraphic(Icons.iconEdit());
        btnApagar.setGraphic(Icons.iconDelete());
    }

    private void configurarListView() {
        funcionarioListView = new FuncionarioListView(lvFuncionarios);
        funcionarioListView.carregarFuncionarios(funcionarioService.buscarTodos());
        funcionarioListView.setOnFuncionarioSelecionado(f -> {
            tvAusencias.getItems().clear();
            if (f != null) {
                carregarAusencias(f.getId());
            }
        });
    }

    private void carregarAusencias(Long funcionarioId) {
        try {
            List<Ausencia> ausencias = service.buscarPorFuncionario(funcionarioId);
            if (ausencias.isEmpty()) {
                feedback.showInfo("Funcionário não possui ausências cadastradas!");
            } else {
                ausenciasObservableList.setAll(ausencias);
            }
        } catch (RuntimeException e) {
            feedback.showWarning(e.getMessage());
        }
    }

    private void configurarTabelaAusencias() {
        tvAusencias.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tvAusencias.setItems(ausenciasObservableList);

        tcTipo.setCellValueFactory(cellData -> {
            AusenciaTipo tipo = cellData.getValue().getTipo();
            String nome = (tipo != null) ? tipo.getDescricao() : "";
            return new SimpleStringProperty(nome);
        });

        tcDataInicio.setCellValueFactory(new PropertyValueFactory<>("dataInicio"));
        FXUtils.formatarColuna(tcDataInicio, DateTimeUtils::formatarData);

        tcDataFim.setCellValueFactory(new PropertyValueFactory<>("dataFim"));
        FXUtils.formatarColuna(tcDataFim, DateTimeUtils::formatarData);
    }

    @FXML
    private void onBtnAdicionar() {
        tvAusencias.getSelectionModel().clearSelection();
        Funcionario selecionado = funcionarioListView.getSelecionado();
        if (selecionado == null) {
            feedback.showWarning("Selecione um funcionário");
            return;
        }
        Ausencia resultado = abrirModal(null, selecionado.getId());
        if (resultado != null) {
            Ausencia salva = (Ausencia) FeedbackExecutor.executar(feedback, () -> service.salvar(resultado));

            if (salva == null) return;
            ausenciasObservableList.add(salva);
            feedback.showSuccess("Ausência cadastrada com sucesso!");
        }
    }

    @FXML
    private void onBtnEditar() {
        Ausencia selecionada = tvAusencias.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            feedback.showWarning("Selecione uma ausência!");
            return;
        }

        Ausencia resultado = abrirModal(selecionada, selecionada.getFuncionarioId());
        if (resultado != null) {
            Ausencia salva = (Ausencia) FeedbackExecutor.executar(feedback, () -> service.atualizar(resultado));

            if (salva == null) return;

            int index = ausenciasObservableList.indexOf(selecionada);
            if (index >= 0) {
                ausenciasObservableList.set(index, salva);
            }
            feedback.showSuccess("Ausência atualizada com sucesso!");
        }

    }

    @FXML
    private void onBtnApagar() {
        Ausencia selecionada = tvAusencias.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            feedback.showWarning("Selecione uma ausência!");
            return;
        }
        boolean confirmado = feedback.showConfirmation("apagar", "ausência");

        if (!confirmado) {
            return;
        }

        FeedbackExecutor.executar(feedback, () -> {
            service.remover(selecionada.getId());
            ausenciasObservableList.remove(selecionada);
            carregarAusencias(funcionarioListView.getSelecionado().getId());
            feedback.showSuccess("Ausência apagada com sucesso!");
        });

    }

    private Ausencia abrirModal(Ausencia ausencia, Long funcionarioId) {
        if (funcionarioId == null) {
            feedback.showWarning("Selecione um funcionário antes de cadastrar ou editar uma ausência!");
            return null;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jeffersongomes/gestaoponto/view/modal-ausencia.fxml"));
            Parent root = loader.load();

            ModalAusenciaController controller = loader.getController();
            controller.setAusencia(ausencia);
            controller.setFuncionarioId(funcionarioId);
            controller.preencherFormulario(ausencia);
            controller.setFeedback(feedback);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(ausencia == null ? "Nova Ausência" : "Editar Ausência");

            Scene scene = new Scene(root);
            CssManager.aplicarCss(scene);
            stage.setScene(scene);
            stage.setWidth(426);
            stage.setHeight(240);
            stage.setResizable(false);

            stage.showAndWait();

            return controller.getResultado();

        } catch (IOException e) {
            throw new RuntimeException("Erro ao abrir o modal");
        }
    }


}
