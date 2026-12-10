import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class TextProcessorTest {
    private final TextProcessor processor = new TextProcessor();

    @Test
    void splitsTextAndLowersCase() {
        List<String> words = processor.split("Привет, МИР! 123 тест-драйв");
        assertEquals(List.of("привет", "мир", "тест", "драйв"), words);
    }

    @Test
    void emptyTextGivesEmptyList() {
        assertTrue(processor.split("").isEmpty());
    }

    @Test
    void textWithoutLettersGivesEmptyList() {
        assertTrue(processor.split("123 ... !!!").isEmpty());
    }

    @Test
    void leadingPunctuationIsIgnored() {
        assertEquals(List.of("слово"), processor.split("...слово"));
    }
}