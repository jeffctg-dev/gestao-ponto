package com.jeffersongomes.gestaoponto.config;

import com.jeffersongomes.gestaoponto.controller.FuncionarioController;
import com.jeffersongomes.gestaoponto.controller.HorarioTrabalhoController;
import com.jeffersongomes.gestaoponto.controller.MainController;
import com.jeffersongomes.gestaoponto.dao.*;
import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.model.*;
import com.jeffersongomes.gestaoponto.service.CargoService;
import com.jeffersongomes.gestaoponto.service.FuncaoService;
import com.jeffersongomes.gestaoponto.service.FuncionarioService;
import com.jeffersongomes.gestaoponto.service.HorarioTrabalhoService;
import com.jeffersongomes.gestaoponto.ui.feedback.JavaFXFeedback;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.validator.*;

public class AppContainer {

    // -------------------- Conexão --------------------
    private final DatabaseConnection databaseConnection;

    // -------------------- DAOs --------------------
    private final CargoDAO  cargoDAO;
    private final FuncaoDAO funcaoDAO;
    private final FuncionarioDAO funcionarioDAO;
    private final HorarioTrabalhoDAO horarioTrabalhoDAO;
    private final PeriodoHorarioDAO periodoHorarioDAO;

    // -------------------- Validators --------------------
    private final Validator<Cargo> cargoValidator;
    private final Validator<Funcao> funcaoValidator;
    private final Validator<Funcionario> funcionarioValidator;
    private final Validator<HorarioTrabalho> horarioTrabalhoValidator;

    // -------------------- Services --------------------
    private final CargoService cargoService;
    private final FuncaoService funcaoService;
    private final FuncionarioService funcionarioService;
    private final HorarioTrabalhoService horarioTrabalhoService;

    // -------------------- UI --------------------
    private final UIFeedback feedback;

    // -------------------- Construtor --------------------
    public AppContainer(DatabaseConnection databaseConnection) {
        // Conexão
        this.databaseConnection = databaseConnection;

        // DAOs
        this.cargoDAO = new CargoDAO(databaseConnection);
        this.funcaoDAO = new FuncaoDAO(databaseConnection);
        this.funcionarioDAO = new FuncionarioDAO(databaseConnection);
        this.periodoHorarioDAO = new PeriodoHorarioDAO(databaseConnection);
        this.horarioTrabalhoDAO = new HorarioTrabalhoDAO(databaseConnection, periodoHorarioDAO);

        // Validators
        this.cargoValidator = new CargoValidator();
        this.funcaoValidator = new FuncaoValidator();
        this.funcionarioValidator = new FuncionarioValidator();
        this.horarioTrabalhoValidator = new HorarioTrabalhoValidator();

        // Services
        this.cargoService = new CargoService(cargoDAO, cargoValidator);
        this.funcaoService = new FuncaoService(funcaoDAO, funcaoValidator);
        this.funcionarioService = new FuncionarioService(funcionarioDAO, funcionarioValidator);
        this.horarioTrabalhoService = new HorarioTrabalhoService(horarioTrabalhoDAO);

        // UI
        this.feedback = new JavaFXFeedback();
    }

    // -------------------- Factory de Controllers --------------------
    public FuncionarioController createFuncionarioController() {
        return new FuncionarioController(feedback, funcionarioService, cargoService, funcaoService);
    }

    public HorarioTrabalhoController createHorarioTrabalhoController() {
        return new HorarioTrabalhoController(feedback, horarioTrabalhoService, funcionarioService);
    }

    public MainController createMainController() {
        return new MainController(this);
    }

    public Object createController(Class<?> controllerClass) {
        if (controllerClass == FuncionarioController.class) return createFuncionarioController();
        if (controllerClass == HorarioTrabalhoController.class) return createHorarioTrabalhoController();
        if (controllerClass == MainController.class) return createMainController();
        try {
            return controllerClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Não foi possível criar controller: " + controllerClass.getName(), e);
        }
    }
}
