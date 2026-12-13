/**
 * Упрощённое выделение корня слова: берутся первые символы слова.
 * Это позволяет считать одним словом его формы по падежам и числам.
 */
public class Stemmer {
    /** Длина корня в символах. */
    private static final int ROOT_LENGTH = 5;

    /**
     * Создаёт экземпляр средства выделения корней слов.
     */
    public Stemmer() {
    }

    /**
     * Возвращает корень слова.
     *
     * @param word слово в нижнем регистре
     * @return первые 5 символов, а для более коротких слов само слово
     */
    public static String stem(String word) {
        return word.length() > ROOT_LENGTH ? word.substring(0, ROOT_LENGTH) : word;
    }
}