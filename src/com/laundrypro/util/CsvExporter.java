package com.laundrypro.util;

import java.io.File;
import java.io.IOException;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class CsvExporter implements Exportable {
    @Override
    public void export(List<String[]> rows, String[] headers, File targetFile) throws IOException {
        validateArguments(rows, headers, targetFile);
        StringBuilder content = new StringBuilder();
        appendCsvRow(content, headers);
        for (String[] row : rows) appendCsvRow(content, row);
        try (BufferedWriter writer = Files.newBufferedWriter(targetFile.toPath(), StandardCharsets.UTF_8)) {
            writer.write(content.toString());
        }
    }

    private void appendCsvRow(StringBuilder content, String[] values) {
        for (int index = 0; index < values.length; index++) {
            if (index > 0) content.append(',');
            content.append(escapeCsv(values[index]));
        }
        content.append(System.lineSeparator());
    }

    private String escapeCsv(String value) {
        String normalized = value == null ? "" : value;
        String escaped = normalized.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"")
                || escaped.contains("\n") || escaped.contains("\r")) {
            return '"' + escaped + '"';
        }
        return escaped;
    }

    private void validateArguments(List<String[]> rows, String[] headers, File targetFile) {
        if (rows == null || headers == null || targetFile == null) {
            throw new IllegalArgumentException("Data, header, dan file tujuan wajib diisi.");
        }
    }
}
