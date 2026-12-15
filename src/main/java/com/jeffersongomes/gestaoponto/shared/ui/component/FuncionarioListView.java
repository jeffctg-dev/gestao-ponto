package com.jeffersongomes.gestaoponto.shared.ui.component;

import com.jeffersongomes.gestaoponto.features.funcionario.Funcionario;
import com.jeffersongomes.gestaoponto.shared.ui.FXUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ListView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public class FuncionarioListView {

    private final ListView<Funcionario> listView;
    private final ObservableList<Funcionario> funcionariosObservableList =
            FXCollections.observableArrayList();

    public FuncionarioListView(ListView<Funcionario> listView) {
        this.listView = listView;
        this.listView.setItems(funcionariosObservableList.sorted(Comparator.comparing(Funcionario::getNome)));
        FXUtils.configurarExibicaoNomeListView(this.listView, Funcionario::getNome);
    }

    /**
     * Carrega a lista de funcionários no componente, preservando seleção se possível.
     */
    public void carregarFuncionarios(List<Funcionario> funcionarios) {
        Funcionario selecionado = getSelecionado();
        funcionariosObservableList.setAll(funcionarios);

        if (selecionado != null && funcionarios.contains(selecionado)) {
            listView.getSelectionModel().select(selecionado);
        }
    }

    public List<Funcionario> getFuncionarios() {
        return new ArrayList<>(funcionariosObservableList);
    }

    /**
     * Retorna o funcionário selecionado ou null se nada estiver selecionado.
     */
    public Funcionario getSelecionado() {
        return listView.getSelectionModel().getSelectedItem();
    }

    public void setSelecionado(Funcionario funcionario) {
        listView.getSelectionModel().select(funcionario);
    }

    /**
     * Define uma ação a ser executada quando um funcionário for selecionado.
     */
    public void setOnFuncionarioSelecionado(Consumer<Funcionario> callback) {
        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            callback.accept(newVal); // pode ser null
        });
    }


    public void adicionarFuncionario(Funcionario funcionario) {
        funcionariosObservableList.add(funcionario);
    }

    public void atualizarFuncionario(Funcionario antigo, Funcionario novo) {
        int index = funcionariosObservableList.indexOf(antigo);
        if (index >= 0) {
            funcionariosObservableList.set(index, novo);
        }
    }

    public void removerFuncionario(Funcionario funcionario) {
        funcionariosObservableList.remove(funcionario);
    }

    public void limparSelecao() {
        listView.getSelectionModel().clearSelection();
    }

    public void habilitar() {
        listView.setDisable(false);
    }

    public void desabilitar() {
        listView.setDisable(true);
    }

}