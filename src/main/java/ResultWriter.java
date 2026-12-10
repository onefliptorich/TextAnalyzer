import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.apache.logging.log4j.*;

/** Сохраняет статистику анализа в текстовый файл. */
public class ResultWriter {
    private static final Logger LOG = LogManager.getLogger(ResultWriter.class);

    /**
     * Записывает отчёт: определённую тематику, проценты по темам
     * и найденные слова с числом вхождений.
     *
     */
    public void write(AnalysisResult result, File source, File output) throws IOException {
        try (PrintWriter out = new PrintWriter(output, StandardCharsets.UTF_8)) {
            out.println("Файл: " + source.getName());
            out.println("Всего слов: " + result.getTotalWords());
            out.println("Тематика: " + result.getWinner());
            out.println();
            out.println("Проценты по темам:");
            result.getPercents().forEach((topic, percent) -> out.printf("  %s: %.2f%%%n", topic, percent));
            out.println();
            result.getPercents().keySet().forEach(topic -> writeTopicWords(out, result, topic));
        }
        LOG.info("Отчёт сохранён: {}", output.getAbsolutePath());
    }

    /**
     * Записывает найденные слова одной темы, начиная с самых частых.
     * Если слов нет, ничего не пишется.
     *
     */
    private void writeTopicWords(PrintWriter out, AnalysisResult result, String topic) {
        Map<String, Integer> counts = result.getWordCounts(topic);
        if (counts.isEmpty()) {
            return;
        }
        out.println("Найденные слова (" + topic + "):");
        counts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(e -> out.println("  " + e.getKey() + " - " + e.getValue()));
        out.println();
    }
}