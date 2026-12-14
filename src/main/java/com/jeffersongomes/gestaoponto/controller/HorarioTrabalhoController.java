package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.model.HorarioTrabalho;
import com.jeffersongomes.gestaoponto.model.JornadaTrabalho;
import com.jeffersongomes.gestaoponto.model.PeriodoHorario;
import com.jeffersongomes.gestaoponto.ui.FXUtils;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.slf4j.LoggerFactory;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Logger;

public class HorarioTrabalhoController {

    private static final DateTimeFormatter FORMATTER_SEM_PONTOS = DateTimeFormatter.ofPattern("HHmm");

    private static final org.slf4j.Logger log = LoggerFactory.getLogger(HorarioTrabalhoController.class);
    protected final Logger logger;

    @FXML
    private Label lblCargaHoraria;
    @FXML
    private VBox vbSegundaHorarios, vbTercaHorarios, vbQuartaHorarios, vbQuintaHorarios, vbSextaHorarios, vbSabadoHorarios, vbDomingoHorarios;

    private final UIFeedback feedback;
    private Runnable onRemover;
    private final Long horarioTrabalhoId;
    private final JornadaTrabalho jornadaTrabalho;
    private final ObservableList<HorarioTrabalho> horariosObservableList = FXCollections.observableArrayList();

    public JornadaTrabalho getJornadaTrabalho() {
        return jornadaTrabalho;
    }

    public HorarioTrabalhoController(UIFeedback feedback, Long horarioTrabalhoId, JornadaTrabalho jornadaTrabalho) {
        this.feedback = feedback;
        this.horarioTrabalhoId = horarioTrabalhoId;
        this.jornadaTrabalho = jornadaTrabalho;
        this.logger = Logger.getLogger(getClass().getName());
    }

    public void setOnRemover(Runnable callback) {
        this.onRemover = callback;
    }

    @FXML
    private void initialize() {
        configurarCargaHorariaListener();
    }

    @FXML
    private void onAdicionarHorario(ActionEvent event) {
        Button botaoClicado = (Button) event.getSource();

        DayOfWeek diaSemana = DayOfWeek.valueOf(
                botaoClicado.getUserData().toString()
        );

        VBox vbox = obterContainerDia(diaSemana);

        PeriodoHorario periodo = null;
        List<HorarioTrabalho> horarios = jornadaTrabalho.getHorarios();
        for (HorarioTrabalho horario : horarios) {
            if (horario.getDiaSemana() == diaSemana) {
                periodo = new PeriodoHorario(
                        null,
                        horario.getId(),
                        horario.getPeriodos().size() + 1,
                        null,
                        null
                );
                horario.getPeriodos().add(periodo);
            }
        }
        HBox hbPeriodo = criarPeriodo(vbox, periodo);
        vbox.getChildren().add(vbox.getChildren().size(), hbPeriodo);
    }

    private HBox criarPeriodo(VBox containerDia, PeriodoHorario periodo) {
        HBox hbPeriodo = new HBox(10);
        hbPeriodo.setAlignment(Pos.TOP_CENTER);
        Label lbEntrada = new Label("Entrada");
        TextField tfEntrada = adicionarTextField();
        tfEntrada.setId("tfEntrada");
        adicionarListener(periodo, tfEntrada);
        Label lbSaida = new Label("Saída");
        TextField tfSaida = adicionarTextField();
        adicionarListener(periodo, tfSaida);
        tfSaida.setId("tfSaida");
        Button btnRemover = new Button();
        Tooltip.install(btnRemover, new Tooltip("Remover horário"));
        btnRemover.setOnAction(e -> {
            containerDia.getChildren().remove(hbPeriodo);
            atualizarCargaHoraria();
        });
        btnRemover.setGraphic(Icons.iconDelete());

        hbPeriodo.getChildren().addAll(
                lbEntrada,
                tfEntrada,
                lbSaida,
                tfSaida,
                btnRemover
        );
        return hbPeriodo;
    }

    private TextField adicionarTextField() {
        TextField campo = new TextField();
        campo.setPromptText("HH:mm");
        campo.setPrefWidth(70);
        FXUtils.configurarCampoHora(campo);
        return campo;
    }

