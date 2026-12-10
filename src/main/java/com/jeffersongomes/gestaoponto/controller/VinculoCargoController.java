package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.enums.RegimeContratacao;
import com.jeffersongomes.gestaoponto.model.Cargo;
import com.jeffersongomes.gestaoponto.model.VinculoCargo;
import com.jeffersongomes.gestaoponto.model.VinculoFuncao;
import com.jeffersongomes.gestaoponto.service.CargoService;
import com.jeffersongomes.gestaoponto.service.FuncaoService;
import com.jeffersongomes.gestaoponto.service.VinculoCargoService;
import com.jeffersongomes.gestaoponto.service.VinculoFuncaoService;
import com.jeffersongomes.gestaoponto.ui.FXUtils;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class VinculoCargoController {

    @FXML
    private Button btnAdicionar, btnEditar, btnApagar,
            btnRemover;
    @FXML
    private ComboBox<Cargo> cbCargos;
    @FXML
    private ComboBox<RegimeContratacao> cbRegimes;
    @FXML
    private DatePicker dpDataEntrada, dpDataSaida;
    @FXML
    private Label lblNumero;
    @FXML
    private TextField tfMatricula;
    @FXML
    private Parent view;
    @FXML
    private VBox vcVinculosFuncao;

    private final VinculoCargoService service;
    private final VinculoFuncaoService vinculoFuncaoService;
    private final List<VinculoFuncaoController> vinculoFuncaoControllers = new ArrayList<>();
    private final List<VinculoCargo> vinculosCargo = new ArrayList<>();
    private final CargoService cargoService;
    private final FuncaoService funcaoService;
    private final UIFeedback feedback;
    private CargoController cargoController;
    private Runnable onRemover;
    private final Long funcionarioId;
    private Long vinculoCargoId;

    @FXML
    private void initialize() {
        configurarComponentes();
    }

    private void configurarComponentes() {
        configurarIcones();
        configurarCampos();
        configurarComboBoxes();
    }

    private void configurarIcones() {
        btnAdicionar.setGraphic(Icons.iconAdd());
        btnEditar.setGraphic(Icons.iconEdit());
        btnApagar.setGraphic(Icons.iconDelete());
        btnRemover.setGraphic(Icons.iconDelete());
    }

    private void configurarCampos() {
        FXUtils.apenasNumeros(tfMatricula);
    }

    private void configurarComboBoxes() {
        cbRegimes.getItems().setAll(RegimeContratacao.values());
        FXUtils.configurarExibicaoNomeComboBox(cbRegimes, RegimeContratacao::getDescricao);

        cargoController = new CargoController(cbCargos, cargoService, feedback);
        cargoController.setUp();
        btnAdicionar.setOnAction(e -> cargoController.adicionarCargo());
        btnEditar.setOnAction(e -> cargoController.editarCargo());
        btnApagar.setOnAction(e -> cargoController.apagarCargo());

    }

    @FXML
    private void onBtnRemover() {
        if (onRemover != null) {
            onRemover.run();
        }
        boolean confirmado = feedback.showConfirmation("apagar", "vínculo");
        if (!confirmado) return;
        FeedbackExecutor.executar(feedback, () -> {
            service.remover(vinculoCargoId);
            feedback.showSuccess("Vínculo apagado com sucesso!");
        });
    }

    public VinculoCargoController(VinculoCargoService service, CargoService cargoService, FuncaoService funcaoService, UIFeedback feedback, VinculoFuncaoService vinculoFuncaoService, Long funcionarioId, Long vinculoCargoId) {
        this.service = service;
        this.cargoService = cargoService;
        this.funcaoService = funcaoService;
        this.feedback = feedback;
        this.vinculoFuncaoService = vinculoFuncaoService;
        this.funcionarioId = funcionarioId;
        this.vinculoCargoId = vinculoCargoId;
    }

    public void setNumero(int numero) {
        lblNumero.setText("Vínculo #" + numero);
    }

    public void setOnRemover(Runnable callback) {
        this.onRemover = callback;
    }

    public void setView(Parent view) {
        this.view = view;
    }

    public Parent getView() {
        return view;
    }

    public List<VinculoCargo> getVinculosCargo() {
        return vinculosCargo;
    }

    public void preencher(VinculoCargo vinculoCargo) {
        tfMatricula.setText(vinculoCargo.getMatricula());
        cbRegimes.setValue(vinculoCargo.getRegimeContratacao());
        cbCargos.setValue(cargoService.buscarPorId(vinculoCargo.getCargoId()));
        dpDataEntrada.setValue(vinculoCargo.getDataEntrada());
        dpDataSaida.setValue(vinculoCargo.getDataSaida());
        carregarVinculosFuncao(vinculoCargo.getId());
    }

    private void carregarVinculosFuncao(Long vinculoCargoId) {
        limparVinculosFuncao();
        List<VinculoFuncao> vinculosFuncao = vinculoFuncaoService.buscarPorFuncionario(vinculoCargoId);
        for (VinculoFuncao vinculoFuncao : vinculosFuncao) {
            VinculoFuncaoController controller = adicionarVinculoFuncaoController(vinculoFuncao.getId(), vinculoCargoId);
            controller.preencher(vinculoFuncao);
        }
    }

    private void limparVinculosFuncao() {
        for (VinculoFuncaoController controller : vinculoFuncaoControllers) {
            vcVinculosFuncao.getChildren().remove(controller.getView());
        }
        vinculoFuncaoControllers.clear();
    }

    public VinculoCargo obterVinculoCargo(Long id, Long funcionarioId) {
        return new VinculoCargo(
                id,
                funcionarioId,
                tfMatricula.getText(),
                cbRegimes.getValue(),
                cbCargos.getValue().getId(),
                dpDataEntrada.getValue(),
                dpDataSaida.getValue(),
                null
        );
    }

    @FXML
    private void onBtnAdicionarVinculoFuncao() {
        Cargo cargo = cbCargos.getValue() != null ? cbCargos.getValue() : null;
        if (cargo == null) {
            feedback.showWarning("Preencha os dados do cargo!");
            return;
        }
        VinculoCargo vinculoCargo = obterVinculoCargo(vinculoCargoId, funcionarioId);
        adicionarVinculoFuncaoController(null, vinculoCargo.getId());
    }

    private VinculoFuncaoController adicionarVinculoFuncaoController(Long vinculoFuncaoId, Long vinculoCargoId) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/jeffersongomes/gestaoponto/view/vinculo-funcao.fxml")
            );
            loader.setControllerFactory(clazz -> {
                if (clazz == VinculoFuncaoController.class) {
                    return new VinculoFuncaoController(
                            vinculoFuncaoService,
                            funcaoService,
                            feedback,
                            vinculoCargoId,
                            vinculoFuncaoId
                    );
                }
                throw new IllegalArgumentException(
                        "Controller não suportado: " + clazz
                );
            });
            Parent view = loader.load();
            VinculoFuncaoController controller = loader.getController();
            controller.setOnRemover(() -> removerFuncao(controller));
            vinculoFuncaoControllers.add(controller);
            vcVinculosFuncao.getChildren().add(view);
            atualizarNumeracao();
            return controller;
        } catch (IOException e) {
            e.printStackTrace();
            feedback.showError("Não foi possível adicionar o vínculo de função.");
            return null;
        }

    }

    private void atualizarNumeracao() {
        for (int i = 0; i < vinculoFuncaoControllers.size(); i++) {
            vinculoFuncaoControllers.get(i).setNumero(i + 1);
        }
    }

    private void removerFuncao(VinculoFuncaoController controller) {
        int index = vinculoFuncaoControllers.indexOf(controller);
        if (index >= 0) {
            vinculoFuncaoControllers.remove(index);
            vcVinculosFuncao.getChildren().remove(index);
            atualizarNumeracao();
        }
    }

    public Long getVinculoCargoId() {
        return vinculoCargoId;
    }

    public void setVinculoCargoId(Long vinculoCargoId) {
        this.vinculoCargoId = vinculoCargoId;
    }

    public List<VinculoFuncaoController> getVinculoFuncaoControllers() {
        return vinculoFuncaoControllers;
    }
}
