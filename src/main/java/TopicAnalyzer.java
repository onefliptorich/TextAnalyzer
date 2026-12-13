import java.util.*;

import org.apache.logging.log4j.*;

/** Сопоставляет слова текста со словарями тем и подсчитывает совпадения. */
public class TopicAnalyzer {
    /** Журнал работы класса. */
    private static final Logger LOG = LogManager.getLogger(TopicAnalyzer.class);

    /**
     * Создаёт анализатор тематики текста.
     */
    public TopicAnalyzer() {
    }

    /**
     * Анализирует текст по всем темам.
     *
     * @param words        слова анализируемого текста
     * @param dictionaries словари: название темы и множество корней слов
     * @return результат анализа с количеством совпадений по каждой теме
     */
    public AnalysisResult analyze(List<String> words, Map<String, Set<String>> dictionaries) {
        Map<String, Map<String, Integer>> wordCounts = new HashMap<>();
        for (Map.Entry<String, Set<String>> entry : dictionaries.entrySet()) {
            Map<String, Integer> counts = countMatches(words, entry.getValue());
            LOG.debug("Тема '{}': найдено разных слов {}", entry.getKey(), counts.size());
            wordCounts.put(entry.getKey(), counts);
        }
        return new AnalysisResult(wordCounts, words.size());
    }

    /**
     * Считает, сколько раз встретилось каждое слово, корень которого есть в словаре
     * темы.
     *
     * @param words слова текста
     * @param stems корни слов словаря одной темы
     * @return соответствие «слово - число вхождений»
     */
    private Map<String, Integer> countMatches(List<String> words, Set<String> stems) {
        Map<String, Integer> counts = new HashMap<>();
        words.stream()
                .filter(word -> stems.contains(Stemmer.stem(word)))
                .forEach(word -> counts.merge(word, 1, Integer::sum));
        return counts;
    }
}