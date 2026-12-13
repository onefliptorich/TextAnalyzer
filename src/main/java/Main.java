import java.io.File;

import org.apache.logging.log4j.*;

import javafx.application.Application;

/**
 * Точка входа приложения. Без аргументов открывает графический интерфейс,
 * с путём к файлу в первом аргументе работает в консольном режиме.
 */
public class Main {
    /** Журнал работы класса. */
    private static final Logger LOG = LogManager.getLogger(Main.class);

    /**
     * Создаёт экземпляр точки входа приложения.
     */
    public Main() {
    }

    /**
     * Запускает приложение.
     *
     * @param args пустой массив для окна либо путь к анализируемому файлу
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            Application.launch(AnalyzerApp.class, args);
        } else {
            runConsole(new File(clean(args[0])));
        }
    }

    /**
     * Консольный режим: анализирует файл, выводит результат и сохраняет отчёт.
     *
     * @param file анализируемый файл
     */
    private static void runConsole(File file) {
        try {
            AnalysisResult result = new AnalysisService().analyze(file);
            printResult(result);
            new ResultWriter().write(result, file, AnalysisService.REPORT_FILE);
            System.out.println("Статистика сохранена: "
                    + AnalysisService.REPORT_FILE.getAbsolutePath());
        } catch (Exception e) {
            LOG.error("Ошибка работы программы: {}", e.getMessage());
            LOG.debug("Подробности ошибки", e);
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    /**
     * Убирает пробелы по краям и кавычки из пути к файлу.
     *
     * @param path исходный путь
     * @return очищенный путь
     */
    private static String clean(String path) {
        return path.trim().replace("\"", "");
    }

    /**
     * Выводит в консоль определённую тематику и проценты по всем темам.
     *
     * @param result результат анализа
     */
    private static void printResult(AnalysisResult result) {
        System.out.println("Тематика текста: " + result.getWinner());
        result.getPercents().forEach((topic, percent) -> System.out.printf("%s: %.2f%%%n", topic, percent));
    }
}