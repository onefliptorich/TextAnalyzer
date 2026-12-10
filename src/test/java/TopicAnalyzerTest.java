import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;

import org.junit.jupiter.api.Test;

class TopicAnalyzerTest {

    private AnalysisResult analyze() {
        Map<String, Set<String>> dictionaries = Map.of(
                "медицина", Set.of("эритр"),
                "финансы", Set.of("банк"));
        List<String> words = List.of("эритроциты", "эритроцитов", "банк", "кошка");
        return new TopicAnalyzer().analyze(words, dictionaries);
    }

    @Test
    void countsMatchesByStem() {
        AnalysisResult result = analyze();
        assertEquals(2, result.getHits("медицина"));
        assertEquals(1, result.getHits("финансы"));
    }

    @Test
    void remembersFoundWords() {
        AnalysisResult result = analyze();
        assertEquals(Map.of("эритроциты", 1, "эритроцитов", 1),
                result.getWordCounts("медицина"));
    }

    @Test
    void calculatesPercentsFromAllWords() {
        AnalysisResult result = analyze();
        assertEquals(50.0, result.getPercents().get("медицина"), 0.0001);
        assertEquals(25.0, result.getPercents().get("финансы"), 0.0001);
    }

    @Test
    void winnerIsTopicWithMostMatches() {
        assertEquals("медицина", analyze().getWinner());
    }
}