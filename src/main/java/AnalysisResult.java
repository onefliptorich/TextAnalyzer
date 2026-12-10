import java.util.*;

/**
 * Результат анализа текста: сколько слов каждой темы найдено и какая тема
 * определена как основная.
 */
public class AnalysisResult {

    /** Минимальный процент совпадений, при котором тема считается определённой. */
    private static final double MIN_PERCENT = 3.0;

    private final Map<String, Map<String, Integer>> wordCounts;
    private final int totalWords;

    /** Создаёт результат анализа. */
    public AnalysisResult(Map<String, Map<String, Integer>> wordCounts, int totalWords) {
        this.wordCounts = wordCounts;
        this.totalWords = totalWords;
    }

    /** Возвращает общее число слов в тексте. */
    public int getTotalWords() {
        return totalWords;
    }

    /** Возвращает слова текста, найденные в словаре темы. */
    public Map<String, Integer> getWordCounts(String topic) {
        return wordCounts.get(topic);
    }

    /** Возвращает общее число слов текста, совпавших со словарём темы. */
    public int getHits(String topic) {
        return wordCounts.get(topic).values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    /** Считает процент совпадений по каждой теме. */
    public Map<String, Double> getPercents() {
        Map<String, Double> percents = new LinkedHashMap<>();
        wordCounts.keySet().stream().sorted().forEach(topic -> percents.put(topic,
                totalWords == 0 ? 0.0 : getHits(topic) * 100.0 / totalWords));
        return percents;
    }

    /** Определяет тему с наибольшим процентом совпадений. */
    public String getWinner() {
        return getPercents().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .filter(e -> e.getValue() >= MIN_PERCENT)
                .map(Map.Entry::getKey)
                .orElse("не определена");
    }
}