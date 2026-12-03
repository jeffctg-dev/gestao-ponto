package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.config.AppContainer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainController {

    @FXML
    private StackPane contentPane;

    @FXML
    private void abrirTelaFuncionario() {
        carregarTela("/com/jeffersongomes/gestaoponto/view/funcionario.fxml");
    }

    @FXML
    private void abrirTelaHorarioTrabalho() {
        carregarTela("/com/jeffersongomes/gestaoponto/view/horario-trabalho.fxml");
    }

    @FXML
    private void abrirTelaDataEspecial() {
        carregarTela("/com/jeffersongomes/gestaoponto/view/data-especial.fxml");
    }

    private static final Logger logger = Logger.getLogger(MainController.class.getName());
    private final AppContainer container;

    public MainController(AppContainer container) {
        this.container = container;
    }

    private void carregarTela(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(container::createController);
            Parent tela = loader.load();
            StackPane.setAlignment(tela, Pos.CENTER);
            contentPane.getChildren().setAll(tela);
        } catch (IOException e) {
            logger.log(Level.WARNING, "Erro ao carregar tela: " + fxmlPath, e);
        }
    }

}