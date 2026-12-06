package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.enums.AusenciaTipo;
import com.jeffersongomes.gestaoponto.model.Ausencia;
import com.jeffersongomes.gestaoponto.ui.FXUtils;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.ui.validation.AusenciaFormValidator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;

public class ModalAusenciaController {

    @FXML
    private Button btnCancelar, btnSalvar;
    @FXML
    private ComboBox<AusenciaTipo> cbTipo;
    @FXML
    private DatePicker dpDataInicio, dpDataFim;

    private UIFeedback feedback;
    private final ObservableList<AusenciaTipo> tipoAusenciasObservableList = FXCollections.observableArrayList();

    private Ausencia ausencia;
    private Ausencia resultado;
    private Long funcionarioId;

    @FXML
    private void initialize() {
        adicionarIcones();
        tipoAusenciasObservableList.setAll(AusenciaTipo.values());
        cbTipo.setItems(tipoAusenciasObservableList);
        FXUtils.configurarExibicaoNomeComboBox(cbTipo, AusenciaTipo::getDescricao);
    }

    private void adicionarIcones() {
        btnSalvar.setGraphic(Icons.iconSave());
        btnCancelar.setGraphic(Icons.iconCancel());
    }

    @FXML
    private void onBtnSalvar() {
        if (!validarFormulario()) return;

        Long id = (ausencia != null ? ausencia.getId() : null);
        resultado = new Ausencia(
                id,
                cbTipo.getValue(),
                dpDataInicio.getValue(),
                dpDataFim.getValue(),
                funcionarioId
        );
        fecharModal();
    }

    private boolean validarFormulario() {
        AusenciaFormValidator validator = new AusenciaFormValidator(
                cbTipo.getValue(),
                dpDataInicio.getValue() != null ? dpDataInicio.getValue().toString() : null,
                dpDataFim.getValue() != null ? dpDataFim.getValue().toString() : null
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
            resultado = null;
            fecharModal();
        }
    }

    private void fecharModal() {
        Stage stage = (Stage) cbTipo.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }

    public Ausencia getResultado() {
        return resultado;
    }

    public void setFeedback(UIFeedback feedback) {
        if (feedback == null) return;
        this.feedback = feedback;
    }

    public void setAusencia(Ausencia ausencia) {
        this.ausencia = ausencia;
    }

    public void setFuncionarioId(Long id) {
        this.funcionarioId = id;
    }

    public void preencherFormulario(Ausencia ausencia) {
        if (ausencia != null) {
            cbTipo.setValue(ausencia.getTipo());
            dpDataInicio.setValue(ausencia.getDataInicio());
            dpDataFim.setValue(ausencia.getDataFim());
        }
    }

}

