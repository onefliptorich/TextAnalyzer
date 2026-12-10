import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DictionaryLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void loadsDictionaryAsStems() throws IOException {
        Files.writeString(tempDir.resolve("medicine.txt"), "Хирургия, терапия; кожа и ещё");
        Map<String, Set<String>> result = new DictionaryLoader().load(tempDir.toFile());
        assertEquals(Set.of("хирур", "терап", "кожа"), result.get("medicine"));
    }

    @Test
    void ignoresFilesWithoutTxtExtension() throws IOException {
        Files.writeString(tempDir.resolve("medicine.txt"), "хирургия");
        Files.writeString(tempDir.resolve("notes.md"), "заметки");
        Map<String, Set<String>> result = new DictionaryLoader().load(tempDir.toFile());
        assertEquals(1, result.size());
    }

    @Test
    void emptyDictionaryGivesEmptySet() throws IOException {
        Files.writeString(tempDir.resolve("empty.txt"), "");
        Map<String, Set<String>> result = new DictionaryLoader().load(tempDir.toFile());
        assertTrue(result.get("empty").isEmpty());
    }

    @Test
    void missingFolderThrowsException() {
        File missing = tempDir.resolve("no_such_folder").toFile();
        assertThrows(IOException.class, () -> new DictionaryLoader().load(missing));
    }
}