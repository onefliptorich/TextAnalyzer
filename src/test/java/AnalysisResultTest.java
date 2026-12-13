import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;

import org.junit.jupiter.api.Test;

class AnalysisResultTest {

    @Test
    void winnerHasHighestPercent() {
        AnalysisResult result = new AnalysisResult(Map.of(
                "медицина", Map.of("боль", 5, "кожа", 5),
                "финансы", Map.<String, Integer>of()), 100);
        assertEquals("медицина", result.getWinner());
    }

    @Test
    void topicBelowThresholdIsNotDetermined() {
        AnalysisResult result = new AnalysisResult(Map.of(
                "медицина", Map.of("боль", 1)), 100);
        assertEquals("не определена", result.getWinner());
    }

    @Test
    void emptyTextGivesZeroPercentsAndNoWinner() {
        AnalysisResult result = new AnalysisResult(Map.of(
                "медицина", Map.<String, Integer>of()), 0);
        assertEquals(0.0, result.getPercents().get("медицина"), 0.0001);
        assertEquals("не определена", result.getWinner());
    }

    @Test
    void percentsAreSortedByTopicName() {
        AnalysisResult result = new AnalysisResult(Map.of(
                "финансы", Map.<String, Integer>of(),
                "медицина", Map.<String, Integer>of()), 10);
        assertEquals(List.of("медицина", "финансы"),
                List.copyOf(result.getPercents().keySet()));
    }

    @Test
    void tieBetweenTopicsIsNotDetermined() {
        AnalysisResult result = new AnalysisResult(Map.of(
                "медицина", Map.of("боль", 5),
                "финансы", Map.of("банк", 5)), 100);
        assertEquals("не определена", result.getWinner());
    }
}