package com.jeffersongomes.gestaoponto.features.jornada;

import com.jeffersongomes.gestaoponto.shared.ui.FXUtils;
import com.jeffersongomes.gestaoponto.shared.ui.Icons;
import com.jeffersongomes.gestaoponto.shared.ui.feedback.UIFeedback;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class JornadaItemController {

    @FXML
    private DatePicker dpDataInicio, dpDataFim;
    @FXML
    private Label lblNumero, lblCargaHoraria;
    @FXML
    private VBox vbSegundaHorarios, vbTercaHorarios, vbQuartaHorarios, vbQuintaHorarios, vbSextaHorarios, vbSabadoHorarios, vbDomingoHorarios;
    ;

    private final UIFeedback feedback;
    private JornadaTrabalho jornada;
    private Runnable onRemover;

    public JornadaItemController(UIFeedback feedback, JornadaTrabalho jornada) {
        this.feedback = feedback;
        this.jornada = jornada;
    }

    public JornadaTrabalho getJornada() {
        return jornada;
    }

    public void setNumero(int numero) {
        lblNumero.setText("Jornada #" + numero);
    }

    public void setOnRemover(Runnable callback) {
        this.onRemover = callback;
    }

    @FXML
    private void initialize() {
        dpDataInicio.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        jornada.setDataInicio(newValue)
        );

        dpDataFim.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        jornada.setDataFim(newValue)
        );
    }

    @FXML
    private void onBtnRemover() {
        if (onRemover != null) {
            onRemover.run();
        }
    }

    @FXML
    private void onBtnAdicionarPeriodo(ActionEvent event) {
        System.out.println(jornada.getHorarios());
        Button botaoClicado = (Button) event.getSource();

        DayOfWeek diaSemana = DayOfWeek.valueOf(botaoClicado.getUserData().toString());

        VBox vbox = obterContainerDia(diaSemana);

        PeriodoHorario periodo = new PeriodoHorario(null, null, null, null, null);

        for (HorarioTrabalho horario : jornada.getHorarios()) {
            if (horario.getDiaSemana() == diaSemana) {
                periodo.setHorarioTrabalhoId(horario.getId());
                periodo.setOrdem(horario.getPeriodos().size() + 1);
                horario.getPeriodos().add(periodo);
                HBox hbPeriodo = criarPeriodo(vbox, periodo, horario);
                vbox.getChildren().add(hbPeriodo);
            }
        }

        if (periodo.getOrdem() == null) {
            periodo.setOrdem(1);
            HorarioTrabalho horario = new HorarioTrabalho(null, jornada.getId(), diaSemana, null, new ArrayList<>());
            jornada.getHorarios().add(horario);
            horario.getPeriodos().add(periodo);
            HBox hbPeriodo = criarPeriodo(vbox, periodo, horario);
            vbox.getChildren().add(hbPeriodo);
        }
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

    public void preencherJornada(JornadaTrabalho jornada) {
        dpDataInicio.setValue(jornada.getDataInicio());
        dpDataFim.setValue(jornada.getDataFim());

        for (HorarioTrabalho horario : jornada.getHorarios()) {
            VBox containerDia = obterContainerDia(horario.getDiaSemana());
            for (PeriodoHorario periodo : horario.getPeriodos()) {
                HBox hbPeriodo = criarPeriodo(containerDia, periodo, horario);
                containerDia.getChildren().add(hbPeriodo);
                preencherPeriodo(hbPeriodo, periodo);
            }
        }
    }

    private void preencherPeriodo(HBox hbPeriodo, PeriodoHorario periodo) {
        if (periodo.getEntrada() != null && periodo.getSaida() != null) {
            TextField tfEntrada = (TextField) hbPeriodo.lookup("#tfEntrada");
            tfEntrada.setText(periodo.getEntrada().toString());
            TextField tfSaida = (TextField) hbPeriodo.lookup("#tfSaida");
            tfSaida.setText(periodo.getSaida().toString());
        }
    }

    private HBox criarPeriodo(VBox containerDia, PeriodoHorario periodo, HorarioTrabalho horario) {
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
            horario.getPeriodos().remove(periodo);
            atualizarOrdemPeriodos(horario.getPeriodos());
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

    private void atualizarOrdemPeriodos(List<PeriodoHorario> periodos) {
        for (int i = 0; i < periodos.size(); i++) {
            periodos.get(i).setOrdem(i + 1);
        }
    }

    private TextField adicionarTextField() {
        TextField campo = new TextField();
        campo.setPromptText("HH:mm");
        campo.setPrefWidth(70);
        FXUtils.configurarCampoHora(campo);
        return campo;
    }

    private void adicionarListener(PeriodoHorario periodo, TextField textField) {
        textField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (isHorarioCompleto(newVal)) {
                if (textField.getId().equals("tfEntrada")) {
                    periodo.setEntrada(parseHora(newVal));
                } else if (textField.getId().equals("tfSaida")) {
                    periodo.setSaida(parseHora(newVal));
                }
                atualizarCargaHoraria();
            }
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

            if (s.isBefore(e)) return Duration.ZERO;

            return Duration.between(e, s);
        } catch (DateTimeParseException e) {
            return Duration.ZERO;
        }
    }

    private LocalTime parseHora(String texto) {
        if (texto.contains(":")) {
            return LocalTime.parse(texto);
        }
        return LocalTime.parse(texto, DateTimeFormatter.ofPattern("HHmm"));
    }

    private boolean isHorarioCompleto(String texto) {
        if (texto == null) return false;
        String limpo = texto.trim();
        // Aceita "HHmm" (4 dígitos) ou "HH:mm" (5 caracteres)
        return limpo.matches("\\d{4}|\\d{2}:\\d{2}");
    }


}
