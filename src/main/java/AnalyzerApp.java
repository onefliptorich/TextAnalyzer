import java.io.*;
import java.util.Map;

import org.apache.logging.log4j.*;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

/**
 * Графический интерфейс: выбор файла, определённая тематика
 * и диаграммы совпадений.
 */
public class AnalyzerApp extends Application {

    /** Журнал работы класса. */
    private static final Logger LOG = LogManager.getLogger(AnalyzerApp.class);

    /** Сколько самых частых слов показывать на диаграмме слов. */
    private static final int TOP_WORDS = 10;

    /** Сервис анализа файлов. */
    private final AnalysisService service = new AnalysisService();

    /** Подпись с именем выбранного файла. */
    private final Label fileLabel = new Label("Файл не выбран");

    /** Подпись с результатом анализа. */
    private final Label resultLabel = new Label("Выберите файл для анализа");

    /** Кнопка сохранения отчёта. */
    private final Button saveButton = new Button("Сохранить отчёт");

    /** Диаграмма процентов по темам. */
    private final BarChart<String, Number> topicChart = createChart("Совпадения по темам", "Тема", "Процент слов, %");

    /** Диаграмма частых слов победившей темы. */
    private final BarChart<String, Number> wordChart = createChart("Частые слова победившей темы", "Слово",
            "Вхождений");

    /** Последний проанализированный файл. */
    private File currentFile;

    /** Результат последнего анализа. */
    private AnalysisResult currentResult;

    /**
     * Создаёт экземпляр графического приложения.
     */
    public AnalyzerApp() {
    }

    /**
     * Строит окно приложения из панели кнопок, заголовка результата и диаграмм.
     *
     * @param stage главное окно
     */
    @Override
    public void start(Stage stage) {
        resultLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        HBox charts = createCharts();

        VBox root = new VBox(12, createToolbar(stage), resultLabel, charts);
        root.setPadding(new Insets(12));
        VBox.setVgrow(charts, Priority.ALWAYS);

        stage.setTitle("Анализатор тематики текста");
        stage.setScene(new Scene(root, 1000, 560));
        stage.show();
    }

    /**
     * Создаёт панель с кнопками выбора файла и сохранения отчёта.
     *
     * @param stage окно-владелец диалога выбора файла
     * @return панель кнопок
     */
    private HBox createToolbar(Stage stage) {
        Button chooseButton = new Button("Выбрать файл…");
        chooseButton.setOnAction(e -> chooseFile(stage));
        saveButton.setDisable(true);
        saveButton.setOnAction(e -> saveReport());

        HBox toolbar = new HBox(10, chooseButton, saveButton, fileLabel);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        return toolbar;
    }

    /**
     * Размещает обе диаграммы рядом на равных долях ширины.
     *
     * @return панель с диаграммами
     */
    private HBox createCharts() {
        HBox charts = new HBox(10, topicChart, wordChart);
        HBox.setHgrow(topicChart, Priority.ALWAYS);
        HBox.setHgrow(wordChart, Priority.ALWAYS);
        return charts;
    }

    /**
     * Открывает диалог выбора файла и запускает анализ выбранного файла.
     *
     * @param stage окно-владелец диалога
     */
    private void chooseFile(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Выберите текстовый файл");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Текстовые файлы (txt, doc, docx)", "*.txt", "*.doc", "*.docx"));
        File file = chooser.showOpenDialog(stage);
        if (file != null) {
            analyze(file);
        }
    }

    /**
     * Запускает анализ в фоновом потоке, чтобы окно не зависало.
     *
     * @param file анализируемый файл
     */
    private void analyze(File file) {
        fileLabel.setText(file.getName());
        resultLabel.setText("Анализ...");
        saveButton.setDisable(true);

        Task<AnalysisResult> task = new Task<>() {
            @Override
            protected AnalysisResult call() throws Exception {
                return service.analyze(file);
            }
        };
        task.setOnSucceeded(e -> showResult(file, task.getValue()));
        task.setOnFailed(e -> showError(task.getException()));

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Показывает результат анализа: тематику и обе диаграммы.
     *
     * @param file   проанализированный файл
     * @param result результат анализа
     */
    private void showResult(File file, AnalysisResult result) {
        currentFile = file;
        currentResult = result;
        Map<String, Double> percents = result.getPercents();
        String winner = result.getWinner();

        resultLabel.setText(percents.containsKey(winner)
                ? String.format("Тематика: %s (%.2f%%)", winner, percents.get(winner))
                : "Тематика: " + winner);
        fillTopicChart(percents);
        fillWordChart(result, winner);
        saveButton.setDisable(false);
    }

    /**
     * Заполняет диаграмму процентов по темам.
     *
     * @param percents соответствие «тема - процент»
     */
    private void fillTopicChart(Map<String, Double> percents) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        percents.forEach((topic, percent) -> series.getData().add(new XYChart.Data<>(topic, percent)));
        topicChart.getData().clear();
        topicChart.getData().add(series);
    }

    /**
     * Заполняет диаграмму самых частых слов победившей темы.
     * Если тема не определена, диаграмма очищается.
     *
     * @param result результат анализа
     * @param winner название победившей темы
     */
    private void fillWordChart(AnalysisResult result, String winner) {
        wordChart.getData().clear();
        Map<String, Integer> counts = result.getWordCounts(winner);
        if (counts == null) {
            return;
        }
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        counts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(TOP_WORDS)
                .forEach(e -> series.getData().add(new XYChart.Data<>(e.getKey(), e.getValue())));
        wordChart.getData().add(series);
    }

    /** Сохраняет статистику последнего анализа в файл отчёта. */
    private void saveReport() {
        try {
            new ResultWriter().write(currentResult, currentFile, AnalysisService.REPORT_FILE);
            new Alert(Alert.AlertType.INFORMATION,
                    "Отчёт сохранён: " + AnalysisService.REPORT_FILE.getAbsolutePath())
                    .showAndWait();
        } catch (IOException e) {
            showError(e);
        }
    }

    /**
     * Показывает сообщение об ошибке и записывает её в журнал.
     *
     * @param error произошедшая ошибка
     */
    private void showError(Throwable error) {
        LOG.error("Ошибка работы программы: {}", error.getMessage());
        LOG.debug("Подробности ошибки", error);
        resultLabel.setText("Ошибка анализа");
        Alert alert = new Alert(Alert.AlertType.ERROR, error.getMessage());
        alert.setTitle("Ошибка");
        alert.setHeaderText("Не удалось выполнить анализ");
        alert.showAndWait();
    }

    /**
     * Создаёт столбчатую диаграмму с подписями осей.
     *
     * @param title  заголовок диаграммы
     * @param xLabel подпись горизонтальной оси
     * @param yLabel подпись вертикальной оси
     * @return настроенная диаграмма
     */
    private static BarChart<String, Number> createChart(String title, String xLabel,
            String yLabel) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        return chart;
    }
}