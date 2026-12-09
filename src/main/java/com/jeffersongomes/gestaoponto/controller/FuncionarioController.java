package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.model.VinculoCargo;
import com.jeffersongomes.gestaoponto.model.VinculoFuncao;
import com.jeffersongomes.gestaoponto.service.*;
import com.jeffersongomes.gestaoponto.ui.FXUtils;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.component.FuncionarioListView;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.ui.validation.FormValidator;
import com.jeffersongomes.gestaoponto.ui.validation.FuncionarioFormValidator;
import com.jeffersongomes.gestaoponto.util.IdPontoGenerator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioController {

    @FXML
    private Button btnAdicionar, btnApagar, btnCancelar, btnEditar, btnSalvar,
            btnAdicionarVinculo, btnSalvarVinculos;
    @FXML
    private DatePicker dpDataNascimento;
    @FXML
    private HBox hbToolbar;
    @FXML
    private ListView<Funcionario> lvFuncionarios;
    @FXML
    private TextField tfCpf, tfIdPonto, tfNome, tfNomeSocial;
    @FXML
    private TitledPane tpDadosPessoais, tpVinculos;
    @FXML
    private VBox vbVinculosCargos;

    private final List<VinculoCargoController> vinculoCargoControllers = new ArrayList<>();
    private final CargoService cargoService;
    private final FuncaoService funcaoService;
    private final VinculoCargoService vinculoCargoService;
    private final VinculoFuncaoService vinculoFuncaoService;
    private final FuncionarioService service;
    private final UIFeedback feedback;
    private FuncionarioListView funcionarioListView;

    public FuncionarioController(UIFeedback feedback,
                                 FuncionarioService service,
                                 CargoService cargoService,
                                 FuncaoService funcaoService,
                                 VinculoCargoService vinculoCargoService,
                                 VinculoFuncaoService vinculoFuncaoService) {
        this.feedback = feedback;
        this.service = service;
        this.cargoService = cargoService;
        this.funcaoService = funcaoService;
        this.vinculoCargoService = vinculoCargoService;
        this.vinculoFuncaoService = vinculoFuncaoService;
    }

    @FXML
    private void initialize() {
        configurarComponentes();
        desabilitarFormulario();
    }

    private void habilitarFormulario() {
        tpDadosPessoais.setDisable(false);
        tpVinculos.setDisable(false);
        hbToolbar.setDisable(true);
        funcionarioListView.desabilitar();
    }

    private void desabilitarFormulario() {
        tpDadosPessoais.setDisable(true);
        tpVinculos.setDisable(true);
        hbToolbar.setDisable(false);
        funcionarioListView.habilitar();
    }


    private void configurarComponentes() {
        configurarIcones();
        configurarCampos();
        configurarListView();
        configurarCpfListener();
    }

    private void configurarIcones() {
        btnAdicionar.setGraphic(Icons.iconAdd());
        btnEditar.setGraphic(Icons.iconEdit());
        btnApagar.setGraphic(Icons.iconDelete());
        btnSalvar.setGraphic(Icons.iconSave());
        btnCancelar.setGraphic(Icons.iconCancel());
        btnAdicionarVinculo.setGraphic(Icons.iconAdd());
        btnSalvarVinculos.setGraphic(Icons.iconSave());
    }

    private void configurarCampos() {
        FXUtils.numerosComLimite(tfCpf, 11);
        FXUtils.apenasLetrasMaiusculas(tfNome);
        FXUtils.apenasLetrasMaiusculas(tfNomeSocial);
    }

    private void configurarListView() {
        funcionarioListView = new FuncionarioListView(lvFuncionarios);
        funcionarioListView.carregarFuncionarios(service.buscarTodos());

        funcionarioListView.setOnFuncionarioSelecionado(f -> {
            if (f != null) {
                preencherFormulario(f);
                carregarVinculosCargos(f);
            } else {
                limparFormulario();
                limparVinculosCargos();
            }
        });
    }

    private void preencherFormulario(Funcionario f) {
        tfCpf.setText(f.getCpf());
        tfIdPonto.setText(f.getIdPonto());
        tfNome.setText(f.getNome());
        tfNomeSocial.setText(f.getNomeSocial());
        dpDataNascimento.setValue(f.getDataNascimento());
    }

    private void carregarVinculosCargos(Funcionario funcionario) {

        limparVinculosCargos();

        List<VinculoCargo> vinculoCargos = vinculoCargoService.buscarPorFuncionario(funcionario.getId());
        for (VinculoCargo vinculoCargo : vinculoCargos) {
            VinculoCargoController controller = adicionarVinculoCargoController(funcionario.getId(), vinculoCargo.getId());
            if (controller != null) {
                controller.preencher(vinculoCargo);
            }
        }
    }

    private void limparVinculosCargos() {
        for (VinculoCargoController controller : vinculoCargoControllers) {
            vbVinculosCargos.getChildren().remove(controller.getView());
        }

        vinculoCargoControllers.clear();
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
        habilitarFormulario();
        funcionarioListView.limparSelecao();
        limparFormulario();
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
    private void onBtnAdicionarVinculo() {
        Funcionario selecionado = funcionarioListView.getSelecionado();
        if (selecionado == null) {
            feedback.showWarning("Selecione um funcionário!");
            return;
        }
        adicionarVinculoCargoController(selecionado.getId(), null);
    }

    private VinculoCargoController adicionarVinculoCargoController(Long funcionarioId, Long vinculoCargoId) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/jeffersongomes/gestaoponto/view/vinculo-cargo.fxml")
            );

            loader.setControllerFactory(clazz -> {
                if (clazz == VinculoCargoController.class) {
                    return new VinculoCargoController(
                            vinculoCargoService,
                            cargoService,
                            funcaoService,
                            feedback,
                            vinculoFuncaoService,
                            funcionarioId,
                            vinculoCargoId
                    );
                }

                throw new IllegalArgumentException(
                        "Controller não suportado: " + clazz
                );
            });

            Parent view = loader.load();

            VinculoCargoController controller = loader.getController();

            controller.setOnRemover(() -> removerCargo(controller));

            vinculoCargoControllers.add(controller);
            vbVinculosCargos.getChildren().add(view);

            atualizarNumeracao();

            return controller;

        } catch (IOException e) {
            e.printStackTrace();
            feedback.showError("Não foi possível adicionar o vínculo de cargo.");
            return null;
        }
    }

    private void atualizarNumeracao() {
        for (int i = 0; i < vinculoCargoControllers.size(); i++) {
            vinculoCargoControllers.get(i).setNumero(i + 1);
        }
    }

    private void removerCargo(VinculoCargoController controller) {
        int index = vinculoCargoControllers.indexOf(controller);

        if (index >= 0) {
            vinculoCargoControllers.remove(index);
            vbVinculosCargos.getChildren().remove(index);
            atualizarNumeracao();
        }
    }

    @FXML
    private void onBtnSalvar() {
        Funcionario selecionado = funcionarioListView.getSelecionado();
        Long id = selecionado != null ? selecionado.getId() : null;
        if (!validarFormulario()) return;
        Funcionario funcionario = montarFuncionario(id);
        Funcionario salvo = FeedbackExecutor.executar(feedback, () ->
                id == null ? service.salvar(funcionario) : service.atualizar(funcionario)
        );
        if (salvo == null) return;
        if (id == null) {
            funcionarioListView.adicionarFuncionario(salvo);
        } else {
            funcionarioListView.atualizarFuncionario(selecionado, salvo);
        };
        funcionarioListView.setSelecionado(salvo);
        feedback.showSuccess("Funcionário " + (id == null ? "cadastrado" : "atualizado") + " com sucesso!");
    }


    private boolean validarFormulario() {
        FormValidator validator = new FuncionarioFormValidator(
                tfCpf.getText(),
                tfNome.getText(),
                dpDataNascimento.getValue() != null ? dpDataNascimento.getValue().toString() : null,
                tfIdPonto.getText()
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
                tfNome.getText(),
                tfNomeSocial.getText(),
                dpDataNascimento.getValue(),
                tfIdPonto.getText()
        );
    }

    @FXML
    private void onBtnCancelar() {
        boolean confirmado = feedback.showConfirmation("descartar", "alterações");

        if (!confirmado) {
            return;
        }
        funcionarioListView.limparSelecao();
        limparFormulario();
        desabilitarFormulario();
    }

    private void limparFormulario() {
        FXUtils.limparCampos(
                tfCpf,
                tfIdPonto,
                tfNome,
                tfNomeSocial,
                dpDataNascimento
        );
    }

    @FXML
    private void onBtnSalvarVinculos() {
        Funcionario selecionado = funcionarioListView.getSelecionado();
        if (selecionado == null) return;
        salvarVinculosCargos(selecionado.getId());
    }

    private void salvarVinculosCargos(Long funcionarioId) {
        List<VinculoCargo> vinculosCargos = new ArrayList<>();
        List<List<VinculoFuncaoController>> vinculoFuncaoControllers = new ArrayList<>();
        for (VinculoCargoController controller : vinculoCargoControllers) {
            VinculoCargo vinculoCargo = controller.obterVinculoCargo(controller.getVinculoCargoId(), funcionarioId);
            vinculosCargos.add(vinculoCargo);
            vinculoFuncaoControllers.add(controller.getVinculoFuncaoControllers());
        }
        FeedbackExecutor.executar(feedback, () -> vinculoCargoService.salvarTodos(vinculosCargos));
        System.out.println(vinculosCargos);
        salvarVinculosFuncoes(vinculoFuncaoControllers);

    }

    private void salvarVinculosFuncoes(List<List<VinculoFuncaoController>> vinculoFuncaoControllers) {
        List<VinculoFuncao> vinculosFuncoes = new ArrayList<>();
        for (List<VinculoFuncaoController> controllers : vinculoFuncaoControllers) {
            for (VinculoFuncaoController controller : controllers) {
                VinculoFuncao vinculoFuncao = controller.obterVinculoFuncao(controller.getVinculoFuncaoId(), controller.getVinculoCargoId());
                vinculosFuncoes.add(vinculoFuncao);

            }
        }
        FeedbackExecutor.executar(feedback, () -> vinculoFuncaoService.salvarTodos(vinculosFuncoes));
    }

}