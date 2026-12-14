package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.MarcacaoPontoDAO;
import com.jeffersongomes.gestaoponto.model.MarcacaoPonto;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class MarcacaoPontoService  {

    private final MarcacaoPontoDAO dao;

    public MarcacaoPontoService(MarcacaoPontoDAO dao) {
        this.dao = dao;
    }

    public void importarMarcacoesPonto(String caminhoArquivo)  {
        try {
            List<MarcacaoPonto> marcacoes = carregarMarcacoesPonto(caminhoArquivo);
            dao.saveAll(marcacoes);
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new RuntimeException("Não foi possível salvar as marcações de ponto no momento!");
        }
    }

    /**
     * Lê marcações de ponto de um arquivo .dat.
     * Apenas as duas primeiras colunas do arquivo são utilizadas: idPonto e dataHora.
     *
     * @param caminhoArquivo caminho do arquivo .dat
     * @return lista de marcações de ponto
     * @throws IOException se houver erro na leitura do arquivo
     */
    private static List<MarcacaoPonto> carregarMarcacoesPonto(String caminhoArquivo) {
        List<MarcacaoPonto> marcacoes = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(Paths.get(caminhoArquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                // Divide por tab ou múltiplos espaços
                String[] partes = linha.trim().split("\\t|\\s+");

                if (partes.length >= 3) { // idPonto + data + hora
                    String idPonto = partes[0];
                    String dataHoraStr = partes[1] + " " + partes[2];
                    LocalDateTime dataHora = LocalDateTime.parse(dataHoraStr, DateTimeUtils.DATE_TIME_FORMATTER);
                    marcacoes.add(new MarcacaoPonto(null, idPonto, dataHora));
                } else {
                    // opcional: logar linha inválida
                    System.err.println("Linha inválida ignorada: " + linha);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar marcações de pontos do arquivo!", e);
        }

        return marcacoes;
    }

    public List<MarcacaoPonto> buscarMarcacoesPorData(String idPonto, LocalDate data) {
        return dao.findAllByFuncionarioAndDate(idPonto, data);
    }

    public List<MarcacaoPonto> buscarPorIdPontoEPeriodo(String idPonto, YearMonth periodo) {
        return dao.findAllByIdPontoAndPeriodo(idPonto, periodo);
    }

}
