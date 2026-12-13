import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.nio.file.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TextReaderTest {

    @TempDir
    Path tempDir;

    @Test
    void readsTxtFile() throws IOException {
        Path file = tempDir.resolve("text.txt");
        Files.writeString(file, "первая строка\nвторая строка");
        assertEquals("первая строка вторая строка ", new TextReader().read(file.toFile()));
    }

    @Test
    void missingFileThrowsException() {
        File missing = tempDir.resolve("missing.txt").toFile();
        IOException e = assertThrows(IOException.class, () -> new TextReader().read(missing));
        assertTrue(e.getMessage().contains("не найден"));
    }

    @Test
    void unsupportedFormatThrowsException() throws IOException {
        Path file = tempDir.resolve("test.pdf");
        Files.writeString(file, "текст");
        IOException e = assertThrows(IOException.class,
                () -> new TextReader().read(file.toFile()));
        assertTrue(e.getMessage().contains("не поддерживается"));
    }

    @Test
    void brokenDocxThrowsException() throws IOException {
        Path file = tempDir.resolve("broken.docx");
        Files.writeString(file, "просто текст, а не документ Word");
        assertThrows(IOException.class, () -> new TextReader().read(file.toFile()));
    }

    @Test
    void tooLargeFileThrowsException() throws IOException {
        Path file = tempDir.resolve("big.txt");
        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "rw")) {
            raf.setLength(11L * 1024 * 1024);
        }
        IOException e = assertThrows(IOException.class,
                () -> new TextReader().read(file.toFile()));
        assertTrue(e.getMessage().contains("слишком большой"));
    }
}