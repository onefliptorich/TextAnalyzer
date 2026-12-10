import java.util.*;

/**
 * Подготавливает текст к анализу: приводит к нижнему регистру
 * и разбивает на слова.
 */
public class TextProcessor {

    /**
     * Делит текст на слова: всё, что не является буквой, считается разделителем.
     *
     */
    public List<String> split(String text) {
        return Arrays.stream(text.toLowerCase().split("[^\\p{L}]+"))
                .filter(w -> !w.isBlank())
                .toList();
    }
}