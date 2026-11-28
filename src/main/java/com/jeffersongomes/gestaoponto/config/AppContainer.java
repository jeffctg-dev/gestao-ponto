package com.jeffersongomes.gestaoponto.config;

import com.jeffersongomes.gestaoponto.controller.FuncionarioController;
import com.jeffersongomes.gestaoponto.controller.MainController;
import com.jeffersongomes.gestaoponto.dao.CargoDAO;
import com.jeffersongomes.gestaoponto.dao.FuncaoDAO;
import com.jeffersongomes.gestaoponto.dao.FuncionarioDAO;
import com.jeffersongomes.gestaoponto.model.Cargo;
import com.jeffersongomes.gestaoponto.model.Funcao;
import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.service.CargoService;
import com.jeffersongomes.gestaoponto.service.FuncaoService;
import com.jeffersongomes.gestaoponto.service.FuncionarioService;
import com.jeffersongomes.gestaoponto.ui.feedback.JavaFXFeedback;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.validator.CargoValidator;
import com.jeffersongomes.gestaoponto.validator.FuncaoValidator;
import com.jeffersongomes.gestaoponto.validator.FuncionarioValidator;
import com.jeffersongomes.gestaoponto.validator.Validator;

public class AppContainer {

    // -------------------- Conexão --------------------
    private final DatabaseConnection databaseConnection;

    // -------------------- DAOs --------------------
    private final CargoDAO  cargoDAO;
    private final FuncaoDAO funcaoDAO;
    private final FuncionarioDAO funcionarioDAO;

    // -------------------- Validators --------------------
    private final Validator<Cargo> cargoValidator;
    private final Validator<Funcao> funcaoValidator;
    private final Validator<Funcionario> funcionarioValidator;

    // -------------------- Services --------------------
    private final CargoService cargoService;
    private final FuncaoService funcaoService;
    private final FuncionarioService funcionarioService;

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

        // Validators
        this.cargoValidator = new CargoValidator();
        this.funcaoValidator = new FuncaoValidator();
        this.funcionarioValidator = new FuncionarioValidator();

        // Services
        this.cargoService = new CargoService(cargoDAO, cargoValidator);
        this.funcaoService = new FuncaoService(funcaoDAO, funcaoValidator);
        this.funcionarioService = new FuncionarioService(funcionarioDAO, funcionarioValidator);

        // UI
        this.feedback = new JavaFXFeedback();
    }

    // -------------------- Factory de Controllers --------------------
    public FuncionarioController createFuncionarioController() {
        return new FuncionarioController(feedback, funcionarioService, cargoService, funcaoService);
    }

    public MainController createMainController() {
        return new MainController(this);
    }



    public Object createController(Class<?> controllerClass) {
        if (controllerClass == FuncionarioController.class) return createFuncionarioController();
        if (controllerClass == MainController.class) return createMainController();
        try {
            return controllerClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Não foi possível criar controller: " + controllerClass.getName(), e);
        }
    }
}
