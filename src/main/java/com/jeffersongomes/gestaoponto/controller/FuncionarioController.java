package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.enums.RegimeTrabalho;
import com.jeffersongomes.gestaoponto.model.*;
import com.jeffersongomes.gestaoponto.service.*;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.ui.component.FuncionarioListView;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.validation.FormValidator;
import com.jeffersongomes.gestaoponto.ui.validation.FuncionarioFormValidator;
import com.jeffersongomes.gestaoponto.util.IdPontoGenerator;
import com.jeffersongomes.gestaoponto.ui.helper.FormHelper;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

public class FuncionarioController {

    @FXML
    private Button btnAdicionar, btnApagar, btnCancelar, btnEditar, btnSalvar,
            btnAdicionarCargo, btnEditarCargo, btnApagarCargo,
            btnAdicionarFuncao, btnEditarFuncao, btnApagarFuncao;
    @FXML
    private CheckBox cbAtivo;
    @FXML
    private ComboBox<Cargo> cbCargos;
    @FXML
    private ComboBox<Funcao> cbFuncoes;
    @FXML
    private ComboBox<RegimeTrabalho> cbRegimes;
    @FXML
    private DatePicker dpDataAdmissao, dpDataNascimento;
    @FXML
    private HBox hbToolbar;
    @FXML
    private ListView<Funcionario> lvFuncionarios;
    @FXML
    private TextField tfCpf, tfIdPonto, tfMatricula, tfNomeFuncionario;
    @FXML
    private TitledPane tpFormulario;

    private final ObservableList<Funcao> funcoesObservable = FXCollections.observableArrayList();
    private final CargoService cargoService;
    private final FuncaoService funcaoService;
    private final FuncionarioService service;
    private final UIFeedback feedback;
    private FuncionarioListView funcionarioListView;
    private CargoController cargoController;
    private FuncaoController funcaoController;

    public FuncionarioController(UIFeedback feedback,
                                 FuncionarioService service,
                                 CargoService cargoService,
                                 FuncaoService funcaoService) {
        this.feedback = feedback;
        this.service = service;
        this.cargoService = cargoService;
        this.funcaoService = funcaoService;
    }

    @FXML
    private void initialize() {
        configurarComponentes();
        desabilitarFormulario();
    }

    private void configurarComponentes() {
        configurarIcones();
        configurarCampos();
        configurarComboBoxes();
        configurarListView();
        configurarCpfListener();
    }

