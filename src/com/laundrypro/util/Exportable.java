package com.laundrypro.util;

import java.io.File;
import java.io.IOException;
import java.util.List;

public interface Exportable {
    void export(List<String[]> rows, String[] headers, File targetFile) throws IOException;
}
