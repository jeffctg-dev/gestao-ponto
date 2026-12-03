package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.enums.DataEspecialTipo;
import com.jeffersongomes.gestaoponto.model.DataEspecial;

import com.jeffersongomes.gestaoponto.service.DataEspecialService;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.ui.validation.DataEspecialFormValidator;
import com.jeffersongomes.gestaoponto.ui.validation.FormValidator;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;
import com.jeffersongomes.gestaoponto.ui.helper.FormHelper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;

import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.time.LocalDate;

public class DataEspecialController {

    @FXML
    private Button btnAdicionar, btnApagar, btnCancelar, btnEditar, btnSalvar;
    @FXML
    private CheckBox cbRepetirAnualmente;
    @FXML
    private ComboBox<DataEspecialTipo> cbTipo;
    @FXML
    private DatePicker dpData;
    @FXML
    private HBox hbToolbar;
    @FXML
    private TableColumn<DataEspecial, LocalDate> tcData;
    @FXML
    private TableColumn<DataEspecial, String> tcDescricao, tcRepetirAnualmente;
    @FXML
    private TableColumn<DataEspecial, String> tcTipo;
    @FXML
    private TableView<DataEspecial> tvDatasEspeciais;
    @FXML
    private TextField tfDescricao;
    @FXML
    private TitledPane tpFormulario;

    private final ObservableList<DataEspecial> diasEspeciaisObservableList = FXCollections.observableArrayList();
    private final ObservableList<DataEspecialTipo> tipoDiasEspeciaisObservableList = FXCollections.observableArrayList();
    private final UIFeedback feedback;
    private DataEspecialService service;

    public DataEspecialController(UIFeedback feedback, DataEspecialService service) {
        this.feedback = feedback;
        this.service = service;
    }

    @FXML
    private void initialize() {
        adicionarIcones();
        configurarTabelaDiasEspeciais();
        configurarComboBoxTipo();
        desabilitarFormulario();
        configurarListenerDiasEspeciais();
    }

    private void adicionarIcones() {
        btnAdicionar.setGraphic(Icons.iconAdd());
        btnEditar.setGraphic(Icons.iconEdit());
        btnApagar.setGraphic(Icons.iconDelete());
        btnSalvar.setGraphic(Icons.iconSave());
        btnCancelar.setGraphic(Icons.iconCancel());
    }

