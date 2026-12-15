package com.jeffersongomes.gestaoponto.features.folha;

import com.jeffersongomes.gestaoponto.features.funcionario.FuncionarioFechamentoDTO;
import com.jeffersongomes.gestaoponto.shared.database.AbstractDAO;
import com.jeffersongomes.gestaoponto.features.jornada.HorarioTrabalho;
import com.jeffersongomes.gestaoponto.features.jornada.JornadaTrabalho;
import com.jeffersongomes.gestaoponto.features.ponto.AjustePonto;
import com.jeffersongomes.gestaoponto.features.ponto.AjustePontoService;
import com.jeffersongomes.gestaoponto.features.ponto.MarcacaoPonto;
import com.jeffersongomes.gestaoponto.shared.service.BaseService;
import com.jeffersongomes.gestaoponto.features.funcionario.FuncionarioService;
import com.jeffersongomes.gestaoponto.features.jornada.JornadaTrabalhoService;
import com.jeffersongomes.gestaoponto.features.ponto.MarcacaoPontoService;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class FolhaPontoService extends BaseService<FolhaPonto> {

    private final FuncionarioService funcionarioService;
    private final JornadaTrabalhoService jornadaTrabalhoService;
    private final AjustePontoService ajustePontoService;
    private final MarcacaoPontoService marcacaoPontoService;

    public FolhaPontoService(AbstractDAO<FolhaPonto> dao, Validator<FolhaPonto> validator, FuncionarioService funcionarioService, JornadaTrabalhoService jornadaTrabalhoService, AjustePontoService ajustePontoService, MarcacaoPontoService marcacaoPontoService) {
        super(dao, validator);
        this.funcionarioService = funcionarioService;
        this.jornadaTrabalhoService = jornadaTrabalhoService;
        this.ajustePontoService = ajustePontoService;
        this.marcacaoPontoService = marcacaoPontoService;
    }


    public  List<FolhaPonto> montarFolhas(YearMonth competencia) {
        List<FolhaPonto> folhas = new ArrayList<>();

        List<FuncionarioFechamentoDTO> funcionarios =
                funcionarioService.buscarTodosPorPeriodo(competencia);

        for (FuncionarioFechamentoDTO funcionario : funcionarios) {

//            System.out.println("\n==================================");
//            System.out.println("FUNCIONÁRIO: " + funcionario.nome());
//            System.out.println("==================================");

            // 1. Buscar jornadas do funcionário
            List<JornadaTrabalho> jornadas =
                    jornadaTrabalhoService.buscarPorFuncionarioEPeriodo(
                            funcionario.funcionarioId(),
                            competencia
                    );

//            System.out.println("JORNADAS:");
//            System.out.println(jornadas);

            // 2. Buscar marcações do funcionário
            List<MarcacaoPonto> marcacoes =
                    marcacaoPontoService.buscarPorIdPontoEPeriodo(
                            funcionario.idPonto(),
                            competencia
                    );

//            System.out.println("MARCAÇÕES:");
//            System.out.println(marcacoes);

            // 3. Buscar ajustes do funcionário
            List<AjustePonto> ajustes =
                    ajustePontoService.buscarPorFuncionarioECompetencia(
                            funcionario.funcionarioId(),
                            competencia
                    );

//            System.out.println("AJUSTES:");
//            System.out.println(ajustes);
            List<DiaFolhaPontoDTO> dadosDiarios = montarDiasFolha(competencia, funcionario, jornadas, marcacoes, ajustes);

            FolhaPonto folha = new FolhaPonto(
                    null,
                    funcionario.funcionarioId(),
                    funcionario.nome(),
                    funcionario.nomeSocial(),
                    funcionario.cargoAtual(),
                    funcionario.dataEntradaCargo(),
                    funcionario.dataSaidaCargo(),
                    funcionario.funcaoAtual(),
                    competencia,
                    dadosDiarios,
                    1,
                    1,
                    1,
                    1,
                    1
            );

            folhas.add(folha);

        }

        return  folhas;
    }

    private List<DiaFolhaPontoDTO> montarDiasFolha(
            YearMonth periodo,
            FuncionarioFechamentoDTO funcionario,
            List<JornadaTrabalho> jornadas,
            List<MarcacaoPonto> marcacoes,
            List<AjustePonto> ajustes) {

        List<DiaFolhaPontoDTO> dias = new ArrayList<>();

        Map<LocalDate, VinculoDiaDTO> vinculosPorData =
                funcionario.dias().stream()
                        .collect(Collectors.toMap(
                                VinculoDiaDTO::data,
                                Function.identity()
                        ));

        for (LocalDate data = periodo.atDay(1);
             !data.isAfter(periodo.atEndOfMonth());
             data = data.plusDays(1)) {

            final LocalDate dataAtual = data;

            VinculoDiaDTO vinculo = vinculosPorData.get(dataAtual);

            JornadaTrabalho jornada = jornadas.stream()
                    .filter(j -> !dataAtual.isBefore(j.getDataInicio()))
                    .filter(j -> j.getDataFim() == null
                            || !dataAtual.isAfter(j.getDataFim()))
                    .findFirst()
                    .orElse(null);

            HorarioTrabalho horario = jornada == null
                    ? null
                    : jornada.getHorarios().stream()
                    .filter(h -> h.getDiaSemana() == dataAtual.getDayOfWeek())
                    .findFirst()
                    .orElse(null);

            List<PeriodoHorarioFolhaDTO> horariosPrevistos =
                    horario == null
                            ? List.of()
                            : horario.getPeriodos().stream()
                            .map(p -> new PeriodoHorarioFolhaDTO(
                                    p.getEntrada(),
                                    p.getSaida()
                            ))
                            .toList();

            // A associação das marcações e a aplicação dos ajustes
            // serão implementadas na próxima etapa.

            List<LocalTime> marcacoesDoDia = buscarMarcacoesValidas(
                    dataAtual,
                    marcacoes,
                    ajustes
            );

            int horasPrevistas = calcularHorasPrevistas(horariosPrevistos);

            int horasTrabalhadas = calcularHorasTrabalhadas(marcacoesDoDia);

            int horasAbonadas = 0;

            FolhaPonto.SituacaoDia situacao = determinarSituacao(marcacoesDoDia);

            int horasExcedentes = 0;
            int horasDevidas = 0;

            if (situacao == FolhaPonto.SituacaoDia.NORMAL) {

                horasExcedentes = calcularHorasExcedentes(
                        horasPrevistas,
                        horasTrabalhadas
                );

                horasDevidas = calcularHorasDevidas(
                        horasPrevistas,
                        horasTrabalhadas,
                        horasAbonadas
                );
            }

            dias.add(new DiaFolhaPontoDTO(
                    data,
                    data.getDayOfWeek(),
                    vinculo == null ? null : vinculo.vinculoCargoId(),
                    vinculo == null ? null : vinculo.vinculoFuncaoId(),
                    vinculo == null ? null : vinculo.matricula(),
                    vinculo == null ? null : vinculo.regimeContratacao(),
                    vinculo == null ? null : vinculo.cargo(),
                    vinculo == null ? null : vinculo.funcao(),
                    horariosPrevistos,
                    marcacoesDoDia,
                    horasPrevistas,
                    horasTrabalhadas,
                    horasExcedentes,
                    horasAbonadas,
                    horasDevidas,
                    situacao
            ));


        }

        return dias;
    }

    private List<LocalTime> buscarMarcacoesValidas(
            LocalDate data,
            List<MarcacaoPonto> marcacoes,
            List<AjustePonto> ajustes) {

        Set<Long> idsDesconsiderados = ajustes.stream()
                .filter(a -> a.getData().equals(data))
                .filter(a -> a.getOperacao() == AjustePonto.Operacao.DESCONSIDERACAO)
                .map(AjustePonto::getMarcacaoPontoId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<LocalTime> resultado = new ArrayList<>();

        // Adiciona as marcações originais que não foram desconsideradas.
        marcacoes.stream()
                .filter(m -> m.getDataHora().toLocalDate().equals(data))
                .filter(m -> !idsDesconsiderados.contains(m.getId()))
                .map(MarcacaoPonto::getHora)
                .forEach(resultado::add);

        // Adiciona as marcações incluídas por ajustes.
        ajustes.stream()
                .filter(a -> a.getData().equals(data))
                .filter(a -> a.getOperacao() == AjustePonto.Operacao.INCLUSAO)
                .map(AjustePonto::getHora)
                .forEach(resultado::add);

        // Ordena os horários cronologicamente.
        resultado.sort(Comparator.naturalOrder());

        return resultado;
    }

    private int calcularHorasPrevistas(
            List<PeriodoHorarioFolhaDTO> horariosPrevistos) {

        return horariosPrevistos.stream()
                .mapToInt(periodo ->
                        (int) Duration.between(
                                periodo.entrada(),
                                periodo.saida()
                        ).toMinutes()
                )
                .sum();
    }

    private int calcularHorasTrabalhadas(List<LocalTime> marcacoes) {

        int totalMinutos = 0;

        for (int i = 0; i + 1 < marcacoes.size(); i += 2) {

            LocalTime entrada = marcacoes.get(i);
            LocalTime saida = marcacoes.get(i + 1);

            totalMinutos += Duration.between(
                    entrada,
                    saida
            ).toMinutes();
        }

        return totalMinutos;
    }

    private int calcularHorasExcedentes(
            int horasPrevistas,
            int horasTrabalhadas) {

        return Math.max(0, horasTrabalhadas - horasPrevistas);
    }

    private int calcularHorasDevidas(
            int horasPrevistas,
            int horasTrabalhadas,
            int horasAbonadas) {

        return Math.max(
                0,
                horasPrevistas - horasTrabalhadas - horasAbonadas
        );
    }

    private FolhaPonto.SituacaoDia determinarSituacao(List<LocalTime> marcacoes) {
        return marcacoes.size() % 2 == 0
                ? FolhaPonto.SituacaoDia.NORMAL
                : FolhaPonto.SituacaoDia.PENDENTE;
    }

}



