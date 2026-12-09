package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.model.Funcao;
import com.jeffersongomes.gestaoponto.model.VinculoFuncao;
import com.jeffersongomes.gestaoponto.service.FuncaoService;
import com.jeffersongomes.gestaoponto.service.VinculoFuncaoService;
import com.jeffersongomes.gestaoponto.ui.FXUtils;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

public class VinculoFuncaoController {

    @FXML
    private Button btnAdicionar, btnEditar, btnApagar;
    @FXML
    private ComboBox<Funcao> cbFuncoes;
    @FXML
    private DatePicker dpDataInicio, dpDataFim;
    @FXML
    private Label lblNumero;
    @FXML
    private Parent view;

    private final VinculoFuncaoService service;
    private final FuncaoService funcaoService;
    private final UIFeedback feedback;
    private final ObservableList<Funcao> funcoesObservable = FXCollections.observableArrayList();
    private final Long vinculoCargoId;
    private FuncaoController funcaoController;
    private Runnable onRemover;
    private final Long vinculoFuncaoId;

    @FXML
    private void initialize() {
        configurarComponentes();
    }

    private void configurarComponentes() {
        configurarIcones();
        configurarComboBoxes();
    }

    private void configurarIcones() {
        btnAdicionar.setGraphic(Icons.iconAdd());
        btnEditar.setGraphic(Icons.iconEdit());
        btnApagar.setGraphic(Icons.iconDelete());
    }

    private void configurarComboBoxes() {
        funcaoController = new FuncaoController(cbFuncoes, funcaoService, feedback);
        funcaoController.setUp();
        btnAdicionar.setOnAction(e -> funcaoController.adicionarFuncao());
        btnEditar.setOnAction(e -> funcaoController.editarFuncao());
        btnApagar.setOnAction(e -> funcaoController.apagarFuncao());
        cbFuncoes.setItems(funcoesObservable);
        funcoesObservable.setAll(funcaoService.buscarTodos());
        FXUtils.configurarExibicaoNomeComboBox(cbFuncoes, Funcao::getNome);
    }

    @FXML
    private void onBtnRemover() {
        if (onRemover != null) {
            onRemover.run();
        }
        boolean confirmado = feedback.showConfirmation("apagar", "vínculo");
        if (!confirmado) return;
        FeedbackExecutor.executar(feedback, () -> {
            service.remover(vinculoFuncaoId);
            feedback.showSuccess("Vínculo apagado com sucesso!");
        });
    }

    public VinculoFuncaoController(VinculoFuncaoService service, FuncaoService funcaoService, UIFeedback feedback, Long vinculoCargoId, Long vinculoFuncaoId) {
        this.service = service;
        this.funcaoService = funcaoService;
        this.feedback = feedback;
        this.vinculoCargoId = vinculoCargoId;
        this.vinculoFuncaoId = vinculoFuncaoId;
    }

    public void setNumero(int numero) {
        lblNumero.setText("Função #" + numero);
    }

    public void setOnRemover(Runnable callback) {
        this.onRemover = callback;
    }

    public void setView(Parent view) {
        this.view = view;
    }

    public Long getVinculoFuncaoId() {
        return vinculoFuncaoId;
    }

    public Long getVinculoCargoId() {
        return vinculoCargoId;
    }

    public Parent getView() {
        return view;
    }

    public void preencher(VinculoFuncao funcao) {
        cbFuncoes.setValue(funcao.getFuncaoId() != null ? funcaoService.buscarPorId(funcao.getFuncaoId()) : null);
        dpDataInicio.setValue(funcao.getDataInicio());
        dpDataFim.setValue(funcao.getDataFim());
    }

    public VinculoFuncao obterVinculoFuncao(Long id, Long vinculoCargoId) {
        return new VinculoFuncao(
                id,
                vinculoCargoId,
                cbFuncoes.getValue() != null ? cbFuncoes.getValue().getId() : null,
                dpDataInicio.getValue(),
                dpDataFim.getValue()
        );
    }

}
