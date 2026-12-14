package com.jeffersongomes.gestaoponto.controller;

import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.model.HorarioTrabalho;
import com.jeffersongomes.gestaoponto.model.JornadaTrabalho;
import com.jeffersongomes.gestaoponto.model.PeriodoHorario;
import com.jeffersongomes.gestaoponto.service.FuncionarioService;
import com.jeffersongomes.gestaoponto.service.JornadaTrabalhoService;
import com.jeffersongomes.gestaoponto.ui.Icons;
import com.jeffersongomes.gestaoponto.ui.component.FuncionarioListView;
import com.jeffersongomes.gestaoponto.ui.feedback.FeedbackExecutor;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JornadaTrabalhoController {

    @FXML
    private Button btnAdicionar, btnEditar, btnAdicionarJornada, btnSalvarJornadas;
    @FXML
    private DatePicker dpDataInicio, dpDataFim;
    @FXML
    private HBox hbToolbar;
    @FXML
    private Label lblNumero;
    @FXML
    private ListView<Funcionario> lvFuncionarios;
    @FXML
    private TitledPane tpFormulario;
    @FXML
    private VBox vbJornadas, vbJornada;

    private final UIFeedback feedback;
    private final JornadaTrabalhoService service;
    private FuncionarioService funcionarioService;
    private FuncionarioListView funcionarioListView;
    private final List<HorarioTrabalhoController> horarioTrabalhoControllers = new ArrayList<>();
    private final ObservableList<JornadaTrabalho> jornadasObservableList = FXCollections.observableArrayList();


    public JornadaTrabalhoController(UIFeedback feedback, JornadaTrabalhoService service, FuncionarioService funcionarioService) {
        this.feedback = feedback;
        this.service = service;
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
        btnSalvarJornadas.setGraphic(Icons.iconSave());
        btnAdicionarJornada.setGraphic(Icons.iconAdd());
        btnSalvarJornadas.setGraphic(Icons.iconSave());    }

    private void configurarListView() {
        funcionarioListView = new FuncionarioListView(lvFuncionarios);
        funcionarioListView.carregarFuncionarios(funcionarioService.buscarTodos());
        funcionarioListView.setOnFuncionarioSelecionado(f -> {
            limparFormulario();
            if (f != null) {
                carregarJornadas(f.getId());
//                configurarCargaHorariaListener();
//                atualizarCargaHoraria();
            }
        });
    }

    private void limparFormulario() {
//        for (DayOfWeek diaSemana : camposHorariosPorDia.keySet()) {
//            obterContainerDia(diaSemana.toString()).getChildren().clear();
//        }
//        camposHorariosPorDia.clear();
    }

    private void carregarJornadas(Long funcionarioId) {
        try {
            List<JornadaTrabalho> jornadas = service.buscarPorFuncionario(funcionarioId);

            for (JornadaTrabalho jornada : jornadas) {
                vbJornada.setVisible(true);
                vbJornada.setManaged(true);

                dpDataInicio.setValue(jornada.getDataInicio());
                dpDataFim.setValue(jornada.getDataFim());
                for (HorarioTrabalho horario : jornada.getHorarios()) {
                    HorarioTrabalhoController controller = adicionarHorarioTrabalhoController(horario.getId(), jornada);
                    if (controller != null) {
                        controller.preencherFormulario(horario);
                    }
                }
                jornadasObservableList.add(jornada);
                atualizarNumeracao();
            }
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

    @FXML
    private void onBtnAdicionarJornada() {
        Funcionario selecionado = funcionarioListView.getSelecionado();
        if (selecionado == null) {
            feedback.showWarning("Selecione um funcionário!");
            return;
        }

        vbJornada.setVisible(true);
        vbJornada.setManaged(true);

        adicionarHorarioTrabalhoController(selecionado.getId(), null);
    }


    private void desabilitarFormulario() {
        tpFormulario.setDisable(true);
        hbToolbar.setDisable(false);
        lvFuncionarios.setDisable(false);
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
    private void onBtnSalvarJornadas() {
        Funcionario funcionario = funcionarioListView.getSelecionado();
        if (funcionario == null) {
            feedback.showWarning("Selecione um funcionário!");
            return;
        }
        if (jornadasObservableList.isEmpty()) {
            feedback.showWarning("Não há jornadas para salvar!");
            return;
        }
        for (JornadaTrabalho jornada : jornadasObservableList) {
            if (jornada.getHorarios() == null) return;
            System.out.println(jornada);
            FeedbackExecutor.executar(feedback, () -> {
                service.salvarTodos(jornada);
                limparFormulario();
                funcionarioListView.limparSelecao();
                desabilitarFormulario();
            });
        }
        feedback.showSuccess("Jornadas de trabalho salvas com sucesso!");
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

//    private Funcionario montarFuncionario(Long id) {
//        return new Funcionario(
//                id,
//                tfCpf.getText(),
//                tfNome.getText(),
//                tfNomeSocial.getText(),
//                dpDataNascimento.getValue(),
//                tfIdPonto.getText()
//        );
//    }

//    private List<JornadaTrabalho> obterJornadasTrabalho(Long funcionarioId) {
//
//    }


//    private JornadaTrabalho obterJornadaTrabalho(Long funcionarioId) {
//        Map<DayOfWeek, HorarioTrabalho> horariosPorDia = new EnumMap<>(DayOfWeek.class);
//        Map<DayOfWeek, List<PeriodoHorario>> periodosPorDia = obterPeriodosPorDia();
//        List<HorarioTrabalho> horarios = new ArrayList<>();
//        for (Map.Entry<DayOfWeek, List<PeriodoHorario>> entry : periodosPorDia.entrySet()) {
//            for (DayOfWeek dia : periodosPorDia.keySet()) {
//                HorarioTrabalho horario = new HorarioTrabalho(null, null, dia, null, entry.getValue());
//                horarios.add(horario);
//            }
//        }
//        return new JornadaTrabalho(
//                null,
//                funcionarioId,
//                dpDataInicio.getValue(),
//                dpDataFim.getValue(),
//                null,
//                null,
//                horarios
//        );
//    }

    private HorarioTrabalhoController adicionarHorarioTrabalhoController(Long horarioTrabalhoId, JornadaTrabalho jornada) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/jeffersongomes/gestaoponto/view/horario-trabalho.fxml")
            );
            loader.setControllerFactory(clazz -> {
                if (clazz == HorarioTrabalhoController.class) {
                    return new HorarioTrabalhoController(feedback, horarioTrabalhoId, jornada);
                }
                throw new IllegalArgumentException(
                        "Controller não suportado: " + clazz
                );
            });
            Parent view = loader.load();
            HorarioTrabalhoController controller = loader.getController();
            controller.setOnRemover(() -> removerHorarioTrabalhoController(controller));
            horarioTrabalhoControllers.add(controller);
            vbJornadas.getChildren().add(view);
            return controller;
        } catch (IOException e) {
            e.printStackTrace();
            feedback.showError("Não foi possível adicionar o vínculo de cargo.");
            return null;
        }
    }

    private void atualizarNumeracao() {
        for (int i = 0; i < jornadasObservableList.size(); i++) {
            setNumero(i + 1);
        }
    }

    public void setNumero(int numero) {
        lblNumero.setText("Jornada #" + numero);
    }

    private void removerHorarioTrabalhoController(HorarioTrabalhoController controller) {
        int index = horarioTrabalhoControllers.indexOf(controller);

        if (index >= 0) {
            horarioTrabalhoControllers.remove(index);
            vbJornadas.getChildren().remove(index);
            atualizarNumeracao();
        }
    }

    @FXML
    private void onBtnRemover() {

    }

}