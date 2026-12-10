package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.model.HorarioTrabalho;
import com.jeffersongomes.gestaoponto.model.JornadaTrabalho;
import com.jeffersongomes.gestaoponto.model.PeriodoHorario;
import com.jeffersongomes.gestaoponto.service.FuncionarioService;
import com.jeffersongomes.gestaoponto.service.HorarioTrabalhoService;
import com.jeffersongomes.gestaoponto.service.JornadaTrabalhoService;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.component.FuncionarioListView;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.ui.FXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;

public class JornadaTrabalhoController {

    @FXML
    private Button btnAdicionar, btnCancelar, btnEditar, btnSalvar;
    @FXML
    private DatePicker dpDataInicio, dpDataFim;
    @FXML
    private HBox hbToolbar;
    @FXML
    private Label lblCargaHoraria;
    @FXML
    private ListView<Funcionario> lvFuncionarios;
    @FXML
    private TitledPane tpFormulario;
    @FXML
    private VBox vbSegundaHorarios, vbTercaHorarios, vbQuartaHorarios, vbQuintaHorarios, vbSextaHorarios, vbSabadoHorarios, vbDomingoHorarios;

    private final UIFeedback feedback;
    private final Map<DayOfWeek, List<TextField[]>> camposHorariosPorDia = new EnumMap<>(DayOfWeek.class);
    private final JornadaTrabalhoService service;
    private HorarioTrabalhoService horarioTrabalhoService;
    private FuncionarioService funcionarioService;
    private FuncionarioListView funcionarioListView;

    public JornadaTrabalhoController(UIFeedback feedback, JornadaTrabalhoService service,
                                     HorarioTrabalhoService horarioTrabalhoService,
                                     FuncionarioService funcionarioService) {
        this.feedback = feedback;
        this.service = service;
        this.horarioTrabalhoService = horarioTrabalhoService;
        this.funcionarioService = funcionarioService;
    }

    @FXML
    private void initialize() {
        adicionarIcones();
        configurarListView();
        desabilitarFormulario();
    }

    private void adicionarIcones() {
        btnAdicionar.setGraphic(Icons.iconAdd());
        btnEditar.setGraphic(Icons.iconEdit());
        btnSalvar.setGraphic(Icons.iconSave());
        btnCancelar.setGraphic(Icons.iconCancel());
    }

    private void configurarListView() {
        funcionarioListView = new FuncionarioListView(lvFuncionarios);
        funcionarioListView.carregarFuncionarios(funcionarioService.buscarTodos());
        funcionarioListView.setOnFuncionarioSelecionado(f -> {
            limparFormulario();
            if (f != null) {
                carregarHorarios(f);
                configurarCargaHorariaListener();
                atualizarCargaHoraria();
            }
        });
    }

    private void limparFormulario() {
        for (DayOfWeek diaSemana : camposHorariosPorDia.keySet()) {
            obterContainerDia(diaSemana.toString()).getChildren().clear();
        }
        camposHorariosPorDia.clear();
    }

    private void carregarHorarios(Funcionario funcionario) {
        try {
            List<JornadaTrabalho> jornadas = service.buscarPorFuncionario(funcionario.getId());
            // TODO só está usando o horário da primeira jornada da lista
            Map<DayOfWeek, List<PeriodoHorario>> periodosPorDia = mapearPeriodosPorDia(jornadas.getFirst().getHorarios());
            preencherFormulario(jornadas,periodosPorDia);
        } catch (RuntimeException e) {
            feedback.showWarning(e.getMessage());
            limparFormulario();
        }
    }

    private Map<DayOfWeek, List<PeriodoHorario>> mapearPeriodosPorDia(List<HorarioTrabalho> horarios) {
        Map<DayOfWeek, List<PeriodoHorario>> periodosPorDia = new HashMap<>();
        for (HorarioTrabalho horario : horarios) {
            periodosPorDia.put(horario.getDiaSemana(), horario.getPeriodos());
        }
        return periodosPorDia;
    }

