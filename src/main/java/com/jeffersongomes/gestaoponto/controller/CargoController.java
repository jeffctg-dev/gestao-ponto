package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.model.Cargo;
import com.jeffersongomes.gestaoponto.service.CargoService;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.ui.helper.FormHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

public class CargoController {

    private final ObservableList<Cargo> cargosObservable = FXCollections.observableArrayList();
    private final ComboBox<Cargo> cbCargos;
    private final CargoService service;
    private final UIFeedback feedback;

    public CargoController(ComboBox<Cargo> cbCargos, CargoService service, UIFeedback feedback) {
        this.cbCargos = cbCargos;
        this.service = service;
        this.feedback = feedback;
    }

    public void setUp() {
        cargosObservable.clear();
        cbCargos.setItems(cargosObservable);
        cargosObservable.setAll(service.buscarTodos());
        FormHelper.configurarExibicaoNomeComboBox(cbCargos, Cargo::getNome);
    }

    public void adicionarCargo() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Novo Cargo");
        dialog.setHeaderText(null);
        dialog.setContentText("Digite o nome do novo cargo:");

        FormHelper.apenasLetrasMaiusculas(dialog.getEditor());

        Optional<String> resultado = dialog.showAndWait();
        if (resultado.isPresent()) {
            Cargo novoCargo = new Cargo(null, resultado.get());
            Cargo salvo = FeedbackExecutor.executar(feedback, () -> service.salvar(novoCargo));
            if (salvo == null) return;
            cargosObservable.add(salvo);
            feedback.showSuccess("Cargo cadastrado com sucesso!");
            cbCargos.getSelectionModel().select(salvo);
        }
    }

    public void editarCargo() {
        Cargo selecionado = cbCargos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            feedback.showWarning("Selecione um cargo!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selecionado.getNome());
        dialog.setTitle("Editar Cargo");
        dialog.setHeaderText(null);
        dialog.setContentText("Novo nome:");

        FormHelper.apenasLetrasMaiusculas(dialog.getEditor());

        Optional<String> resultado = dialog.showAndWait();

        if (resultado.isPresent()) {
            String novoNome = resultado.get();
            if (!novoNome.isBlank() && !novoNome.equals(selecionado.getNome())) {
                Cargo atualizado = new Cargo(selecionado.getId(), novoNome);
                Cargo salvo = FeedbackExecutor.executar(feedback, () -> service.atualizar(atualizado));

                if (salvo == null) return;

                int index = cargosObservable.indexOf(selecionado);
                if (index >= 0) {
                    cargosObservable.set(index, salvo);
                }
                feedback.showSuccess("Cargo atualizado com sucesso!");
                cbCargos.getSelectionModel().select(salvo);
            }
        }

    }

    public void apagarCargo() {
        Cargo selecionado = cbCargos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            feedback.showWarning("Selecione um cargo!");
            return;
        }

        boolean confirmado = feedback.showConfirmation("apagar", "cargo");

        if (!confirmado) {
            return;
        }

        FeedbackExecutor.executar(feedback, () -> {
            service.remover(selecionado.getId());
            cargosObservable.remove(selecionado);
            feedback.showSuccess("Cargo apagado com sucesso!");
        });
        cbCargos.getSelectionModel().select(null);

    }

}
