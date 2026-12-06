package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.model.AjustePonto;
import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.service.AjustePontoService;
import com.jeffersongomes.gestaoponto.service.FuncionarioService;
import com.jeffersongomes.gestaoponto.service.MarcacaoPontoService;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.component.FuncionarioListView;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.ui.FXUtils;
import com.jeffersongomes.gestaoponto.ui.CssManager;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;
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
import java.time.LocalTime;
import java.util.List;

// TODO: Acrescer o 00 automaticamente aos segundos da hora quando for salvar o ajuste de ponto.
public class AjustePontoController {

    @FXML
    private Button btnAdicionar, btnApagar;
    @FXML
    private ListView<Funcionario> lvFuncionarios;
    @FXML
    private TableColumn<AjustePonto, LocalDate> tcData;
    @FXML
    private TableColumn<AjustePonto, LocalTime> tcHora;
    @FXML
    private TableColumn<AjustePonto, String> tcJustificativa, tcOperacao;
    @FXML
    private TableView<AjustePonto> tvAjustePonto;

    private final ObservableList<AjustePonto> ajustePontoObservableList = FXCollections.observableArrayList();
    private final AjustePontoService service;
    private final FuncionarioService funcionarioService;
    private final MarcacaoPontoService marcacaoPontoService;
    private final UIFeedback feedback;
    private FuncionarioListView funcionarioListView;

    public AjustePontoController(UIFeedback feedback,
                                 AjustePontoService service,
                                 FuncionarioService funcionarioService,
                                 MarcacaoPontoService marcacaoPontoService) {
        this.feedback = feedback;
        this.service = service;
        this.funcionarioService = funcionarioService;
        this.marcacaoPontoService = marcacaoPontoService;
    }

    @FXML
    private void initialize() {
        adicionarIcones();
        configurarListView();
        configurarTabelaAjustesPonto();
    }

    private void adicionarIcones() {
        btnAdicionar.setGraphic(Icons.iconAdd());
        btnApagar.setGraphic(Icons.iconDelete());
    }

    private void configurarListView() {
        funcionarioListView = new FuncionarioListView(lvFuncionarios);
        funcionarioListView.carregarFuncionarios(funcionarioService.buscarTodos());
        funcionarioListView.setOnFuncionarioSelecionado(f -> {
            tvAjustePonto.getItems().clear();
            if (f != null) {
                carregarAjustesPonto(f.getId());
            }
        });
    }

    private void carregarAjustesPonto(Long funcionarioId) {
        try {
            List<AjustePonto> ajustesPonto = service.buscarPorFuncionario(funcionarioId);
            if (ajustesPonto.isEmpty()) {
                feedback.showInfo("Funcionário não possui ajustes de ponto cadastrados!");
            } else {
                ajustePontoObservableList.setAll(ajustesPonto);
            }
        } catch (RuntimeException e) {
            feedback.showWarning(e.getMessage());
        }
    }

    private void configurarTabelaAjustesPonto() {
        tvAjustePonto.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tvAjustePonto.setItems(ajustePontoObservableList);
        tcData.setCellValueFactory(new PropertyValueFactory<>("data"));
        FXUtils.formatarColuna(tcData, DateTimeUtils::formatarData);
        tcOperacao.setCellValueFactory(cellData -> {
            AjustePonto.Operacao operacao = cellData.getValue().getOperacao();
            String nome = (operacao != null) ? operacao.toString() : "";
            return new SimpleStringProperty(nome);
        });
        tcHora.setCellValueFactory(new PropertyValueFactory<>("hora"));
        FXUtils.formatarColuna(tcHora, DateTimeUtils::formatarHoraSemSegundos);
        tcJustificativa.setCellValueFactory(new PropertyValueFactory<>("justificativa"));

    }

    @FXML
    private void onBtnAdicionar() {
        tvAjustePonto.getSelectionModel().clearSelection();
        Funcionario selecionado = funcionarioListView.getSelecionado();
        if (selecionado == null) {
            feedback.showWarning("Selecione um funcionário");
            return;
        }
        AjustePonto salvo = abrirModal(funcionarioListView.getSelecionado());
        if (salvo != null) {
            ajustePontoObservableList.add(salvo);
        }
    }

    @FXML
    private void onBtnApagar() {
        AjustePonto selecionado = tvAjustePonto.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            feedback.showWarning("Selecione um ajuste de ponto!");
            return;
        }
        String mensagem = """          
            Funcionário: %s

            Data: %s
            Operação: %s
            Hora: %s
            Justificativa: %s

            A exclusão deste ajuste não poderá ser desfeita.
            """.formatted(
                funcionarioListView.getSelecionado().getNome(),
                selecionado.getData(),
                selecionado.getOperacao(),
                selecionado.getHora(),
                selecionado.getJustificativa()
        );
        boolean confirmado = feedback.showConfirmation("apagar", "ajuste de ponto", mensagem);

        if (!confirmado) {
            return;
        }

        FeedbackExecutor.executar(feedback, () -> {
            service.remover(selecionado.getId());
            ajustePontoObservableList.remove(selecionado);
            carregarAjustesPonto(funcionarioListView.getSelecionado().getId());
            feedback.showSuccess("Ajuste de ponto apagado com sucesso!");
        });

    }

    private AjustePonto abrirModal(Funcionario funcionario) {
        if (funcionario == null) {
            feedback.showWarning("Selecione um funcionário antes de cadastrar ou editar um ajuste de ponto!");
            return null;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jeffersongomes/gestaoponto/view/modal-ajuste-ponto.fxml"));
            Parent root = loader.load();

            ModalAjustePontoController controller = loader.getController();
            controller.setFuncionario(funcionario);
            controller.setMarcacaoPontoService(marcacaoPontoService);
            controller.setService(service);
            controller.setFeedback(feedback);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Novo Ajuste de Ponto");

            Scene scene = new Scene(root);
            CssManager.aplicarCss(scene);
            stage.setScene(scene);
            stage.setWidth(600);
            stage.setHeight(420);
            stage.setResizable(false);

            stage.showAndWait();

            return controller.getSalvo();

        } catch (IOException e) {
            feedback.showError("Erro ao abrir tela de cadastro de ajuste de ponto");
            throw new RuntimeException("Erro ao abrir o modal");
        }
    }

}
