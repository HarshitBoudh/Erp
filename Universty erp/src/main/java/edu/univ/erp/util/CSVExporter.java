package edu.univ.erp.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;


public final class CSVExporter {
    private CSVExporter() {}

    public static void exportLines(Path outFile, List<String> lines) throws IOException {
        Files.write(outFile, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}

