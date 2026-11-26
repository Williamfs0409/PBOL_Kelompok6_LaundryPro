package com.laundrypro.util;

import java.io.File;
import java.io.IOException;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class TxtExporter implements Exportable {
    @Override
    public void export(List<String[]> rows, String[] headers, File targetFile) throws IOException {
        validateArguments(rows, headers, targetFile);
        StringBuilder content = new StringBuilder("LAPORAN LAUNDRYPRO")
                .append(System.lineSeparator());
        appendTextRow(content, headers);
        appendSeparator(content);
        for (String[] row : rows) appendTextRow(content, row);
        try (BufferedWriter writer = Files.newBufferedWriter(targetFile.toPath(), StandardCharsets.UTF_8)) {
            writer.write(content.toString());
        }
    }

    private void appendSeparator(StringBuilder content) {
        for (int index = 0; index < AppConstants.LEBAR_GARIS_TXT; index++) content.append('-');
        content.append(System.lineSeparator());
    }

    private void appendTextRow(StringBuilder content, String[] values) {
        for (int index = 0; index < values.length; index++) {
            if (index > 0) content.append(" | ");
            content.append(values[index] == null ? "" : values[index]);
        }
        content.append(System.lineSeparator());
    }

    private void validateArguments(List<String[]> rows, String[] headers, File targetFile) {
        if (rows == null || headers == null || targetFile == null) {
            throw new IllegalArgumentException("Data, header, dan file tujuan wajib diisi.");
        }
    }
}
