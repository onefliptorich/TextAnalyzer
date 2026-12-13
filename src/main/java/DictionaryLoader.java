import java.io.*;
import java.util.*;

import org.apache.logging.log4j.*;

/**
 * Загружает словари тем из текстовых файлов; название темы совпадает с именем
 * файла.
 */
public class DictionaryLoader {
    /** Журнал работы класса. */
    private static final Logger LOG = LogManager.getLogger(DictionaryLoader.class);

    /** Слова короче этой длины в словарь не попадают. */
    private static final int MIN_WORD_LENGTH = 4;

    /** Читатель файлов словарей. */
    private final TextReader reader = new TextReader();

    /** Разбиватель текста словарей на слова. */
    private final TextProcessor processor = new TextProcessor();

    /**
     * Создаёт загрузчик словарей тем.
     */
    public DictionaryLoader() {
    }

    /**
     * Читает все файлы .txt из папки словарей.
     *
     * @param dir папка со словарями
     * @return соответствие «название темы - множество корней слов»
     * @throws IOException если папка не найдена или файл не удалось прочитать
     */
    public Map<String, Set<String>> load(File dir) throws IOException {
        File[] files = dir.listFiles((d, name) -> name.endsWith(".txt"));
        if (files == null) {
            LOG.error("Папка со словарями не найдена: {}", dir.getAbsolutePath());
            throw new IOException("Папка со словарями не найдена: " + dir.getAbsolutePath());
        }
        Map<String, Set<String>> result = new HashMap<>();
        for (File file : files) {
            String topic = file.getName().replace(".txt", "");
            Set<String> stems = readStems(file);
            LOG.info("Загружен словарь '{}': {} корней", topic, stems.size());
            if (stems.isEmpty()) {
                LOG.warn("Словарь '{}' пуст", topic);
            }
            result.put(topic, stems);
        }
        return result;
    }

    /**
     * Читает один словарь, делит его на слова и оставляет их корни.
     *
     * @param file файл словаря в кодировке UTF-8
     * @return множество корней слов словаря
     * @throws IOException если файл не удалось прочитать
     */
    private Set<String> readStems(File file) throws IOException {
        Set<String> stems = new HashSet<>();
        for (String word : processor.split(reader.read(file))) {
            if (word.length() >= MIN_WORD_LENGTH) {
                stems.add(Stemmer.stem(word));
            }
        }
        return stems;
    }
}