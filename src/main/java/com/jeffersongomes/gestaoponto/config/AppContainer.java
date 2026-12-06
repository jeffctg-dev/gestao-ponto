package com.jeffersongomes.gestaoponto.config;

import com.jeffersongomes.gestaoponto.controller.*;
import com.jeffersongomes.gestaoponto.dao.*;
import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.model.*;
import com.jeffersongomes.gestaoponto.service.*;
import com.jeffersongomes.gestaoponto.ui.feedback.JavaFXFeedback;
import com.jeffersongomes.gestaoponto.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.validator.*;

public class AppContainer {

    // -------------------- Conexão --------------------
    private final DatabaseConnection databaseConnection;

    // -------------------- DAOs --------------------
    private final FuncionarioDAO funcionarioDAO;
    private final CargoDAO  cargoDAO;
    private final FuncaoDAO funcaoDAO;
    private final HorarioTrabalhoDAO horarioTrabalhoDAO;
    private final PeriodoHorarioDAO periodoHorarioDAO;
    private final DataEspecialDAO dataEspecialDAO;
    private final MarcacaoPontoDAO marcacaoPontoDAO;
    private final AjustePontoDAO ajustePontoDAO;
    private final AusenciaDAO ausenciaDAO;

    // -------------------- Validators --------------------
    private final Validator<Funcionario> funcionarioValidator;
    private final Validator<Cargo> cargoValidator;
    private final Validator<Funcao> funcaoValidator;
    private final Validator<HorarioTrabalho> horarioTrabalhoValidator;
    private final Validator<DataEspecial> dataEspecialValidator;
    private final Validator<AjustePonto> ajustePontoValidator;
    private final Validator<Ausencia> ausenciaValidator;

    // -------------------- Services --------------------
    private final FuncionarioService funcionarioService;
    private final CargoService cargoService;
    private final FuncaoService funcaoService;
    private final HorarioTrabalhoService horarioTrabalhoService;
    private final DataEspecialService dataEspecialService;
    private final MarcacaoPontoService marcacaoPontoService;
    private final AjustePontoService ajustePontoService;
    private final AusenciaService ausenciaService;

    // -------------------- UI --------------------
    private final UIFeedback feedback;

    // -------------------- Construtor --------------------
    public AppContainer(DatabaseConnection databaseConnection) {
        // Conexão
        this.databaseConnection = databaseConnection;

        // DAOs
        this.funcionarioDAO = new FuncionarioDAO(databaseConnection);
        this.cargoDAO = new CargoDAO(databaseConnection);
        this.funcaoDAO = new FuncaoDAO(databaseConnection);
        this.periodoHorarioDAO = new PeriodoHorarioDAO(databaseConnection);
        this.horarioTrabalhoDAO = new HorarioTrabalhoDAO(databaseConnection, periodoHorarioDAO);
        this.dataEspecialDAO = new DataEspecialDAO(databaseConnection);
        this.marcacaoPontoDAO = new MarcacaoPontoDAO(databaseConnection);
        this.ajustePontoDAO = new AjustePontoDAO(databaseConnection);
        this.ausenciaDAO = new AusenciaDAO(databaseConnection);

        // Validators
        this.funcionarioValidator = new FuncionarioValidator();
        this.cargoValidator = new CargoValidator();
        this.funcaoValidator = new FuncaoValidator();
        this.horarioTrabalhoValidator = new HorarioTrabalhoValidator();
        this.dataEspecialValidator = new DataEspecialValidator();
        this.ajustePontoValidator = new AjustePontoValidator();
        this.ausenciaValidator = new AusenciaValidator();

        // Services
        this.funcionarioService = new FuncionarioService(funcionarioDAO, funcionarioValidator);
        this.cargoService = new CargoService(cargoDAO, cargoValidator);
        this.funcaoService = new FuncaoService(funcaoDAO, funcaoValidator);
        this.horarioTrabalhoService = new HorarioTrabalhoService(horarioTrabalhoDAO);
        this.dataEspecialService = new DataEspecialService(dataEspecialDAO, dataEspecialValidator);
        this.marcacaoPontoService = new MarcacaoPontoService(marcacaoPontoDAO);
        this.ajustePontoService = new AjustePontoService(ajustePontoDAO, ajustePontoValidator);
        this.ausenciaService = new AusenciaService(ausenciaDAO, ausenciaValidator);

        // UI
        this.feedback = new JavaFXFeedback();
    }

    // -------------------- Factory de Controllers --------------------
    public MainController createMainController() {
        return new MainController(this, feedback, marcacaoPontoService);
    }

    public FuncionarioController createFuncionarioController() {
        return new FuncionarioController(feedback, funcionarioService, cargoService, funcaoService);
    }

    public HorarioTrabalhoController createHorarioTrabalhoController() {
        return new HorarioTrabalhoController(feedback, horarioTrabalhoService, funcionarioService);
    }

    public DataEspecialController createDataEspecialController() {
        return new DataEspecialController(feedback, dataEspecialService);
    }

    public AjustePontoController createAjustePontpoController() {
        return new AjustePontoController(feedback, ajustePontoService, funcionarioService, marcacaoPontoService);
    }

    public AusenciaController createAusenciaController() {
        return new AusenciaController(feedback, ausenciaService, funcionarioService);
    }

    public Object createController(Class<?> controllerClass) {
        if (controllerClass == MainController.class) return createMainController();
        if (controllerClass == FuncionarioController.class) return createFuncionarioController();
        if (controllerClass == HorarioTrabalhoController.class) return createHorarioTrabalhoController();
        if (controllerClass == DataEspecialController.class) return createDataEspecialController();
        if (controllerClass == AjustePontoController.class) return createAjustePontpoController();
        if (controllerClass == AusenciaController.class) return createAusenciaController();


        try {
            return controllerClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Não foi possível criar controller: " + controllerClass.getName(), e);
        }
    }

}
