package com.jeffersongomes.gestaoponto.report.pdf;

import com.lowagie.text.Font;
import com.lowagie.text.pdf.BaseFont;

import java.awt.*;

public final class  EstiloRelatorioPdf {

    private EstiloRelatorioPdf() {
    }

    // Cores dos textos

    public static final Color COR_TEXTO =
            Color.decode("#202428");

    public static final Color COR_TEXTO_SECUNDARIO =
            Color.decode("#60666C");

    // Cores das superfícies

    public static final Color COR_FUNDO =
            Color.WHITE;

    public static final Color COR_CABECALHO =
            Color.decode("#ECEFF1");

    public static final Color COR_LINHA_ALTERNADA =
            Color.decode("#F7F8F9");

    public static final Color COR_DIA_NAO_TRABALHAVEL =
            Color.decode("#ECEFF1");

    public static final Color COR_TOTALIZADOR =
            Color.decode("#ECEFF1");

    // Bordas

    public static final Color COR_BORDA =
            Color.decode("#D5D9DD");

    public static final float ESPESSURA_BORDA = 0.35f;

    public static final float ESPESSURA_DIVISORIA = 0.6f;

    // Tamanhos das fontes

    public static final float FONTE_TITULO = 16f;

    public static final float FONTE_SUBTITULO = 11f;

    public static final float FONTE_SECAO = 9f;

    public static final float FONTE_CONTEUDO = 9f;

    public static final float FONTE_ROTULO = 9f;

    public static final float FONTE_CABECALHO = 8f;

    public static final float FONTE_TABELA = 8.5f;

    public static final float FONTE_TOTALIZADOR = 9f;

    public static final float FONTE_RODAPE = 7.5f;

    // Preenchimentos internos

    public static final float PADDING_CELULA = 2f;

    public static final float PADDING_CABECALHO = 2f;

    public static final float PADDING_BLOCO = 5f;

    public static final float PADDING_SEM_BORDA = 0f;

    // Espaçamentos

    public static final float ESPACAMENTO_SECAO = 8f;

    public static final float ESPACAMENTO_TITULO = 6f;

    public static final float ESPACAMENTO_PARAGRAFO = 0f;

    public static final float ESPACAMENTO_INTERNO = 4f;

    // Entrelinhas

    public static final float ENTRELINHA_CONTEUDO = 11f;

    public static final float ENTRELINHA_TABELA = 10f;

    // Alturas mínimas

    public static final float ALTURA_LINHA_TABELA = 14.2f;

    public static final float ALTURA_LINHA_CABECALHO = 14f;

    public static final float ALTURA_LINHA_TOTALIZADOR = 18f;

    public static final float ALTURA_LINHA_OBSERVACAO = 14f;

    public static final float ALTURA_ASSINATURA = 30f;

    // Divisórias e blocos

    public static final float PADDING_SECAO = 4f;

    public static final float PADDING_IDENTIFICACAO = 5f;

    public static final float ESPACAMENTO_DIVISORIA = 3f;

    public static final float ALTURA_CABECALHO_SECAO = 17f;

    public static final float ALTURA_LINHA_IDENTIFICACAO = 11f;

    public static final float ALTURA_LINHA_JORNADA = 11f;

    public static final float ALTURA_AREA_ASSINATURA = 22f;

    public static final float RECUO_ASSINATURA = 25f;

    public static final float ENTRELINHA_TITULO = 19.2f;

    public static final float ENTRELINHA_RODAPE = 9f;

    public static final float ENTRELINHA_SUBTITULO = 13f;

    // Rodapé

    public static final float DISTANCIA_RODAPE = 12f;

    public static final float ESPACAMENTO_LINHA_RODAPE = 5f;

    // Fontes

    public static Font fonteTitulo() {
        return criarFonte(
                FontesPdf.semibold(),
                FONTE_TITULO
        );
    }

    public static Font fonteSubtitulo() {
        return criarFonte(
                FontesPdf.semibold(),
                FONTE_SUBTITULO
        );
    }

    public static Font fonteSecao() {
        return criarFonte(
                FontesPdf.semibold(),
                FONTE_SECAO
        );
    }

    public static Font fonteConteudo() {
        return criarFonte(
                FontesPdf.regular(),
                FONTE_CONTEUDO
        );
    }

    public static Font fonteRotulo() {
        return criarFonte(
                FontesPdf.semibold(),
                FONTE_ROTULO
        );
    }

    public static Font fonteCabecalho() {
        return criarFonte(
                FontesPdf.semibold(),
                FONTE_CABECALHO
        );
    }

    public static Font fonteTabela() {
        return criarFonte(
                FontesPdf.regular(),
                FONTE_TABELA
        );
    }

    public static Font fonteTotalizador() {
        return criarFonte(
                FontesPdf.semibold(),
                FONTE_TOTALIZADOR
        );
    }

    public static Font fonteRodape() {
        return new Font(
                FontesPdf.regular(),
                FONTE_RODAPE,
                Font.NORMAL,
                COR_TEXTO_SECUNDARIO
        );
    }

    private static Font criarFonte(
            BaseFont fonte,
            float tamanho
    ) {
        return new Font(
                fonte,
                tamanho,
                Font.NORMAL,
                COR_TEXTO
        );
    }
}