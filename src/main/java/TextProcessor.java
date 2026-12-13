import java.util.*;

/**
 * Подготавливает текст к анализу: приводит к нижнему регистру и делит на слова.
 */
public class TextProcessor {

    /**
     * Создаёт экземпляр обработчика текста.
     */
    public TextProcessor() {
    }

    /**
     * Делит текст на слова: всё, что не является буквой, считается разделителем.
     *
     * @param text исходный текст
     * @return список слов в нижнем регистре
     */
    public List<String> split(String text) {
        return Arrays.stream(text.toLowerCase().split("[^\\p{L}]+"))
                .filter(w -> !w.isBlank())
                .toList();
    }
}