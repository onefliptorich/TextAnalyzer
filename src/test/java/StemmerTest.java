import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StemmerTest {

    @Test
    void longWordIsCutToFiveLetters() {
        assertEquals("эритр", Stemmer.stem("эритроциты"));
    }

    @Test
    void shortWordStaysTheSame() {
        assertEquals("кожа", Stemmer.stem("кожа"));
    }

    @Test
    void fiveLetterWordStaysTheSame() {
        assertEquals("война", Stemmer.stem("война"));
    }

    @Test
    void differentFormsOfOneWordGiveSameStem() {
        assertEquals(Stemmer.stem("эритроцит"), Stemmer.stem("эритроцитов"));
    }

    @Test
    void emptyWordGivesEmptyStem() {
        assertEquals("", Stemmer.stem(""));
    }
}