/**
 * Упрощённое выделение корня слова: берутся первые символы слова.
 * Это позволяет считать одним словом его формы по падежам и числам,
 * например «эритроцит» и «эритроцитов».
 */
public class Stemmer {

    /** Длина корня в символах. */
    private static final int ROOT_LENGTH = 5;

    /**
     * Возвращает корень слова.
     *
     */
    public static String stem(String word) {
        return word.length() > ROOT_LENGTH ? word.substring(0, ROOT_LENGTH) : word;
    }
}