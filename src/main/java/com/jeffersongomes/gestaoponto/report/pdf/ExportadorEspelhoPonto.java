package com.jeffersongomes.gestaoponto.report.pdf;

import com.jeffersongomes.gestaoponto.features.folha.DiaFolhaPontoDTO;
import com.jeffersongomes.gestaoponto.features.folha.PeriodoHorarioFolhaDTO;
import com.jeffersongomes.gestaoponto.features.folha.FolhaPonto;
import com.jeffersongomes.gestaoponto.report.ExportadorRelatorio;
import com.jeffersongomes.gestaoponto.report.pdf.component.CabecalhoRelatorioPdf;
import com.jeffersongomes.gestaoponto.report.pdf.component.EspelhoPontoTabelaPdf;
import com.jeffersongomes.gestaoponto.report.pdf.component.IdentificacaoFuncionarioPdf;
import com.jeffersongomes.gestaoponto.report.pdf.component.TituloPdf;
import com.jeffersongomes.gestaoponto.shared.util.FormatadorJornada;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ExportadorEspelhoPonto
        implements ExportadorRelatorio<FolhaPonto> {

    @Override
    public void exportar(
            FolhaPonto folha,
            OutputStream destino
    ) throws IOException {

        Objects.requireNonNull(folha, "A folha de ponto não pode ser nula.");
        Objects.requireNonNull(destino, "O destino não pode ser nulo.");

        Document documento = DocumentoPdfFactory.criar();

        try {
            PdfWriter.getInstance(documento, destino);
            documento.open();

            adicionarEspelho(documento, folha);

        } catch (DocumentException e) {
            throw new IOException(
                    "Não foi possível gerar o espelho de ponto.",
                    e
            );
        } finally {
            if (documento.isOpen()) {
                documento.close();
            }
        }
    }

    public void exportarTodos(
            List<FolhaPonto> folhas,
            OutputStream destino
    ) throws IOException {

        Objects.requireNonNull(folhas, "A lista de folhas não pode ser nula.");
        Objects.requireNonNull(destino, "O destino não pode ser nulo.");

        Document documento = DocumentoPdfFactory.criar();

        try {
            PdfWriter.getInstance(documento, destino);
            documento.open();

            for (int i = 0; i < folhas.size(); i++) {

                if (i > 0) {
                    documento.newPage();
                }

                adicionarEspelho(documento, folhas.get(i));
            }

        } catch (DocumentException e) {
            throw new IOException(
                    "Não foi possível gerar os espelhos de ponto.",
                    e
            );
        } finally {
            if (documento.isOpen()) {
                documento.close();
            }
        }
    }

    private void adicionarEspelho(
            Document documento,
            FolhaPonto folha
    ) throws DocumentException {

        documento.add(CabecalhoRelatorioPdf.criar(
                "NOME DA EMPRESA",
                "00.000.000/0000-00",
                "LOGRADOURO",
                "0",
                "BAIRRO",
                "MUNICÍPIO",
                "UF",
                folha.getCompetencia()
        ));

        Paragraph titulo = TituloPdf.criarPrincipal("ESPELHO DE PONTO");

        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingBefore(10f);
        titulo.setSpacingAfter(10f);

        documento.add(titulo);

        Map<DayOfWeek, List<PeriodoHorarioFolhaDTO>> horarios = new EnumMap<>(DayOfWeek.class);
        for (DiaFolhaPontoDTO dto : folha.getDadosDiarios()) {
//            System.out.println(dto.diaSemana().toString());
            horarios.put(dto.diaSemana(), dto.horariosPrevistos());
        }

        List<String> jornada = FormatadorJornada.formatar(
                folha.getDadosDiarios()
        );

//        List<String> jornada =List.of(
//                "Segunda-feira:" + horarios.get(DayOfWeek.MONDAY).getFirst() +,
//                "Segunda: 08:00 · 12:00 · 14:00 · 18:00",
//                "Terça: 08:00 · 12:00 · 14:00 · 18:00",
//                "Quarta: 08:00 · 12:00 · 14:00 · 18:00",
//                "Quinta: 08:00 · 12:00 · 14:00 · 18:00",
//                "Sexta: 08:00 · 12:00 · 14:00 · 18:00",
//                "Sábado: —",
//                "Domingo: —"
//        );


        documento.add(IdentificacaoFuncionarioPdf.criar(
                folha.getNomeFuncionario(),
                folha.getNomeSocial(),
                "folha.getMatricula",
                folha.getCargoAtual(),
                folha.getFuncaoAtual(),
                folha.getDataEntradaCargo().toString(),
                folha.getDataSaidaCargo().toString(),
                jornada
        ));

        documento.add(EspelhoPontoTabelaPdf.criar(folha.getCompetencia(), folha.getDadosDiarios()));

    }
}