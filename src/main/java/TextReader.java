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
    /** Журнал работы класса. */
    private static final Logger LOG = LogManager.getLogger(TextReader.class);

    /** Максимальный размер анализируемого файла в мегабайтах. */
    private static final long MAX_FILE_SIZE_MB = 10;

    /** Максимальный размер анализируемого файла в байтах. */
    private static final long MAX_FILE_SIZE = MAX_FILE_SIZE_MB * 1024 * 1024;

    /**
     * Создаёт экземпляр средства чтения файлов.
     */
    public TextReader() {
    }

    /**
     * Читает файл, выбирая способ чтения по расширению.
     *
     * @param file анализируемый файл
     * @return весь текст файла одной строкой
     * @throws IOException если файл не найден, слишком большой, имеет
     *                     неподдерживаемый формат или повреждён
     */
    public String read(File file) throws IOException {
        LOG.info("Чтение файла: {}", file.getName());
        if (!file.exists()) {
            throw error("Файл не найден: " + file.getAbsolutePath());
        }
        if (file.length() > MAX_FILE_SIZE) {
            throw error("Файл слишком большой (максимум " + MAX_FILE_SIZE_MB + " МБ): "
                    + file.getName());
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

    /**
     * Читает текстовый файл в кодировке UTF-8, строки склеиваются через пробел.
     *
     * @param file файл формата txt
     * @return текст файла одной строкой
     * @throws IOException если файл не удалось прочитать
     */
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

    /**
     * Читает документ Word нового формата (docx).
     *
     * @param file файл формата docx
     * @return текст документа одной строкой
     * @throws IOException если файл повреждён или не является документом docx
     */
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

    /**
     * Читает документ Word старого формата (doc, Word 97-2003).
     *
     * @param file файл формата doc
     * @return текст документа одной строкой
     * @throws IOException если файл повреждён или не является документом doc
     */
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
     *
     * @param text исходный текст
     * @return текст в одну строку
     */
    private String singleLine(String text) {
        return text.replace('\r', ' ').replace('\n', ' ');
    }

    /**
     * Записывает ошибку в журнал и создаёт исключение с тем же сообщением.
     *
     * @param message текст ошибки
     * @return исключение с этим сообщением
     */
    private IOException error(String message) {
        LOG.error(message);
        return new IOException(message);
    }
}