    private VBox obterContainerDia(DayOfWeek diaSemana) {
        return switch (diaSemana) {
            case DayOfWeek.MONDAY -> vbSegundaHorarios;
            case DayOfWeek.TUESDAY -> vbTercaHorarios;
            case DayOfWeek.WEDNESDAY -> vbQuartaHorarios;
            case DayOfWeek.THURSDAY -> vbQuintaHorarios;
            case DayOfWeek.FRIDAY -> vbSextaHorarios;
            case DayOfWeek.SATURDAY -> vbSabadoHorarios;
            case DayOfWeek.SUNDAY -> vbDomingoHorarios;
        };
    }

    void preencherFormulario(HorarioTrabalho horario) {
        VBox containerDia = obterContainerDia(horario.getDiaSemana());
        for (PeriodoHorario periodo : horario.getPeriodos()) {
            HBox hbPeriodo = criarPeriodo(containerDia, periodo);
            containerDia.getChildren().add(hbPeriodo);
            preencherPeriodo(horario.getDiaSemana(), periodo);
        }
    }

    private void preencherPeriodo(DayOfWeek diaSemana, PeriodoHorario periodo) {
        VBox containerDia = obterContainerDia(diaSemana);
        if (periodo.getEntrada() != null && periodo.getSaida() != null) {
            TextField tfEntrada = (TextField) containerDia.lookup("#tfEntrada");
            tfEntrada.setText(periodo.getEntrada().toString());
            TextField tfSaida = (TextField) containerDia.lookup("#tfSaida");
            tfSaida.setText(periodo.getSaida().toString());
        }
    }

    private void configurarCargaHorariaListener() {
//        for (DayOfWeek diaSemana : DayOfWeek.values()) {
//            VBox containerDia = obterContainerDia(diaSemana);
//
//            for (Node filho : containerDia.getChildren()) {
//                if (filho instanceof HBox hbox) {
//                    TextField tfEntrada = (TextField) hbox.lookup("#tfEntrada");
//                    TextField tfSaida = (TextField) hbox.lookup("#tfSaida");
//
//                    if (tfEntrada != null) adicionarListener(tfEntrada);
//                    if (tfSaida != null) adicionarListener(tfSaida);
//                }
//            }
//        }
    }

    private void adicionarListener(PeriodoHorario periodo, TextField textField) {
        textField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (textField.getId().equals("tfEntrada")) {
                periodo.setEntrada(parseHora(newVal));
            } else if (textField.getId().equals("tfSaida")) {
                periodo.setSaida(parseHora(newVal));
            }
            atualizarCargaHoraria();
        });
    }

    private void atualizarCargaHoraria() {
        Duration total = Duration.ZERO;

        for (DayOfWeek diaSemana : DayOfWeek.values()) {
            VBox containerDia = obterContainerDia(diaSemana);
            if (containerDia != null) {
                for (Node node : containerDia.getChildren()) {
                    if (node instanceof HBox hbox) {

                        TextField tfEntrada = (TextField) hbox.lookup("#tfEntrada");
                        TextField tfSaida = (TextField) hbox.lookup("#tfSaida");

                        if (tfEntrada != null && tfSaida != null) {
                            total = total.plus(calcularDia(tfEntrada, tfSaida));

                        }

                    }
                }
            }
        }

        long horas = total.toHours();
        long minutos = total.toMinutesPart();
        lblCargaHoraria.setText(String.format("%02d:%02d", horas, minutos));
    }

    private Duration calcularDia(TextField entrada, TextField saida) {
        return calcularPeriodo(entrada.getText(), saida.getText());
    }

    private Duration calcularPeriodo(String entrada, String saida) {
        if (!isHorarioCompleto(entrada) || !isHorarioCompleto(saida)) {
            return Duration.ZERO;
        }
        try {
            LocalTime e = parseHora(entrada.trim());
            LocalTime s = parseHora(saida.trim());

            Duration d = Duration.between(e, s);

            if (s.isBefore(e)) return Duration.ZERO;

            return Duration.between(e, s);
        } catch (DateTimeParseException e) {
            e.printStackTrace();
            return Duration.ZERO;
        }
    }

    private LocalTime parseHora(String texto) {
        if (texto.contains(":")) {
            return LocalTime.parse(texto);
        }
        return LocalTime.parse(texto, FORMATTER_SEM_PONTOS);
    }

    private boolean isHorarioCompleto(String texto) {
        if (texto == null) return false;
        String limpo = texto.trim();
        // Aceita "HHmm" (4 dígitos) ou "HH:mm" (5 caracteres)
        return limpo.matches("\\d{4}|\\d{2}:\\d{2}");
    }


}