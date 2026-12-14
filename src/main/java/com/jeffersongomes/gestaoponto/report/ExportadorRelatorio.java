package com.jeffersongomes.gestaoponto.report;

import java.io.IOException;
import java.io.OutputStream;

public interface ExportadorRelatorio<T> {

    void exportar(T relatorio, OutputStream destino)
            throws IOException;
}