import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.*;
import java.nio.file.*;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ResultWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void reportContainsTopicTotalAndFoundWords() throws IOException {
        AnalysisResult result = new AnalysisResult(Map.of(
                "медицина", Map.of("боль", 2),
                "финансы", Map.<String, Integer>of()), 10);
        File output = tempDir.resolve("result.txt").toFile();

        new ResultWriter().write(result, new File("source.txt"), output);

        String report = Files.readString(output.toPath());
        assertTrue(report.contains("Тематика: медицина"));
        assertTrue(report.contains("Всего слов: 10"));
        assertTrue(report.contains("боль - 2"));
    }
}