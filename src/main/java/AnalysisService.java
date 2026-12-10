import java.io.*;
import java.util.*;

import org.apache.logging.log4j.*;

/**
 * Выполняет полный анализ файла. Используется и консольным режимом,
 * и графическим интерфейсом, чтобы не дублировать код.
 */
public class AnalysisService {
    private static final Logger LOG = LogManager.getLogger(AnalysisService.class);

    /** Папка со словарями тем. */
    public static final File DICTIONARIES_DIR = new File("dictionaries");

    /** Файл, в который сохраняется статистика. */
    public static final File REPORT_FILE = new File("result.txt");

    /**
     * Загружает словари, читает файл и определяет тематику текста.
     *
     */
    public AnalysisResult analyze(File file) throws IOException {
        LOG.info("Анализ файла: {}", file.getAbsolutePath());
        Map<String, Set<String>> dictionaries = new DictionaryLoader().load(DICTIONARIES_DIR);
        String text = new TextReader().read(file);
        List<String> words = new TextProcessor().split(text);
        LOG.info("Слов в тексте: {}", words.size());

        AnalysisResult result = new TopicAnalyzer().analyze(words, dictionaries);
        LOG.info("Определена тематика: {}", result.getWinner());
        return result;
    }
}
