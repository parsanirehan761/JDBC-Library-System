package com.library.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CSVExporterTest {
    @Test
    void quotesCommasAndEscapesEmbeddedQuotes(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("report.csv");

        CSVExporter.write(file, List.of(new String[]{"Title", "Publisher"}, new String[]{"A, B", "The \"Press\""}));

        assertEquals("\"Title\",\"Publisher\"" + System.lineSeparator()
                        + "\"A, B\",\"The \"\"Press\"\"\"" + System.lineSeparator(),
                Files.readString(file));
    }
}
