import java.io.*;
import java.nio.charset.StandardCharsets;

import org.apache.logging.log4j.*;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

/**
 * Читает текст из файлов txt, doc и docx; для форматов Word используется Apache
 * POI.
 */
public class TextReader {
    private static final Logger LOG = LogManager.getLogger(TextReader.class);

    /** Читает файл, выбирая способ чтения по расширению. */
    public String read(File file) throws IOException {
        LOG.info("Чтение файла: {}", file.getName());
        if (!file.exists()) {
            throw error("Файл не найден: " + file.getAbsolutePath());
        }
        String name = file.getName().toLowerCase();
        if (name.endsWith(".txt")) {
            return readTxt(file);
        }
        if (name.endsWith(".docx")) {
            return readDocx(file);
        }
        if (name.endsWith(".doc")) {
            return readDoc(file);
        }
        throw error("Формат не поддерживается: " + file.getName());
    }

    /** Читает текстовый файл в кодировке UTF-8, строки склеиваются через пробел. */
    private String readTxt(File file) throws IOException {
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append(" ");
            }
        }
        return text.toString();
    }

    /** Читает документ Word нового формата (docx). */
    private String readDocx(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file);
                XWPFDocument document = new XWPFDocument(in);
                XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return singleLine(extractor.getText());
        } catch (Exception e) {
            LOG.debug("Подробности ошибки чтения docx", e);
            throw error("Не удалось прочитать .docx: файл повреждён или не является документом Word");
        }
    }

    /** Читает документ Word старого формата (doc, Word 97-2003). */
    private String readDoc(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file);
                HWPFDocument document = new HWPFDocument(in);
                WordExtractor extractor = new WordExtractor(document)) {
            return singleLine(extractor.getText());
        } catch (Exception e) {
            LOG.debug("Подробности ошибки чтения doc", e);
            throw error("Не удалось прочитать .doc: файл повреждён или не является документом Word 97-2003");
        }
    }

    /**
     * Заменяет переводы строк пробелами, чтобы слова соседних строк не слипались.
     */
    private String singleLine(String text) {
        return text.replace('\r', ' ').replace('\n', ' ');
    }

    /** Записывает ошибку в журнал и создаёт исключение с тем же сообщением. */
    private IOException error(String message) {
        LOG.error(message);
        return new IOException(message);
    }
}