    private void configurarIcones() {
        btnAdicionar.setGraphic(Icons.iconAdd());
        btnEditar.setGraphic(Icons.iconEdit());
        btnApagar.setGraphic(Icons.iconDelete());
        btnSalvar.setGraphic(Icons.iconSave());
        btnCancelar.setGraphic(Icons.iconCancel());
        btnAdicionarCargo.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.PLUS));
        btnEditarCargo.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.PENCIL));
        btnApagarCargo.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.TRASH));
        btnAdicionarFuncao.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.PLUS));
        btnEditarFuncao.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.PENCIL));
        btnApagarFuncao.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.TRASH));
    }

    private void configurarCampos() {
        FormHelper.numerosComLimite(tfCpf, 11);
        FormHelper.apenasLetrasMaiusculas(tfNomeFuncionario);
        FormHelper.apenasNumeros(tfMatricula);
    }

    private void configurarComboBoxes() {
        cbRegimes.getItems().setAll(RegimeTrabalho.values());
        FormHelper.configurarExibicaoNomeComboBox(cbRegimes, RegimeTrabalho::getDescricao);

        cargoController = new CargoController(cbCargos, cargoService, feedback);
        cargoController.setUp();
        btnAdicionarCargo.setOnAction(e -> cargoController.adicionarCargo());
        btnEditarCargo.setOnAction(e -> cargoController.editarCargo());
        btnApagarCargo.setOnAction(e -> cargoController.apagarCargo());

        funcaoController = new FuncaoController(cbFuncoes, funcaoService, feedback);
        funcaoController.setUp();
        btnAdicionarFuncao.setOnAction(e -> funcaoController.adicionarFuncao());
        btnEditarFuncao.setOnAction(e -> funcaoController.editarFuncao());
        btnApagarFuncao.setOnAction(e -> funcaoController.apagarFuncao());

        cbFuncoes.setItems(funcoesObservable);
        funcoesObservable.setAll(funcaoService.buscarTodos());
        FormHelper.configurarExibicaoNomeComboBox(cbFuncoes, Funcao::getNome);
    }

    private void configurarListView() {
        funcionarioListView = new FuncionarioListView(lvFuncionarios);
        funcionarioListView.carregarFuncionarios(service.buscarTodos());
        funcionarioListView.setOnFuncionarioSelecionado(f -> {
            if (f != null) {
                preencherFormulario(f);
            }
        });
    }

    private void configurarCpfListener() {
        tfCpf.textProperty().addListener(
                (obs, oldValue, newValue) -> {
                    String id = IdPontoGenerator.gerarIdPontoOptional(newValue);
                    tfIdPonto.setText(id != null ? id : "");
                }
        );
    }

    @FXML
    private void onBtnAdicionar() {
        funcionarioListView.limparSelecao();
        limparFormulario();
        habilitarFormulario();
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
    private void onBtnApagar() {
        Funcionario selecionado = funcionarioListView.getSelecionado();
        if (selecionado == null) {
            feedback.showWarning("Selecione um funcionário!");
            return;
        }

        boolean confirmado = feedback.showConfirmation("apagar", "funcionário");

        if (!confirmado) {
            return;
        }

        FeedbackExecutor.executar(feedback, () -> {
            service.remover(selecionado.getId());
            funcionarioListView.removerFuncionario(selecionado);
            funcionarioListView.limparSelecao();
            limparFormulario();
            feedback.showSuccess("Funcionário apagado com sucesso!");
        });
    }

    @FXML
    private void onBtnSalvar() {
        Funcionario selecionado = funcionarioListView.getSelecionado();
        Long id = selecionado == null ? null : selecionado.getId();
        boolean isNovo = id == null;

        if (!validarFormulario()) return;

        Funcionario funcionario = montarFuncionario(id);

        Funcionario salvo = FeedbackExecutor.executar(feedback, () ->
                isNovo ? service.salvar(funcionario) : service.atualizar(funcionario)
        );

        if (salvo == null) return;

        if (isNovo) {
            funcionarioListView.adicionarFuncionario(salvo);
        } else {
            funcionarioListView.atualizarFuncionario(selecionado, salvo);
        }

        feedback.showSuccess("Funcionário " + (isNovo ? "cadastrado" : "atualizado") + " com sucesso!");
        limparFormulario();
        funcionarioListView.limparSelecao();
        desabilitarFormulario();
    }

    private boolean validarFormulario() {
        FormValidator validator = new FuncionarioFormValidator(
                tfCpf.getText(),
                tfNomeFuncionario.getText(),
                dpDataNascimento.getValue() != null ? dpDataNascimento.getValue().toString() : null,
                tfMatricula.getText(),
                dpDataAdmissao.getValue() != null ? dpDataAdmissao.getValue().toString() : null,
                cbRegimes.getValue() != null ? cbRegimes.getValue() : null,
                cbCargos.getValue() != null ? cbCargos.getValue().getId() : null
        );

        if (!validator.isValid()) {
            feedback.showInfo(validator.getErrorMessage());
            return false;
        }

        return true;
    }

    private Funcionario montarFuncionario(Long id) {
        return new Funcionario(
                id,
                tfCpf.getText(),
                tfNomeFuncionario.getText(),
                dpDataNascimento.getValue(),
                tfMatricula.getText(),
                dpDataAdmissao.getValue(),
                cbRegimes.getValue() != null ? cbRegimes.getValue() : null,
                cbCargos.getValue() != null ? cbCargos.getValue().getId() : null,
                cbFuncoes.getValue() != null ? cbFuncoes.getValue().getId() : null,
                tfIdPonto.getText(),
                cbAtivo.isSelected()
        );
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
        lvFuncionarios.setDisable(true);
    }

    private void desabilitarFormulario() {
        tpFormulario.setDisable(true);
        hbToolbar.setDisable(false);
        lvFuncionarios.setDisable(false);
    }

    private void preencherFormulario(Funcionario f) {
        cbAtivo.setSelected(f.isAtivo());
        tfCpf.setText(f.getCpf());
        tfIdPonto.setText(f.getIdPonto());
        tfNomeFuncionario.setText(f.getNome());
        dpDataNascimento.setValue(f.getDataNascimento());
        tfMatricula.setText(f.getMatricula());
        dpDataAdmissao.setValue(f.getDataAdmissao());
        cbRegimes.setValue(f.getRegimeTrabalho());
        cbCargos.setValue(cargoService.buscarPorId(f.getCargoId()));
        cbFuncoes.setValue(f.getFuncaoId() != null ? funcaoService.buscarPorId(f.getFuncaoId()) : null);
    }

    private void limparFormulario() {
        FormHelper.limparCampos(
                tfCpf,
                tfIdPonto,
                tfNomeFuncionario,
                dpDataNascimento,
                tfMatricula,
                dpDataAdmissao,
                cbRegimes,
                cbCargos,
                cbFuncoes
        );
    }

}