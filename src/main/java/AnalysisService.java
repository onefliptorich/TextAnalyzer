import java.io.*;
import java.util.*;

import org.apache.logging.log4j.*;

/**
 * Выполняет полный анализ файла. Используется и консольным режимом,
 * и графическим интерфейсом, чтобы не дублировать код.
 */
public class AnalysisService {

    /** Журнал работы класса. */
    private static final Logger LOG = LogManager.getLogger(AnalysisService.class);

    /** Папка со словарями тем. */
    public static final File DICTIONARIES_DIR = new File("dictionaries");

    /** Файл, в который сохраняется статистика. */
    public static final File REPORT_FILE = new File("result.txt");

    /** Загрузчик словарей. */
    private final DictionaryLoader dictionaryLoader = new DictionaryLoader();

    /** Читатель текстовых файлов. */
    private final TextReader textReader = new TextReader();

    /** Разбиватель текста на слова. */
    private final TextProcessor textProcessor = new TextProcessor();

    /** Анализатор совпадений со словарями. */
    private final TopicAnalyzer topicAnalyzer = new TopicAnalyzer();

    /**
     * Создаёт экземпляр сервиса анализа файлов.
     */
    public AnalysisService() {
    }

    /**
     * Загружает словари, читает файл и определяет тематику текста.
     *
     * @param file анализируемый файл (txt, doc или docx)
     * @return результат анализа
     * @throws IOException если словари или файл не удалось прочитать
     */
    public AnalysisResult analyze(File file) throws IOException {
        LOG.info("Анализ файла: {}", file.getAbsolutePath());
        Map<String, Set<String>> dictionaries = dictionaryLoader.load(DICTIONARIES_DIR);
        String text = textReader.read(file);
        List<String> words = textProcessor.split(text);
        LOG.info("Слов в тексте: {}", words.size());

        AnalysisResult result = topicAnalyzer.analyze(words, dictionaries);
        LOG.info("Определена тематика: {}", result.getWinner());
        return result;
    }
}