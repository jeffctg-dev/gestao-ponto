package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.config.AppConfig;
import com.jeffersongomes.gestaoponto.model.FolhaPonto;
import com.jeffersongomes.gestaoponto.report.pdf.ExportadorEspelhoPonto;
import com.jeffersongomes.gestaoponto.service.FolhaPontoService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.IntStream;

public class FolhaPontoController {

    @FXML
    private ComboBox<Integer> cbAno;
    @FXML
    private ComboBox<Integer> cbMes;

    private final FolhaPontoService service;
    private final ExportadorEspelhoPonto exportadorEspelhoPonto;

    public FolhaPontoController(FolhaPontoService service, ExportadorEspelhoPonto exportadorEspelhoPonto) {
        this.service = service;
        this.exportadorEspelhoPonto = exportadorEspelhoPonto;
    }

    @FXML
    private void initialize() {
        configurarPeriodo();
    }

    private void configurarPeriodo() {
        YearMonth periodo = YearMonth.now().minusMonths(1);

        cbAno.setItems(
                FXCollections.observableArrayList(
                        IntStream.rangeClosed(
                                AppConfig.ANO_INICIAL,
                                periodo.getYear()
                        ).boxed().toList()
                )
        );

        cbMes.setItems(
                FXCollections.observableArrayList(
                        IntStream.rangeClosed(1, 12).boxed().toList()
                )
        );

        cbAno.setValue(periodo.getYear());
        cbMes.setValue(periodo.getMonthValue());
    }

    @FXML
    private void onBtnBaixar() throws IOException {
        List<FolhaPonto> folhas = service.buscarTodos();
        exportadorEspelhoPonto.exportar(folhas.get(31), new FileOutputStream("teste.pdf"));
    }

    @FXML
    private void onBtnBaixarTodas() {

    }

}
