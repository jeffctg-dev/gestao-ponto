package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.model.Funcao;
import com.jeffersongomes.gestaoponto.service.FuncaoService;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.ui.helper.FormHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

public class FuncaoController {

    private final ObservableList<Funcao> funcoesObservable = FXCollections.observableArrayList();
    private final ComboBox<Funcao> cbFuncoes;
    private final FuncaoService service;
    private final UIFeedback feedback;

    public FuncaoController(ComboBox<Funcao> cbFuncoes, FuncaoService service, UIFeedback feedback) {
        this.cbFuncoes = cbFuncoes;
        this.service = service;
        this.feedback = feedback;
    }

    public void setUp() {
        funcoesObservable.clear();
        cbFuncoes.setItems(funcoesObservable);
        funcoesObservable.setAll(service.buscarTodos());
        FormHelper.configurarExibicaoNomeComboBox(cbFuncoes, Funcao::getNome);
    }

    public void adicionarFuncao() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nova Funcao");
        dialog.setHeaderText(null);
        dialog.setContentText("Digite o nome da nova função:");

        FormHelper.apenasLetrasMaiusculas(dialog.getEditor());

        Optional<String> resultado = dialog.showAndWait();
        if (resultado.isPresent()) {
            Funcao novaFuncao = new Funcao(null, resultado.get());
            Funcao salvo = FeedbackExecutor.executar(feedback, () -> service.salvar(novaFuncao));
            if (salvo == null) return;
            funcoesObservable.add(salvo);
            feedback.showSuccess("Funcao cadastrada com sucesso!");
            cbFuncoes.getSelectionModel().select(salvo);
        }
    }

    public void editarFuncao() {
        Funcao selecionado = cbFuncoes.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            feedback.showWarning("Selecione uma função!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selecionado.getNome());
        dialog.setTitle("Editar Funcao");
        dialog.setHeaderText(null);
        dialog.setContentText("Novo" +
                " nome:");

        FormHelper.apenasLetrasMaiusculas(dialog.getEditor());

        Optional<String> resultado = dialog.showAndWait();

        if (resultado.isPresent()) {
            String novoNome = resultado.get();
            if (!novoNome.isBlank() && !novoNome.equals(selecionado.getNome())) {
                Funcao atualizado = new Funcao(selecionado.getId(), novoNome);
                Funcao salvo = FeedbackExecutor.executar(feedback, () -> service.atualizar(atualizado));

                if (salvo == null) return;

                int index = funcoesObservable.indexOf(selecionado);
                if (index >= 0) {
                    funcoesObservable.set(index, salvo);
                }
                feedback.showSuccess("Funcao atualizado com sucesso!");
                cbFuncoes.getSelectionModel().select(salvo);
            }
        }

    }

    public void apagarFuncao() {
        Funcao selecionado = cbFuncoes.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            feedback.showWarning("Selecione uma função!");
            return;
        }

        boolean confirmado = feedback.showConfirmation("apagar", "função");

        if (!confirmado) {
            return;
        }

        FeedbackExecutor.executar(feedback, () -> {
            service.remover(selecionado.getId());
            funcoesObservable.remove(selecionado);
            feedback.showSuccess("Função apagado com sucesso!");
        });
        cbFuncoes.getSelectionModel().select(null);

    }


}