    private void preencherFormulario(List<JornadaTrabalho> jornadas, Map<DayOfWeek, List<PeriodoHorario>> periodosPorDia) {

        if (periodosPorDia == null) return;

        for (Map.Entry<DayOfWeek, List<PeriodoHorario>> entry : periodosPorDia.entrySet()) {
            DayOfWeek diaSemana = entry.getKey();
            List<PeriodoHorario> valor = entry.getValue();

            for (PeriodoHorario periodo : valor) {
                adicionarCamposEntradaSaida(diaSemana.toString(), periodo.getEntrada().toString(), periodo.getSaida().toString());
            }
        }

        // TODO só está usando a primeira jornada da lista
        JornadaTrabalho jornada = jornadas.getFirst();
        dpDataInicio.setValue(jornada.getDataInicio());
        dpDataFim.setValue(jornada.getDataFim());
    }

    private void configurarCargaHorariaListener() {
        for (List<TextField[]> list : camposHorariosPorDia.values()) {
            for (TextField[] campo : list) {
                adicionarListener(campo[0]);
                adicionarListener(campo[1]);
            }
        }
    }

    private void adicionarListener(TextField textField) {
        textField.textProperty().addListener((obs, oldVal, newVal) -> atualizarCargaHoraria());
    }

    private void atualizarCargaHoraria() {
        Duration total = Duration.ZERO;

        for (List<TextField[]> list : camposHorariosPorDia.values()) {
            for (TextField[] campo : list) {
                total = total.plus(calcularDia(campo[0], campo[1]));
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
        try {
            if (entrada.isEmpty() || saida.isEmpty()) return Duration.ZERO;

            LocalTime e = LocalTime.parse(entrada);
            LocalTime s = LocalTime.parse(saida);

            return Duration.between(e, s);
        } catch (Exception e) {
            return Duration.ZERO;
        }
    }

    private void desabilitarFormulario() {
        tpFormulario.setDisable(true);
        hbToolbar.setDisable(false);
        lvFuncionarios.setDisable(false);
    }

    @FXML
    private void onAdicionarHorario(ActionEvent event) {
        Button button = (Button) event.getSource();
        String userData = (String) button.getUserData();
        adicionarCamposEntradaSaida(userData, null, null);
    }

    private void adicionarCamposEntradaSaida(String userData, String entrada, String saida) {
        VBox container = obterContainerDia(userData);
        HBox horario = new HBox(10);
        horario.setAlignment(Pos.TOP_CENTER);
        Label lbEntrada = new Label("Entrada");
        TextField tfEntrada = adicionarTextField();
        Label lbSaida = new Label("Saída");
        TextField tfSaida = adicionarTextField();
        TextField[] campos = new TextField[]{tfEntrada, tfSaida};
        DayOfWeek diaSemana = DayOfWeek.valueOf(userData);
        if (camposHorariosPorDia.containsKey(diaSemana)) {
            camposHorariosPorDia.get(diaSemana).add(campos);
        } else {
            camposHorariosPorDia.put((diaSemana), new ArrayList<>(List.<TextField[]>of(campos)));
        }
        Button btnRemover = new Button();
        Tooltip.install(btnRemover, new Tooltip("Remover horário"));
        btnRemover.setOnAction(e -> {
                    removerCampoHorariosPorDia(diaSemana, campos);
                    container.getChildren().remove(horario);
                }
        );
        btnRemover.setGraphic(Icons.iconDelete());
        if (entrada != null && saida != null) {
            campos[0].setText(entrada);
            campos[1].setText(saida);
        }
        horario.getChildren().addAll(
                lbEntrada,
                campos[0],
                lbSaida,
                campos[1],
                btnRemover
        );
        container.getChildren().add(horario);
    }

    private VBox obterContainerDia(String diaSemana) {
        return switch (diaSemana) {
            case "MONDAY" -> vbSegundaHorarios;
            case "TUESDAY" -> vbTercaHorarios;
            case "WEDNESDAY" -> vbQuartaHorarios;
            case "THURSDAY" -> vbQuintaHorarios;
            case "FRIDAY" -> vbSextaHorarios;
            case "SATURDAY" -> vbSabadoHorarios;
            case "SUNDAY" -> vbDomingoHorarios;
            default -> throw new IllegalArgumentException(
                    "Dia da semana inválido: " + diaSemana
            );
        };
    }

    private TextField adicionarTextField() {
        TextField campo = new TextField();
        campo.setPromptText("HH:mm");
        campo.setPrefWidth(70);
        adicionarListener(campo);
        FXUtils.configurarCampoHora(campo);
        return campo;
    }

    private void removerCampoHorariosPorDia(DayOfWeek diaSemana, TextField[] campos) {
        List<TextField[]> lista = camposHorariosPorDia.get(diaSemana);
        lista.remove(campos);
        if (lista.isEmpty()) {
            camposHorariosPorDia.remove(diaSemana);
        }
    }

    @FXML
    private void onBtnAdicionar() {
        Funcionario selecionado = funcionarioListView.getSelecionado();
        if (selecionado != null) {
            habilitarFormulario();
        } else {
            feedback.showWarning("Selecione um funcionário!");
        }
    }

    @FXML
    private void onBtnEditar() {
        Funcionario selecionado = funcionarioListView.getSelecionado();
        if (selecionado != null) {
            habilitarFormulario();
        } else {
            feedback.showWarning("Selecione um funcionário!");
        }
    }

    private void habilitarFormulario() {
        tpFormulario.setDisable(false);
        hbToolbar.setDisable(true);
        lvFuncionarios.setDisable(true);
    }


    @FXML
    private void onBtnSalvar() {
        Funcionario funcionario = funcionarioListView.getSelecionado();
        JornadaTrabalho jornada = obterJornadaTrabalho(funcionario.getId());
        if (jornada.getHorarios() == null) return;
        FeedbackExecutor.executar(feedback, () -> {
            service.salvarTodos(jornada);
            feedback.showSuccess("Jornada de trabalho salva com sucesso!");
            limparFormulario();
            funcionarioListView.limparSelecao();
            desabilitarFormulario();
        });
    }

    @FXML
    private void onBtnCancelar() {
        boolean confirmado = feedback.showConfirmation("descartar", "alterações");

        if (!confirmado) {
            return;
        }
        limparFormulario();
        funcionarioListView.limparSelecao();
        desabilitarFormulario();
    }

    private JornadaTrabalho obterJornadaTrabalho(Long funcionarioId) {
        Map<DayOfWeek, HorarioTrabalho> horariosPorDia = new EnumMap<>(DayOfWeek.class);
        Map<DayOfWeek, List<PeriodoHorario>> periodosPorDia = obterPeriodosPorDia();
        List<HorarioTrabalho> horarios = new ArrayList<>();
        for (Map.Entry<DayOfWeek, List<PeriodoHorario>> entry : periodosPorDia.entrySet()) {
            for (DayOfWeek dia : periodosPorDia.keySet()) {
                HorarioTrabalho horario = new HorarioTrabalho(null, null, dia, null, entry.getValue());
                horarios.add(horario);
            }
        }
        return new JornadaTrabalho(
                null,
                funcionarioId,
                dpDataInicio.getValue(),
                dpDataFim.getValue(),
                null,
                null,
                horarios
                );
    }

    private Map<DayOfWeek, List<PeriodoHorario>> obterPeriodosPorDia() {
        Map<DayOfWeek, List<PeriodoHorario>> periodosPorDia = new EnumMap<>(DayOfWeek.class);

        for (Map.Entry<DayOfWeek, List<TextField[]>> entry : camposHorariosPorDia.entrySet()) {
            DayOfWeek dia = entry.getKey();
            List<PeriodoHorario> periodos = new ArrayList<>();
            for (TextField[] campo : entry.getValue()) {
                LocalTime entrada = toLocalTimeOrNull(campo[0]);
                LocalTime saida = toLocalTimeOrNull(campo[1]);

                if ((campo[0].getText() != null && !campo[0].getText().isBlank() && entrada == null) ||
                        (campo[1].getText() != null && !campo[1].getText().isBlank() && saida == null)) {
                    return null;
                }
                int ordem = periodos.size() + 1;
                periodos.add(new PeriodoHorario(null, null, ordem, entrada, saida));
            }
            periodosPorDia.put(dia, periodos);
        }
        return periodosPorDia;
    }

    // TODO transformar em método utilitário
    private LocalTime toLocalTimeOrNull(TextField campo) {
        String texto = campo.getText();

        if (texto == null || texto.isBlank()) {
            return null;
        }

        try {
            return LocalTime.parse(texto);
        } catch (DateTimeParseException e) {
            feedback.showWarning("Formato de hora inválido: " + texto);
            return null;
        }
    }

}
