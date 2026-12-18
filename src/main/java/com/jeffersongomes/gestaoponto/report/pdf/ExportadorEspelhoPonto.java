package com.jeffersongomes.gestaoponto.report.pdf;

import com.jeffersongomes.gestaoponto.features.folha.FolhaPonto;
import com.jeffersongomes.gestaoponto.report.ExportadorRelatorio;
import com.jeffersongomes.gestaoponto.report.pdf.component.*;
import com.jeffersongomes.gestaoponto.shared.util.FormatadorJornada;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.PdfWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

public class ExportadorEspelhoPonto
        implements ExportadorRelatorio<FolhaPonto> {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void exportar(
            FolhaPonto folha,
            OutputStream destino
    ) throws IOException {

        Objects.requireNonNull(
                folha,
                "A folha de ponto não pode ser nula."
        );

        exportarTodos(List.of(folha), destino);
    }

    public void exportarTodos(
            List<FolhaPonto> folhas,
            OutputStream destino
    ) throws IOException {

        Objects.requireNonNull(
                folhas,
                "A lista de folhas não pode ser nula."
        );

        Objects.requireNonNull(
                destino,
                "O destino não pode ser nulo."
        );

        if (folhas.isEmpty()) {

            throw new IllegalArgumentException(
                    "Não há folhas de ponto para exportar."
            );
        }

        Document documento = DocumentoPdfFactory.criar();

        Throwable falha = null;

        try {

            PdfWriter writer = PdfWriter.getInstance(
                    documento,
                    destino
            );

            writer.setPageEvent(
                    new RodapePdf("Gestão de Ponto")
            );

            documento.open();

            for (int i = 0; i < folhas.size(); i++) {

                if (i > 0) {
                    documento.newPage();
                }

                adicionarEspelho(
                        documento,
                        folhas.get(i)
                );
            }

        } catch (DocumentException e) {

            IOException excecao = new IOException(
                    "Não foi possível gerar o espelho de ponto.",
                    e
            );

            falha = excecao;

            throw excecao;

        } catch (RuntimeException | Error e) {

            falha = e;

            throw e;

        } finally {

            if (documento.isOpen()) {

                try {

                    documento.close();

                } catch (RuntimeException e) {

                    if (falha != null) {
                        falha.addSuppressed(e);
                    } else {
                        throw e;
                    }
                }
            }
        }
    }

    private void adicionarEspelho(
            Document documento,
            FolhaPonto folha
    ) throws DocumentException {

        documento.add(
                CabecalhoRelatorioPdf.criar(
                        "NOME DA EMPRESA",
                        "00.000.000/0000-00",
                        "LOGRADOURO",
                        "0",
                        "BAIRRO",
                        "MUNICÍPIO",
                        "UF",
                        folha.getCompetencia()
                )
        );

        List<String> jornada = FormatadorJornada.formatar(
                folha.getDadosDiarios()
        );

        documento.add(
                IdentificacaoFuncionarioPdf.criar(
                        folha.getNomeFuncionario(),
                        folha.getNomeSocial(),
                        null, // TODO: obter matrícula
                        folha.getCargoAtual(),
                        folha.getFuncaoAtual(),
                        formatarData(folha.getDataEntradaCargo()),
                        formatarData(folha.getDataSaidaCargo()),
                        "Semanal fixa",
                        jornada
                )
        );

        documento.add(
                EspelhoPontoTabelaPdf.criar(
                        folha.getCompetencia(),
                        folha.getDadosDiarios()
                )
        );

        documento.add(
                ObservacoesPdf.criar()
        );

        documento.add(
                AssinaturasPdf.criar()
        );
    }

    private static String formatarData(LocalDate data) {

        return data == null
                ? null
                : data.format(FORMATO_DATA);
    }
}