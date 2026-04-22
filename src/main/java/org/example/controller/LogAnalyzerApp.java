package org.example.controller;

import org.example.domain.LogEntry;
import org.example.domain.LogLevel;
import org.example.service.LogAnalyzerService;
import org.example.service.LogReaderService;
import org.example.util.LogFilter;

import java.util.*;
import java.util.stream.Collectors;

public class LogAnalyzerApp {
    private final LogReaderService reader;
    private final LogAnalyzerService analyzer;
    private final Scanner scanner;
    private List<LogEntry> allLogs;
    private List<LogEntry> filteredLogs;

    public LogAnalyzerApp() {
        this.reader = new LogReaderService();
        this.analyzer = new LogAnalyzerService();
        this.scanner = new Scanner(System.in);
        this.allLogs = new ArrayList<>();
        this.filteredLogs = new ArrayList<>();
    }

    public void start() {
        System.out.println("🔍 Анализатор логов запущен!");

        loadFile();

        boolean running = true;
        while (running) {
            showMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> filterByDate();
                    case "2" -> filterByLevel();
                    case "3" -> sortByTime();
                    case "4" -> showFiltered();
                    case "5" -> generateAndSaveReport();
                    case "6" -> {
                        System.out.println("👋 До свидания!");
                        running = false;
                    }
                    default -> System.out.println("❌ Неверный выбор");
                }
            } catch (Exception e) {
                System.out.println("❌ Ошибка: " + e.getMessage());
            }
        }
    }

    private void loadFile() {
        System.out.print("📁 Введите путь к файлу (.log или .zip): ");
        String path = scanner.nextLine().trim();

        allLogs = reader.readFromFile(path);
        filteredLogs = new ArrayList<>(allLogs);

        System.out.println("✅ Загружено логов: " + allLogs.size());
    }

    private void showMenu() {
        System.out.println("\n=== Меню анализатора ===");
        System.out.println("1. Фильтр по дате");
        System.out.println("2. Фильтр по уровню");
        System.out.println("3. Сортировка по времени");
        System.out.println("4. Показать отфильтрованные логи");
        System.out.println("5. Сгенерировать и сохранить отчёт");
        System.out.println("6. Выход");
        System.out.print("> ");
    }

    private void filterByDate() {
        System.out.print("📅 Дата от (ГГГГ-ММ-ДД) или пусто: ");
        String fromStr = scanner.nextLine().trim();
        System.out.print("📅 Дата до (ГГГГ-ММ-ДД) или пусто: ");
        String toStr = scanner.nextLine().trim();

        LogFilter filter = new LogFilter();
        if (!fromStr.isEmpty()) filter.from = java.time.LocalDate.parse(fromStr);
        if (!toStr.isEmpty()) filter.to = java.time.LocalDate.parse(toStr);
        filter.levels = filteredLogs.stream().map(LogEntry::getLevel).collect(Collectors.toSet());

        applyFilter(filter);
        System.out.println("✅ Отфильтровано: " + filteredLogs.size() + " записей");
    }

    private void filterByLevel() {
        System.out.println("🎚️ Доступные уровни: INFO, WARN, ERROR, DEBUG, TRACE");
        System.out.print("Введите уровни через запятую (или пусто для всех): ");
        String input = scanner.nextLine().trim();

        LogFilter filter = new LogFilter();
        filter.from = null;
        filter.to = null;

        if (!input.isEmpty()) {
            filter.levels = Arrays.stream(input.split(","))
                    .map(String::trim)
                    .map(LogLevel::valueOf)
                    .collect(Collectors.toSet());
        }

        applyFilter(filter);
        System.out.println("✅ Отфильтровано: " + filteredLogs.size() + " записей");
    }

    private void sortByTime() {
        System.out.println("📊 Сортировка:");
        System.out.println("1. По возрастанию");
        System.out.println("2. По убыванию");
        System.out.print("> ");

        String choice = scanner.nextLine().trim();
        LogFilter filter = new LogFilter();
        filter.order = choice.equals("2") ? LogFilter.Order.DESC : LogFilter.Order.ASC;

        filteredLogs = analyzer.filter(filteredLogs, filter);
        System.out.println("✅ Сортировка применена");
    }

    private void showFiltered() {
        if (filteredLogs.isEmpty()) {
            System.out.println("⚠️ Нет логов для отображения");
            return;
        }

        System.out.println("\n📋 Логи (показываю первые 20):");
        filteredLogs.stream()
                .limit(20)
                .forEach(System.out::println);

        if (filteredLogs.size() > 20) {
            System.out.println("... и ещё " + (filteredLogs.size() - 20) + " записей");
        }
    }

    private void generateAndSaveReport() {
        String report = analyzer.generateReport(filteredLogs);
        System.out.println("\n" + report);

        System.out.print("💾 Сохранить отчёт в файл? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.print("Имя файла: ");
            String filename = scanner.nextLine().trim();
            analyzer.saveReport(report, filename);
            System.out.println("✅ Отчёт сохранён в " + filename);
        }
    }

    private void applyFilter(LogFilter filter) {
        if (filter.levels == null || filter.levels.isEmpty()) {
            filter.levels = allLogs.stream().map(LogEntry::getLevel).collect(Collectors.toSet());
        }
        filteredLogs = analyzer.filter(allLogs, filter);
    }
}