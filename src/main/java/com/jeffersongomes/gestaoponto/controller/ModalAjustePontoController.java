package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.model.AjustePonto;
import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.model.MarcacaoPonto;
import com.jeffersongomes.gestaoponto.service.AjustePontoService;
import com.jeffersongomes.gestaoponto.service.MarcacaoPontoService;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.ui.FXUtils;
import com.jeffersongomes.gestaoponto.ui.validation.AjustePontoFormValidator;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ModalAjustePontoController {

    @FXML
    private Button btnCancelar, btnSalvar;
    @FXML
    private ComboBox<MarcacaoPonto> cbMarcacoes;
    @FXML
    private ComboBox<String> cbJustificativa;
    @FXML
    private ComboBox<AjustePonto.Operacao> cbOperacao;
    @FXML
    private DatePicker dpData;
    @FXML
    private Label lblDescricao, lblFuncionario, lblHora, lblMarcacao;
    @FXML
    private TextField tfDescricao, tfHora;

    private final ObservableList<MarcacaoPonto> marcacoesObservableList = FXCollections.observableArrayList();
    private AjustePontoService service;
    private UIFeedback feedback;
    private AjustePonto salvo;
    private Funcionario funcionario;
    private MarcacaoPontoService marcacaoPontoService;

    @FXML
    private void initialize() {
        adicionarIcones();
        FXUtils.configurarCampoHora(tfHora);
        lblFuncionario.setText("Funcionário: ");
        cbMarcacoes.setItems(marcacoesObservableList);
        FXUtils.configurarExibicaoNomeComboBox(cbMarcacoes, marcacao -> DateTimeUtils.formatarHoraSemSegundos(marcacao.getHora()));
        cbOperacao.setItems(FXCollections.observableArrayList(AjustePonto.Operacao.values()));
        configurarOperacaoListener();
        configurarDataListener();
        configurarJustificativaListener();
    }

    private void adicionarIcones() {
        btnSalvar.setGraphic(Icons.iconSave());
        btnCancelar.setGraphic(Icons.iconCancel());
    }

    private void configurarOperacaoListener() {
        cbOperacao.valueProperty().addListener(
                (observable, oldValue, newValue) -> atualizarCampos(newValue)
        );
    }

    private void atualizarCampos(AjustePonto.Operacao operacao) {

        boolean inclusao = operacao == AjustePonto.Operacao.INCLUSAO;

        lblHora.setVisible(inclusao);
        lblHora.setManaged(inclusao);

        tfHora.setVisible(inclusao);
        tfHora.setManaged(inclusao);

        lblMarcacao.setVisible(!inclusao);
        lblMarcacao.setManaged(!inclusao);

        cbMarcacoes.setVisible(!inclusao);
        cbMarcacoes.setManaged(!inclusao);

        atualizarJustificativas(inclusao);

    }

    private void atualizarJustificativas(boolean inclusao) {

        cbJustificativa.getItems().clear();

        if (inclusao) {
            cbJustificativa.getItems().addAll(
                    "Esquecimento",
                    "Atividade externa",
                    "Problema técnico",
                    "Outras"
            );
        } else {
            cbJustificativa.getItems().addAll(
                    "Duplicidade",
                    "Acidental",
                    "Indevido",
                    "Teste",
                    "Outras"
            );
        }

        cbJustificativa.getSelectionModel().clearSelection();
    }

    private void configurarDataListener() {
        dpData.valueProperty().addListener((obs, oldVal, newVal) ->
        {
            List<MarcacaoPonto> marcacoes = marcacaoPontoService.buscarMarcacoesPorData(funcionario.getIdPonto(), newVal);
            marcacoesObservableList.addAll(marcacoes);
        });
    }

    private void configurarJustificativaListener() {
        cbJustificativa.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    boolean outras = "Outras".equals(newValue);

                    exibirDescricao(outras);
                }
        );
    }

    private void exibirDescricao(boolean outras) {
        lblDescricao.setVisible(outras);
        lblDescricao.setManaged(outras);

        tfDescricao.setVisible(outras);
        tfDescricao.setManaged(outras);
    }

    @FXML
    private void onBtnSalvar() {
        if (!validarFormulario()) return;

        AjustePonto ajuste = montarAjustePonto();

        this.salvo = FeedbackExecutor.executar(feedback, () -> service.salvar(ajuste));

        if (this.salvo == null) return;

        feedback.showSuccess("Ajuste de ponto cadastrado com sucesso!");

        fecharModal();
    }

    private AjustePonto montarAjustePonto() {
        return new AjustePonto(
                null,
                dpData.getValue(),
                cbMarcacoes.getValue() == null ? toLocalTimeOrNull(tfHora) : cbMarcacoes.getValue().getDataHora().toLocalTime(),
                cbOperacao.getSelectionModel().getSelectedItem(),
                tfDescricao.getText().isBlank() || tfDescricao.getText().isEmpty() ? cbJustificativa.getValue() : tfDescricao.getText(),
                funcionario.getId(),
                cbMarcacoes.getValue() != null ? cbMarcacoes.getValue().getId() : null
        );
    }

    // TODO transformar em método utilitário
    private LocalTime toLocalTimeOrNull(TextField campo) {
        String texto = campo.getText();

        if (texto == null || texto.isBlank()) {
            return null;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H:m:s");
            return LocalTime.parse(texto, formatter);
        } catch (DateTimeParseException e) {
            feedback.showWarning("Formato de hora inválido: " + texto);
            return null;
        }
    }

    private boolean validarFormulario() {
        AjustePontoFormValidator validator = new AjustePontoFormValidator(
                cbOperacao.getValue(),
                dpData.getValue() != null ? dpData.getValue().toString() : null,
                toLocalTimeOrNull(tfHora),
                cbMarcacoes.getValue() != null ? cbMarcacoes.getValue().getDataHora().toLocalTime() : null,
                cbJustificativa.getValue(),
                tfDescricao.getText()
        );

        if (!validator.isValid()) {
            feedback.showWarning(validator.getErrorMessage());
            return false;
        }
        return true;
    }


    @FXML
    private void onBtnCancelar() {
        boolean confirmado = feedback.showConfirmation("descartar", "alterações");
        if (confirmado) {
            salvo = null;
            fecharModal();
        }
    }

    private void fecharModal() {
        Stage stage = (Stage) cbOperacao.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }

    public AjustePonto getSalvo() {
        return salvo;
    }

    public void setService(AjustePontoService service) {
        this.service = service;
    }

    public void setFeedback(UIFeedback feedback) {
        if (feedback == null) return;
        this.feedback = feedback;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
        lblFuncionario.setText("Funcionário: " + funcionario.getNome());
    }

    public void setMarcacaoPontoService(MarcacaoPontoService marcacaoPontoService) {
        this.marcacaoPontoService = marcacaoPontoService;
    }


}

