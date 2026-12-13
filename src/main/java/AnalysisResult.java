import java.util.*;

/**
 * Результат анализа текста: сколько слов каждой темы найдено
 * и какая тема определена как основная.
 */
public class AnalysisResult {
    /** Минимальный процент совпадений, при котором тема считается определённой. */
    private static final double MIN_PERCENT = 3.0;

    /** Найденные слова по темам: тема, слово и число вхождений. */
    private final Map<String, Map<String, Integer>> wordCounts;

    /** Общее число слов в анализируемом тексте. */
    private final int totalWords;

    /**
     * Создаёт результат анализа.
     *
     * @param wordCounts найденные слова по темам: тема, слово и число вхождений
     * @param totalWords общее число слов в анализируемом тексте
     */
    public AnalysisResult(Map<String, Map<String, Integer>> wordCounts, int totalWords) {
        this.wordCounts = wordCounts;
        this.totalWords = totalWords;
    }

    /**
     * Возвращает общее число слов в тексте.
     *
     * @return число слов
     */
    public int getTotalWords() {
        return totalWords;
    }

    /**
     * Возвращает слова текста, найденные в словаре темы.
     *
     * @param topic название темы
     * @return соответствие «слово - число вхождений»
     */
    public Map<String, Integer> getWordCounts(String topic) {
        return wordCounts.get(topic);
    }

    /**
     * Возвращает общее число слов текста, совпавших со словарём темы.
     *
     * @param topic название темы
     * @return число совпадений
     */
    public int getHits(String topic) {
        return wordCounts.get(topic).values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    /**
     * Считает процент совпадений по каждой теме.
     *
     * @return соответствие «тема - процент от всех слов текста», темы по алфавиту
     */
    public Map<String, Double> getPercents() {
        Map<String, Double> percents = new LinkedHashMap<>();
        wordCounts.keySet().stream().sorted().forEach(topic -> percents.put(topic,
                totalWords == 0 ? 0.0 : getHits(topic) * 100.0 / totalWords));
        return percents;
    }

    /**
     * Определяет тему с наибольшим процентом совпадений.
     *
     * @return название темы либо строка «не определена», если лучший процент
     *         ниже порога или несколько тем имеют одинаковый наибольший процент
     */
    public String getWinner() {
        Map<String, Double> percents = getPercents();
        double max = percents.values().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0.0);
        if (max < MIN_PERCENT) {
            return "не определена";
        }
        List<String> leaders = percents.entrySet().stream()
                .filter(e -> Double.compare(e.getValue(), max) == 0)
                .map(Map.Entry::getKey)
                .toList();
        return leaders.size() == 1 ? leaders.get(0) : "не определена";
    }
}