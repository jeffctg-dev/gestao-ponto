package com.jeffersongomes.gestaoponto.config;

import com.jeffersongomes.gestaoponto.PrincipalController;
import com.jeffersongomes.gestaoponto.features.calendario.*;
import com.jeffersongomes.gestaoponto.features.fechamento.*;
import com.jeffersongomes.gestaoponto.features.folha.*;
import com.jeffersongomes.gestaoponto.features.jornada.*;
import com.jeffersongomes.gestaoponto.features.ponto.*;
import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.features.funcionario.*;
import com.jeffersongomes.gestaoponto.report.pdf.ExportadorEspelhoPonto;
import com.jeffersongomes.gestaoponto.shared.ui.feedback.JavaFXFeedback;
import com.jeffersongomes.gestaoponto.shared.ui.feedback.UIFeedback;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class AppContainer {

    // -------------------- Conexão --------------------
    private final DatabaseConnection databaseConnection;

    // -------------------- DAOs --------------------
    private final CargoDAO  cargoDAO;
    private final FuncaoDAO funcaoDAO;
    private final FuncionarioDAO funcionarioDAO;
    private final VinculoFuncaoDAO vinculoFuncaoDAO;
    private final VinculoCargoDAO vinculoCargoDAO;
    private final PeriodoHorarioDAO periodoHorarioDAO;
    private final HorarioTrabalhoDAO horarioTrabalhoDAO;
    private final JornadaTrabalhoDAO jornadaTrabalhoDAO;
    private final DataEspecialDAO dataEspecialDAO;
    private final MarcacaoPontoDAO marcacaoPontoDAO;
    private final AjustePontoDAO ajustePontoDAO;
    private final AusenciaDAO ausenciaDAO;
    private final FolhaPontoDAO folhaPontoDAO;
    private final FechamentoPontoDAO fechamentoPontoDAO;

    // -------------------- Validators --------------------
    private final Validator<Funcionario> funcionarioValidator;
    private final Validator<VinculoFuncao> vinculoFuncaoValidator;
    private final Validator<VinculoCargo> vinculoCargoValidator;
    private final Validator<Cargo> cargoValidator;
    private final Validator<Funcao> funcaoValidator;
    private final Validator<HorarioTrabalho> horarioTrabalhoValidator;
    private final Validator<JornadaTrabalho> jornadaTrabalhoValidator;
    private final Validator<DataEspecial> dataEspecialValidator;
    private final Validator<AjustePonto> ajustePontoValidator;
    private final Validator<Ausencia> ausenciaValidator;
    private final Validator<FolhaPonto> folhaPontoValidator;
    private final Validator<FechamentoPonto> fechamentoPontoValidator;

    // -------------------- Services --------------------
    private final FuncionarioService funcionarioService;
    private final CargoService cargoService;
    private final FuncaoService funcaoService;
    private final HorarioTrabalhoService horarioTrabalhoService;
    private final JornadaTrabalhoService jornadaTrabalhoService;
    private final DataEspecialService dataEspecialService;
    private final MarcacaoPontoService marcacaoPontoService;
    private final AjustePontoService ajustePontoService;
    private final AusenciaService ausenciaService;
    private final VinculoFuncaoService vinculoFuncaoService;
    private final VinculoCargoService vinculoCargoService;
    private final FolhaPontoService folhaPontoService;
    private final FechamentoPontoService fechamentoPontoService;

    // -------------------- Exportador --------------------
    private final ExportadorEspelhoPonto exportadorEspelhoPonto;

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
        this.vinculoFuncaoDAO = new VinculoFuncaoDAO(databaseConnection);
        this.vinculoCargoDAO = new VinculoCargoDAO(databaseConnection, vinculoFuncaoDAO);
        this.periodoHorarioDAO = new PeriodoHorarioDAO(databaseConnection);
        this.horarioTrabalhoDAO = new HorarioTrabalhoDAO(databaseConnection, periodoHorarioDAO);
        this.jornadaTrabalhoDAO = new JornadaTrabalhoDAO(databaseConnection, horarioTrabalhoDAO);
        this.dataEspecialDAO = new DataEspecialDAO(databaseConnection);
        this.marcacaoPontoDAO = new MarcacaoPontoDAO(databaseConnection);
        this.ajustePontoDAO = new AjustePontoDAO(databaseConnection);
        this.ausenciaDAO = new AusenciaDAO(databaseConnection);
        this.folhaPontoDAO = new FolhaPontoDAO(databaseConnection);
        this.fechamentoPontoDAO = new FechamentoPontoDAO(databaseConnection);

        // Validators
        this.funcionarioValidator = new FuncionarioValidator();
        this.cargoValidator = new CargoValidator();
        this.funcaoValidator = new FuncaoValidator();
        this.horarioTrabalhoValidator = new HorarioTrabalhoValidator();
        this.jornadaTrabalhoValidator = new JornadaTrabalhoValidator();
        this.dataEspecialValidator = new DataEspecialValidator();
        this.ajustePontoValidator = new AjustePontoValidator();
        this.ausenciaValidator = new AusenciaValidator();
        this.vinculoCargoValidator = new VinculoCargoValidator();
        this.vinculoFuncaoValidator = new VinculoFuncaoValidator();
        this.folhaPontoValidator = new FolhaPontoValidator();
        this.fechamentoPontoValidator = new FechamentoPontoValidator();

        // Services
        this.funcionarioService = new FuncionarioService(funcionarioDAO, funcionarioValidator);
        this.vinculoCargoService = new VinculoCargoService(vinculoCargoDAO, vinculoCargoValidator);
        this.vinculoFuncaoService = new VinculoFuncaoService(vinculoFuncaoDAO, vinculoFuncaoValidator);
        this.cargoService = new CargoService(cargoDAO, cargoValidator);
        this.funcaoService = new FuncaoService(funcaoDAO, funcaoValidator);
        this.horarioTrabalhoService = new HorarioTrabalhoService(horarioTrabalhoDAO, horarioTrabalhoValidator);
        this.jornadaTrabalhoService = new JornadaTrabalhoService(jornadaTrabalhoDAO, jornadaTrabalhoValidator);
        this.dataEspecialService = new DataEspecialService(dataEspecialDAO, dataEspecialValidator);
        this.marcacaoPontoService = new MarcacaoPontoService(marcacaoPontoDAO);
        this.ajustePontoService = new AjustePontoService(ajustePontoDAO, ajustePontoValidator);
        this.ausenciaService = new AusenciaService(ausenciaDAO, ausenciaValidator);
        this.folhaPontoService = new FolhaPontoService(folhaPontoDAO, folhaPontoValidator, funcionarioService, jornadaTrabalhoService, ajustePontoService, marcacaoPontoService);
        this.fechamentoPontoService = new FechamentoPontoService(fechamentoPontoDAO, fechamentoPontoValidator, folhaPontoService);

        // Exportador
        this.exportadorEspelhoPonto = new ExportadorEspelhoPonto();

        // UI
        this.feedback = new JavaFXFeedback();
    }

    // -------------------- Factory de Controllers --------------------
    public PrincipalController createMainController() {
        return new PrincipalController(this, feedback, marcacaoPontoService);
    }

    public FuncionarioController createFuncionarioController() {
        return new FuncionarioController(feedback, funcionarioService, cargoService, funcaoService, vinculoCargoService, vinculoFuncaoService);
    }

    public JornadaTrabalhoController createJornadaTrabalhoController() {
        return new JornadaTrabalhoController(feedback, jornadaTrabalhoService, funcionarioService);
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

    public FechamentoPontoController createFechamentoPontoController() {
        return new FechamentoPontoController(folhaPontoService);
    }

    public FolhaPontoController createFolhaPontoController() {
        return new FolhaPontoController(folhaPontoService, exportadorEspelhoPonto);
    }

    public Object createController(Class<?> controllerClass) {
        if (controllerClass == PrincipalController.class) return createMainController();
        if (controllerClass == FuncionarioController.class) return createFuncionarioController();
        if (controllerClass == JornadaTrabalhoController.class) return createJornadaTrabalhoController();
        if (controllerClass == DataEspecialController.class) return createDataEspecialController();
        if (controllerClass == AjustePontoController.class) return createAjustePontpoController();
        if (controllerClass == AusenciaController.class) return createAusenciaController();
        if (controllerClass == FechamentoPontoController.class) return createFechamentoPontoController();
        if (controllerClass == FolhaPontoController.class) return createFolhaPontoController();

        try {
            return controllerClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Não foi possível criar controller: " + controllerClass.getName(), e);
        }
    }

}
