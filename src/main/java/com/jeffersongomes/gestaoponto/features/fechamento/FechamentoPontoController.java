package com.jeffersongomes.gestaoponto.features.fechamento;

import com.jeffersongomes.gestaoponto.config.AppConfig;
import com.jeffersongomes.gestaoponto.features.folha.FolhaPonto;
import com.jeffersongomes.gestaoponto.features.folha.FolhaPontoService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;

import java.time.YearMonth;
import java.util.List;
import java.util.stream.IntStream;

public class FechamentoPontoController {

    @FXML
    private ComboBox<Integer> cbAno;
    @FXML
    private ComboBox<Integer> cbMes;

    private final FolhaPontoService folhaPontoService;

    public FechamentoPontoController(FolhaPontoService folhaPontoService) {
        this.folhaPontoService = folhaPontoService;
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
    private void onBtnConsultar() {

        YearMonth periodo = YearMonth.of(
                cbAno.getValue(),
                cbMes.getValue()
        );
        List<FolhaPonto> folhas = folhaPontoService.montarFolhas(periodo);
        folhas.forEach(folhaPontoService::salvar);
    }
}