    private void configurarTabelaDiasEspeciais() {
        tvDatasEspeciais.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tvDatasEspeciais.setItems(diasEspeciaisObservableList);
        carregarDiasEspeciais();

        tcData.setCellValueFactory(new PropertyValueFactory<>("data"));
        FormHelper.formatarColuna(tcData, DateTimeUtils::formatarData);

        tcDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));

        tcTipo.setCellValueFactory(cellData -> {
            DataEspecialTipo tipo = cellData.getValue().getTipo();
            String nome = (tipo != null) ? tipo.getDescricao() : "";
            return new SimpleStringProperty(nome);
        });

        tcRepetirAnualmente.setCellValueFactory(cellData -> {
            boolean fixo = cellData.getValue().isRepetirAnualmente();
            return new ReadOnlyStringWrapper(fixo ? "Sim" : "Não");
        });
    }

    private void carregarDiasEspeciais() {
        try {
            diasEspeciaisObservableList.setAll(service.buscarTodos());
        } catch (RuntimeException e) {
            feedback.showError(e.getMessage());
        }
    }

    private void configurarComboBoxTipo() {
        tipoDiasEspeciaisObservableList.setAll(DataEspecialTipo.values());
        cbTipo.setItems(tipoDiasEspeciaisObservableList);
        FormHelper.configurarExibicaoNomeComboBox(cbTipo, DataEspecialTipo::getDescricao);
    }

    private void configurarListenerDiasEspeciais() {
        tvDatasEspeciais.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        preencherFormulario(newSelection);
                        desabilitarFormulario();
                    }
                }
        );
    }

    private void preencherFormulario(DataEspecial d) {
        dpData.setValue(d.getData());
        tfDescricao.setText(d.getDescricao());
        cbTipo.setValue(d.getTipo());
        cbRepetirAnualmente.setSelected(d.isRepetirAnualmente());
    }

    private void limparFormulario() {
        FormHelper.limparCampos(dpData, tfDescricao, cbTipo, cbRepetirAnualmente);
    }

    @FXML
    private void onBtnAdicionar() {
        tvDatasEspeciais.getSelectionModel().clearSelection();
        limparFormulario();
        habilitarFormulario();
    }

    @FXML
    private void onBtnEditar() {
        DataEspecial d = tvDatasEspeciais.getSelectionModel().getSelectedItem();
        if (d != null) {
            habilitarFormulario();
        } else {
            feedback.showWarning("Selecione um dia especial!");
        }
    }

    @FXML
    private void onBtnApagar() {
        DataEspecial d = tvDatasEspeciais.getSelectionModel().getSelectedItem();
        if (d == null) {
            feedback.showWarning("Selecione um dia especial!");
            return;
        }

        boolean confirmado = feedback.showConfirmation("apagar", "dia especial");

        if (!confirmado) {
            return;
        }

        FeedbackExecutor.executar(feedback, () -> {
            service.remover(d.getId());
            diasEspeciaisObservableList.remove(d);
        });

        limparFormulario();
        limparSelecao();
        feedback.showSuccess("Dia especial apagado com sucesso!");

    }

    @FXML
    private void onBtnSalvar() {
        DataEspecial selecionado = tvDatasEspeciais.getSelectionModel().getSelectedItem();
        Long id = selecionado == null ? null : selecionado.getId();
        boolean isNovo = id == null;

        if (!validarFormulario()) return;

        DataEspecial dataEspecial = montarDiaEspecial(id);

        DataEspecial salvo    = FeedbackExecutor.executar(feedback, () ->
                isNovo ? service.salvar(dataEspecial) : service.atualizar(dataEspecial)
        );

        if (salvo == null) return;

        if (isNovo) {
            diasEspeciaisObservableList.add(salvo);
        } else {
            int index = diasEspeciaisObservableList.indexOf(selecionado);
            if (index >= 0) diasEspeciaisObservableList.set(index, salvo);
            else
                carregarDiasEspeciais();
        }

        feedback.showSuccess("Dia especial " + (isNovo ? "cadastrado" : "atualizado") + " com sucesso!");
        limparSelecao();
        limparFormulario();
        desabilitarFormulario();
    }

    private boolean validarFormulario() {
        FormValidator validator = new DataEspecialFormValidator(
                dpData.getValue() != null ? dpData.getValue().toString() : null,
                tfDescricao.getText(),
                cbTipo.getValue(),
                cbRepetirAnualmente.isSelected()
        );

        if (!validator.isValid()) {
            feedback.showInfo(validator.getErrorMessage());
            return false;
        }

        return true;
    }

    private DataEspecial montarDiaEspecial(Long id) {
        return new DataEspecial(
                id,
                dpData.getValue(),
                tfDescricao.getText(),
                cbTipo.getValue(),
                cbRepetirAnualmente.isSelected()
        );
    }

    private void limparSelecao() {
        tvDatasEspeciais.getSelectionModel().clearSelection();
    }

    @FXML
    private void onBtnCancelar() {
        boolean confirmado = feedback.showConfirmation("descartar", "alterações");
        if (!confirmado) {
            return;
        }

        limparFormulario();
        desabilitarFormulario();
    }

    private void habilitarFormulario() {
        tpFormulario.setDisable(false);
        hbToolbar.setDisable(true);
        tvDatasEspeciais.setDisable(true);
    }

    private void desabilitarFormulario() {
        tpFormulario.setDisable(true);
        hbToolbar.setDisable(false);
        tvDatasEspeciais.setDisable(false);
    }

}
